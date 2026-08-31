package semantic;

import ast.ASTNode;
import ast.python.*;
import java.util.*;
import semantic.SemanticError.ErrorType;

/**
 * SemanticAnalyzer — second-pass Visitor over the Python AST.
 *
 * Detects five categories of semantic errors:
 *   1. Undefined Variable   — identifier used that was never assigned in any reachable scope
 *   2. Type Error           — arithmetic/comparison operator applied to incompatible types
 *   3. Scope Error          — function called before its 'def'; variable used outside its
 *                             block; or local variable used before assignment in a function
 *   4. Type Mismatch        — same variable re-assigned with a conflicting inferred type;
 *                             or '+' applied between str and a numeric value
 *   5. Missing Flask Variable — Flask context variable (request/session/g/current_app)
 *                               referenced at module (global) scope instead of inside
 *                               a route function, where Flask injects these objects.
 *
 * NOTE on call node structure (PythonASTVisitor):
 *   Calls are built as: new PythonExpressionNode(calleeName, List<ASTNode> args, line)
 *   So: getValue() = callee name,  getExprType() = "call",  getArguments() = args
 *   The analyzer reads getValue() for the callee name.
 *
 * Error collection, categorization and report formatting are delegated to
 * {@link SemanticErrorHandler}; fatal failures raise {@link SemanticException}.
 */
public class SemanticAnalyzer {

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    /** Collects, categorizes and formats every error found during analysis. */
    private final SemanticErrorHandler errorHandler;

    /** Scope stack: frame maps variable-name -> definition line. */
    private final Deque<Map<String, Integer>> scopeStack = new ArrayDeque<>();


    /** Last inferred type per variable name, for type-mismatch detection. */
    private final Map<String, String> inferredTypes = new HashMap<>();

    /** Every variable definition recorded during analysis (for scope visibility). */
    private final Map<String, List<VarDefinition>> allVariableDefs = new HashMap<>();

    /** Functions whose 'def' statement has already been processed. */
    private final Set<String> definedFunctions = new HashSet<>();

    /** All function names declared anywhere in the program (pre-scan). */
    private final Set<String> programFunctions = new HashSet<>();

    /**
     * Nesting depth inside function definitions.
     * 0 = module (global) scope.  >0 = inside at least one def body.
     * Used for Missing Flask Variable detection.
     */
    private int functionDepth = 0;

    /** Names assigned anywhere in the function currently being analyzed (incl. parameters). */
    private Set<String> functionLocalNames = Collections.emptySet();

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    /** Names always valid — never flagged as undefined. */
    private static final Set<String> PYTHON_BUILTINS = new HashSet<>(Arrays.asList(
            "print", "range", "len", "str", "int", "float", "bool",
            "list", "dict", "set", "tuple", "type", "isinstance", "issubclass",
            "enumerate", "zip", "map", "filter", "sorted", "reversed",
            "open", "input", "format", "repr", "hasattr", "getattr",
            "setattr", "delattr", "callable", "super", "object", "id",
            "abs", "max", "min", "sum", "round", "pow", "divmod",
            "True", "False", "None", "self", "cls",
            "render_template", "url_for", "flash", "redirect",
            "jsonify", "abort", "make_response", "send_file",
            "get_flashed_messages", "send_from_directory",
            "app", "db"
    ));

    /**
     * Flask request-context objects — only valid inside a route handler.
     * Using them at global scope (functionDepth == 0) is a semantic error.
     */
    private static final Set<String> FLASK_CONTEXT_VARS = new HashSet<>(Arrays.asList(
            "request", "session", "g", "current_app"
    ));

    private static final Set<String> ARITHMETIC_OPS =
            new HashSet<>(Arrays.asList("-", "*", "/", "%", "**", "//"));

    private static final Set<String> COMPARISON_OPS =
            new HashSet<>(Arrays.asList(">", "<", ">=", "<=", "==", "!="));

    // -------------------------------------------------------------------------
    // Construction
    // -------------------------------------------------------------------------

    /** Uses a fresh internal {@link SemanticErrorHandler}. */
    public SemanticAnalyzer() {
        this(new SemanticErrorHandler());
    }

    /**
     * Uses a caller-supplied handler, so several analysis passes can share one
     * error sink or a pre-configured (e.g. fail-fast) handler can be injected.
     */
    public SemanticAnalyzer(SemanticErrorHandler errorHandler) {
        this.errorHandler = (errorHandler != null) ? errorHandler : new SemanticErrorHandler();
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Runs semantic analysis over the given AST. Findings are collected in the
     * {@link SemanticErrorHandler} rather than thrown.
     *
     * @throws SemanticException if the AST is unusable, or if the handler is in
     *                           fail-fast mode and a critical error is found
     */
    public void analyze(ASTNode root) {
        errorHandler.clear();
        scopeStack.clear();
        inferredTypes.clear();
        allVariableDefs.clear();
        definedFunctions.clear();
        programFunctions.clear();
        functionDepth = 0;
        functionLocalNames = Collections.emptySet();

        if (root == null) {
            throw new SemanticException("Cannot analyze a null AST root.",
                    ErrorType.SCOPE_ERROR);
        }

        collectProgramFunctions(root);

        pushScope();
        analyzeNode(root);
        popScope();
    }

    /** The handler backing this analyzer, for advanced queries and configuration. */
    public SemanticErrorHandler getErrorHandler() {
        return errorHandler;
    }

    public List<SemanticError> getErrors() {
        return errorHandler.getErrors();
    }

    public boolean hasErrors() {
        return errorHandler.hasErrors();
    }

    /** True if any collected error is severe enough to block later stages. */
    public boolean hasCriticalErrors() {
        return errorHandler.hasCriticalErrors();
    }

    public void printReport() {
        errorHandler.printReport();
    }


    // -------------------------------------------------------------------------
    // AST walker
    // -------------------------------------------------------------------------

    private void analyzeNode(ASTNode node) {
        if (node == null) return;
        if      (node instanceof PythonProgramNode)    analyzeProgramNode   ((PythonProgramNode)    node);
        else if (node instanceof PythonAssignmentNode) analyzeAssignment    ((PythonAssignmentNode) node);
        else if (node instanceof PythonIfNode)         analyzeIf            ((PythonIfNode)         node);
        else if (node instanceof PythonForNode)        analyzeFor           ((PythonForNode)        node);
        else if (node instanceof PythonFunctionNode)   analyzeFunction      ((PythonFunctionNode)   node);
        else if (node instanceof PythonReturnNode)     analyzeReturn        ((PythonReturnNode)     node);
        else if (node instanceof PythonExpressionNode) analyzeExpression    ((PythonExpressionNode) node);
    }

    private void analyzeProgramNode(PythonProgramNode node) {
        for (ASTNode s : node.getStatements()) analyzeNode(s);
    }

    private void analyzeAssignment(PythonAssignmentNode node) {
        String varName = node.getVariableName();
        int    line    = node.getLineNumber();
        ASTNode rhs    = node.getExpression();

        analyzeNode(rhs);

        String rhsType = inferType(rhs);

        if (inferredTypes.containsKey(varName)) {
            String prev = inferredTypes.get(varName);
            if (!prev.equals("unknown") && !rhsType.equals("unknown") && !prev.equals(rhsType)) {
                addError(ErrorType.TYPE_MISMATCH,
                        "Variable '" + varName + "' was previously inferred as '"
                                + prev + "' but is now re-assigned a '" + rhsType + "' value.",
                        line);
            }
        }

        defineInScope(varName, line);
        inferredTypes.put(varName, rhsType);
    }

    private void analyzeIf(PythonIfNode node) {
        analyzeNode(node.getCondition());
        pushScope();
        for (ASTNode s : node.getThenStatements()) analyzeNode(s);
        popScope();
        for (PythonIfNode.ElifBranch elif : node.getElifBranches()) {
            analyzeNode(elif.getCondition());
            pushScope();
            for (ASTNode s : elif.getStatements()) analyzeNode(s);
            popScope();
        }
        pushScope();
        for (ASTNode s : node.getElseStatements()) analyzeNode(s);
        popScope();
    }

    private void analyzeFor(PythonForNode node) {
        analyzeNode(node.getIterable());
        pushScope();
        defineInScope(node.getVariableName(), node.getLineNumber());
        inferredTypes.put(node.getVariableName(), "unknown");
        for (ASTNode s : node.getBodyStatements()) analyzeNode(s);
        popScope();
    }

    private void analyzeFunction(PythonFunctionNode node) {
        String funcName = node.getFunctionName();
        int    line     = node.getLineNumber();
        definedFunctions.add(funcName);
        defineInScope(funcName, line);
        functionDepth++;
        functionLocalNames = collectAssignedNames(node);
        pushScope();
        for (String param : node.getParameters()) {
            defineInScope(param, line);
            inferredTypes.put(param, "unknown");
        }
        for (ASTNode s : node.getBodyStatements()) analyzeNode(s);
        popScope();
        functionDepth--;
        functionLocalNames = Collections.emptySet();
    }

    private void analyzeReturn(PythonReturnNode node) {
        analyzeNode(node.getExpression());
    }

    private void analyzeExpression(PythonExpressionNode node) {
        String exprType = node.getExprType();
        int    line     = node.getLineNumber();
        if (exprType == null) return;

        switch (exprType) {

            case "identifier": {
                String name = node.getValue();
                if (name == null || name.isEmpty()) break;

                // Missing Flask Variable: context object used at global scope
                if (FLASK_CONTEXT_VARS.contains(name) && functionDepth == 0) {
                    addError(ErrorType.MISSING_FLASK_VARIABLE,
                            "Flask context variable '" + name + "' is used at module (global) scope. "
                                    + "Flask only injects '" + name + "' inside route handler functions. "
                                    + "Move this code inside a function decorated with @app.route.",
                            line);
                    break;
                }

                if (PYTHON_BUILTINS.contains(name) || FLASK_CONTEXT_VARS.contains(name)) break;

                checkVariableAccess(name, line);
                break;
            }

            case "call": {
                for (ASTNode arg : node.getArguments()) {
                    analyzeNode(arg);
                }

                String callee = node.getValue();
                if (callee == null || callee.isEmpty() || "?".equals(callee)) break;

                if (PYTHON_BUILTINS.contains(callee) || FLASK_CONTEXT_VARS.contains(callee)) {
                    break;
                }

                // Scope Error: user-defined function exists but is called before its def
                if (programFunctions.contains(callee) && !definedFunctions.contains(callee)) {
                    addError(ErrorType.SCOPE_ERROR,
                            "Function '" + callee + "' is called before its definition. "
                                    + "Move 'def " + callee + "(...)' above this call.",
                            line);
                    break;
                }

                if (!programFunctions.contains(callee)) {
                    checkVariableAccess(callee, line);
                }
                break;
            }

            case "index": {
                analyzeNode(node.getLeft());
                analyzeNode(node.getRight());
                break;
            }

            case "list": {
                for (ASTNode elem : node.getArguments()) {
                    analyzeNode(elem);
                }
                break;
            }

            case "binary": {
                ASTNode left  = node.getLeft();
                ASTNode right = node.getRight();
                String  op    = node.getOperator();
                analyzeNode(left);
                analyzeNode(right);
                if (op != null) checkBinaryTypes(op, inferType(left), inferType(right), line);
                break;
            }

            case "unary": {
                ASTNode operand = node.getLeft();
                String  op      = node.getOperator();
                analyzeNode(operand);
                if ("-".equals(op) && "str".equals(inferType(operand))) {
                    addError(ErrorType.TYPE_ERROR,
                            "Unary '-' operator cannot be applied to a string value.",
                            line);
                }
                break;
            }

            default:
                if (node.getLeft()  != null) analyzeNode(node.getLeft());
                if (node.getRight() != null) analyzeNode(node.getRight());
                break;
        }
    }

    // -------------------------------------------------------------------------
    // Pre-scan: collect all function names in the program
    // -------------------------------------------------------------------------

    private void collectProgramFunctions(ASTNode node) {
        if (node == null) return;
        if (node instanceof PythonProgramNode) {
            for (ASTNode s : ((PythonProgramNode) node).getStatements()) {
                collectProgramFunctions(s);
            }
        } else if (node instanceof PythonFunctionNode) {
            programFunctions.add(((PythonFunctionNode) node).getFunctionName());
            for (ASTNode s : ((PythonFunctionNode) node).getBodyStatements()) {
                collectProgramFunctions(s);
            }
        } else if (node instanceof PythonIfNode) {
            PythonIfNode n = (PythonIfNode) node;
            collectProgramFunctions(n.getCondition());
            for (ASTNode s : n.getThenStatements()) collectProgramFunctions(s);
            for (PythonIfNode.ElifBranch elif : n.getElifBranches()) {
                collectProgramFunctions(elif.getCondition());
                for (ASTNode s : elif.getStatements()) collectProgramFunctions(s);
            }
            for (ASTNode s : n.getElseStatements()) collectProgramFunctions(s);
        } else if (node instanceof PythonForNode) {
            PythonForNode n = (PythonForNode) node;
            collectProgramFunctions(n.getIterable());
            for (ASTNode s : n.getBodyStatements()) collectProgramFunctions(s);
        } else if (node instanceof PythonAssignmentNode) {
            collectProgramFunctions(((PythonAssignmentNode) node).getExpression());
        } else if (node instanceof PythonReturnNode) {
            collectProgramFunctions(((PythonReturnNode) node).getExpression());
        } else if (node instanceof PythonExpressionNode) {
            PythonExpressionNode e = (PythonExpressionNode) node;
            collectProgramFunctions(e.getLeft());
            collectProgramFunctions(e.getRight());
            for (ASTNode arg : e.getArguments()) collectProgramFunctions(arg);
        }
    }

    // -------------------------------------------------------------------------
    // Type inference
    // -------------------------------------------------------------------------

    private String inferType(ASTNode node) {
        if (!(node instanceof PythonExpressionNode)) return "unknown";
        PythonExpressionNode e = (PythonExpressionNode) node;
        String et  = e.getExprType();
        String val = e.getValue();

        if ("literal".equals(et) && val != null) {
            if (val.startsWith("\"") || val.startsWith("'")) return "str";
            if ("True".equals(val) || "False".equals(val))     return "bool";
            if ("None".equals(val))                             return "none";
            if (val.contains(".")) {
                try { Double.parseDouble(val); return "float"; } catch (NumberFormatException ignored) {}
            }
            try { Long.parseLong(val); return "int"; } catch (NumberFormatException ignored) {}
            return "unknown";
        }
        if ("list".equals(et)) return "list";

        if ("identifier".equals(et) && val != null)
            return inferredTypes.getOrDefault(val, "unknown");

        if ("binary".equals(et)) {
            String lt = inferType(e.getLeft());
            String rt = inferType(e.getRight());
            String op = e.getOperator();
            if ("*".equals(op)) {
                if (("list".equals(lt) && isNumeric(rt)) || ("list".equals(rt) && isNumeric(lt)))
                    return "list";
                if (("str".equals(lt) && isNumeric(rt)) || ("str".equals(rt) && isNumeric(lt)))
                    return "str";
            }
            if (isNumeric(lt) && isNumeric(rt))
                return ("float".equals(lt) || "float".equals(rt)) ? "float" : "int";
            if ("str".equals(lt) && "str".equals(rt)) return "str";
            if (op != null && COMPARISON_OPS.contains(op))
                return "bool";
        }
        return "unknown";
    }

    private static boolean isNumeric(String t) { return "int".equals(t) || "float".equals(t); }

    private static boolean isList(String t) { return "list".equals(t); }

    // -------------------------------------------------------------------------
    // Binary type checking
    // -------------------------------------------------------------------------

    private void checkBinaryTypes(String op, String lt, String rt, int line) {
        if (ARITHMETIC_OPS.contains(op)) {
            if ("*".equals(op)) {
                if ((isList(lt) && "str".equals(rt)) || ("str".equals(lt) && isList(rt))) {
                    addError(ErrorType.TYPE_ERROR,
                            "Operator '*' cannot be applied to a list and a string. "
                                    + "Use an integer repeat count (e.g. list * 2).",
                            line);
                    return;
                }
                if (isList(lt) && isList(rt)) {
                    addError(ErrorType.TYPE_ERROR,
                            "Operator '*' cannot be applied to two list operands.",
                            line);
                    return;
                }
                if ((isList(lt) && !isNumeric(rt) && !"unknown".equals(rt))
                        || (isList(rt) && !isNumeric(lt) && !"unknown".equals(lt))) {
                    addError(ErrorType.TYPE_ERROR,
                            "Operator '*' with a list requires a numeric repeat count.",
                            line);
                    return;
                }
                if ("str".equals(lt) && "str".equals(rt)) {
                    addError(ErrorType.TYPE_ERROR,
                            "Operator '*' cannot be applied to two string operands.",
                            line);
                    return;
                }
                return; // str*int and list*int repetition are valid
            }
            if ("str".equals(lt) && "str".equals(rt)) {
                addError(ErrorType.TYPE_ERROR,
                        "Operator '" + op + "' cannot be applied to two string operands.",
                        line);
                return;
            }
            if (("str".equals(lt) && isNumeric(rt)) || (isNumeric(lt) && "str".equals(rt))) {
                addError(ErrorType.TYPE_ERROR,
                        "Operator '" + op + "' cannot mix string and numeric operands.",
                        line);
                return;
            }
        }
        if (COMPARISON_OPS.contains(op)) {
            if (("str".equals(lt) && isNumeric(rt)) || (isNumeric(lt) && "str".equals(rt))) {
                addError(ErrorType.TYPE_ERROR,
                        "Comparison '" + op + "' cannot be applied between "
                                + "a numeric value and a string. Use matching types on both sides.",
                        line);
                return;
            }
            if (("bool".equals(lt) && isNumeric(rt)) || (isNumeric(lt) && "bool".equals(rt))) {
                addError(ErrorType.TYPE_ERROR,
                        "Comparison '" + op + "' between a boolean and a numeric value "
                                + "is semantically suspicious.",
                        line);
                return;
            }
            if (("bool".equals(lt) && "str".equals(rt)) || ("str".equals(lt) && "bool".equals(rt))) {
                addError(ErrorType.TYPE_ERROR,
                        "Comparison '" + op + "' cannot be applied between a boolean and a string.",
                        line);
                return;
            }
        }
        if ("+".equals(op)) {
            if (("str".equals(lt) && isNumeric(rt)) || (isNumeric(lt) && "str".equals(rt))) {
                addError(ErrorType.TYPE_MISMATCH,
                        "Operator '+' applied to string and numeric operands. "
                                + "Use str() to convert before concatenation.",
                        line);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Scope helpers
    // -------------------------------------------------------------------------

    private void pushScope() { scopeStack.push(new LinkedHashMap<>()); }
    private void popScope()  { if (!scopeStack.isEmpty()) scopeStack.pop(); }

    private void defineInScope(String name, int line) {
        if (!scopeStack.isEmpty()) scopeStack.peek().put(name, line);
        allVariableDefs.computeIfAbsent(name, k -> new ArrayList<>())
                .add(new VarDefinition(name, line, scopeStack.size()));
    }

    /**
     * A name is visible only if it appears in a scope frame currently on the stack.
     */
    private boolean isVisibleInCurrentScopes(String name) {
        if (PYTHON_BUILTINS.contains(name))    return true;
        if (FLASK_CONTEXT_VARS.contains(name)) return true;
        if (definedFunctions.contains(name))   return true;
        for (Map<String, Integer> frame : scopeStack) {
            if (frame.containsKey(name)) return true;
        }
        return false;
    }

    private boolean wasEverDefinedAsVariable(String name) {
        return allVariableDefs.containsKey(name);
    }

    /**
     * Generic variable use check:
     *   - visible in current scope chain → OK
     *   - defined only in popped/inner scopes → Scope Error
     *   - never defined → Undefined Variable
     */
    private void checkVariableAccess(String name, int line) {
        // Python: any assignment in a function makes the name local for the whole function.
        if (functionDepth > 0 && functionLocalNames.contains(name)) {
            if (!isDefinedAboveGlobal(name)) {
                addError(ErrorType.SCOPE_ERROR,
                        "Local variable '" + name + "' is used before it is assigned in this function.",
                        line);
            }
            return;
        }

        if (isVisibleInCurrentScopes(name)) return;

        if (wasEverDefinedAsVariable(name)) {
            addError(ErrorType.SCOPE_ERROR,
                    "Variable '" + name + "' is not accessible in this scope. "
                            + "It is defined inside an inner block (function, loop, or if-branch).",
                    line);
        } else {
            addError(ErrorType.UNDEFINED_VARIABLE,
                    "Variable '" + name + "' is used but has never been defined.",
                    line);
        }
    }

    /** True if {@code name} is bound in a non-global frame on the scope stack. */
    private boolean isDefinedAboveGlobal(String name) {
        if (scopeStack.size() <= 1) return false;
        int i = 0;
        int globalIndex = scopeStack.size() - 1;
        for (Map<String, Integer> frame : scopeStack) {
            if (i < globalIndex && frame.containsKey(name)) return true;
            i++;
        }
        return false;
    }

    /** Collect variable names assigned anywhere in a function (including nested blocks). */
    private Set<String> collectAssignedNames(PythonFunctionNode node) {
        Set<String> names = new HashSet<>(node.getParameters());
        collectAssignedNamesInStatements(node.getBodyStatements(), names);
        return names;
    }

    private void collectAssignedNamesInStatements(List<ASTNode> statements, Set<String> names) {
        if (statements == null) return;
        for (ASTNode stmt : statements) {
            collectAssignedNamesInNode(stmt, names);
        }
    }

    private void collectAssignedNamesInNode(ASTNode node, Set<String> names) {
        if (node instanceof PythonAssignmentNode) {
            names.add(((PythonAssignmentNode) node).getVariableName());
            collectAssignedNamesInNode(((PythonAssignmentNode) node).getExpression(), names);
        } else if (node instanceof PythonIfNode) {
            PythonIfNode n = (PythonIfNode) node;
            collectAssignedNamesInNode(n.getCondition(), names);
            collectAssignedNamesInStatements(n.getThenStatements(), names);
            for (PythonIfNode.ElifBranch elif : n.getElifBranches()) {
                collectAssignedNamesInNode(elif.getCondition(), names);
                collectAssignedNamesInStatements(elif.getStatements(), names);
            }
            collectAssignedNamesInStatements(n.getElseStatements(), names);
        } else if (node instanceof PythonForNode) {
            PythonForNode n = (PythonForNode) node;
            names.add(n.getVariableName());
            collectAssignedNamesInNode(n.getIterable(), names);
            collectAssignedNamesInStatements(n.getBodyStatements(), names);
        } else if (node instanceof PythonFunctionNode) {
            collectAssignedNamesInStatements(
                    ((PythonFunctionNode) node).getBodyStatements(), names);
        } else if (node instanceof PythonReturnNode) {
            collectAssignedNamesInNode(((PythonReturnNode) node).getExpression(), names);
        } else if (node instanceof PythonExpressionNode) {
            PythonExpressionNode e = (PythonExpressionNode) node;
            collectAssignedNamesInNode(e.getLeft(), names);
            collectAssignedNamesInNode(e.getRight(), names);
            for (ASTNode arg : e.getArguments()) collectAssignedNamesInNode(arg, names);
        }
    }

    private static final class VarDefinition {
        final String name;
        final int line;
        final int scopeDepth;

        VarDefinition(String name, int line, int scopeDepth) {
            this.name = name;
            this.line = line;
            this.scopeDepth = scopeDepth;
        }
    }

    // -------------------------------------------------------------------------
    // Utility
    // -------------------------------------------------------------------------

    /** Single funnel for every finding — delegates to the error handler. */
    private void addError(ErrorType type, String msg, int line) {
        errorHandler.report(type, msg, line);
    }

}