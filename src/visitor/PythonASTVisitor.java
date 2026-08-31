package visitor;

import ast.ASTNode;
import ast.python.*;
import antlr.PythonBaseVisitor;
import antlr.PythonParser;
import symbol.SymbolTable;
import symbol.SymbolType;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

public class PythonASTVisitor extends PythonBaseVisitor<ASTNode> {
    private SymbolTable symbolTable;

    /**
     * Statements parsed inside a block but de-indented back to an outer scope
     * (parser attaches them to the wrong suite). Flushed into the program in visitProgram.
     */
    private final List<ASTNode> pendingOuterStatements = new ArrayList<>();

    public PythonASTVisitor() {
        this.symbolTable = new SymbolTable();
    }

    public PythonASTVisitor(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    @Override
    public ASTNode visitProgram(PythonParser.ProgramContext ctx) {
        pendingOuterStatements.clear();
        PythonProgramNode program = new PythonProgramNode(ctx.getStart().getLine());
        for (PythonParser.StatementContext stmt : ctx.statement()) {
            ASTNode node = visit(stmt);
            if (node != null) {
                program.addStatement(node);
            }
        }
        for (ASTNode leaked : pendingOuterStatements) {
            program.addStatement(leaked);
        }
        pendingOuterStatements.clear();
        return program;
    }

    @Override
    public ASTNode visitAssignment(PythonParser.AssignmentContext ctx) {
        String varName = ctx.ID().getText();
        ASTNode expr = visit(ctx.expression());
        int line = ctx.getStart().getLine();
        
        // Add to symbol table
        symbolTable.addSymbol(varName, SymbolType.VARIABLE, "unknown", line);
        
        return new PythonAssignmentNode(varName, expr, line);
    }

    @Override
    public ASTNode visitIfStatement(PythonParser.IfStatementContext ctx) {
        ASTNode condition = visit(ctx.expression(0));
        PythonIfNode ifNode = new PythonIfNode(condition, ctx.getStart().getLine());
        
        // Then branch
        symbolTable.enterScope();
        dispatchSuiteStatements(ctx.suite(0), ifNode::addThenStatement);
        symbolTable.exitScope();
        
        // Elif branches
        for (int i = 1; i < ctx.expression().size(); i++) {
            ASTNode elifCondition = visit(ctx.expression(i));
            symbolTable.enterScope();
            List<ASTNode> elifStatements = new ArrayList<>();
            if (i < ctx.suite().size()) {
                final List<ASTNode> branchStmts = elifStatements;
                dispatchSuiteStatements(ctx.suite(i), branchStmts::add);
            }
            symbolTable.exitScope();
            ifNode.addElifBranch(elifCondition, elifStatements);
        }
        
        // Else branch
        if (ctx.suite().size() > ctx.expression().size()) {
            symbolTable.enterScope();
            int elseIndex = ctx.suite().size() - 1;
            dispatchSuiteStatements(ctx.suite(elseIndex), ifNode::addElseStatement);
            symbolTable.exitScope();
        }
        
        return ifNode;
    }

    @Override
    public ASTNode visitForStatement(PythonParser.ForStatementContext ctx) {
        String varName = ctx.ID().getText();
        ASTNode iterable = visit(ctx.expression());
        int line = ctx.getStart().getLine();
        
        PythonForNode forNode = new PythonForNode(varName, iterable, line);
        
        // Add loop variable to symbol table
        symbolTable.enterScope();
        symbolTable.addSymbol(varName, SymbolType.VARIABLE, "unknown", line);
        
        dispatchSuiteStatements(ctx.suite(), forNode::addBodyStatement);
        symbolTable.exitScope();
        
        return forNode;
    }

    @Override
    public ASTNode visitFunctionDef(PythonParser.FunctionDefContext ctx) {
        String funcName = ctx.ID(0).getText();
        int line = ctx.getStart().getLine();
        
        PythonFunctionNode funcNode = new PythonFunctionNode(funcName, line);
        
        // Add function to symbol table
        symbolTable.addSymbol(funcName, SymbolType.FUNCTION, "unknown", line);
        
        // Parameters
        symbolTable.enterScope();
        for (int i = 1; i < ctx.ID().size(); i++) {
            String param = ctx.ID(i).getText();
            funcNode.addParameter(param);
            symbolTable.addSymbol(param, SymbolType.PARAMETER, "unknown", line);
        }
        
        dispatchSuiteStatements(ctx.suite(), funcNode::addBodyStatement);
        symbolTable.exitScope();
        
        return funcNode;
    }

    @Override
    public ASTNode visitReturnStatement(PythonParser.ReturnStatementContext ctx) {
        ASTNode expr = ctx.expression() != null ? visit(ctx.expression()) : null;
        return new PythonReturnNode(expr, ctx.getStart().getLine());
    }

    @Override
    public ASTNode visitStatement(PythonParser.StatementContext ctx) {
        if (ctx.expression() != null) {
            return visit(ctx.expression());
        }
        return super.visitStatement(ctx);
    }

    @Override
    public ASTNode visitExpression(PythonParser.ExpressionContext ctx) {
        int line = ctx.getStart().getLine();

        // Binary operators
        if (ctx.op != null) {
            ASTNode left = visit(ctx.expression(0));
            ASTNode right = visit(ctx.expression(1));
            return new PythonExpressionNode(ctx.op.getText(), left, right, line);
        }

        // Function call: callee(arg1, arg2, ...)
        if (hasChildToken(ctx, "(")) {
            List<PythonParser.ExpressionContext> exprs = ctx.expression();
            String callee = exprs.isEmpty() ? "?" : expressionToName(visit(exprs.get(0)));
            List<ASTNode> args = new ArrayList<>();
            for (int i = 1; i < exprs.size(); i++) {
                args.add(visit(exprs.get(i)));
            }
            return new PythonExpressionNode(callee, args, line);
        }

        // Subscript: base[index]
        if (hasChildToken(ctx, "[") && !startsWithToken(ctx, "[")) {
            List<PythonParser.ExpressionContext> exprs = ctx.expression();
            ASTNode base = visit(exprs.get(0));
            ASTNode index = exprs.size() > 1 ? visit(exprs.get(1)) : null;
            return PythonExpressionNode.index(base, index, line);
        }

        // List literal: [e1, e2, ...]
        if (startsWithToken(ctx, "[")) {
            List<ASTNode> elements = new ArrayList<>();
            for (PythonParser.ExpressionContext e : ctx.expression()) {
                elements.add(visit(e));
            }
            return PythonExpressionNode.listLiteral(elements, line);
        }

        // Unary operators
        if (ctx.getChildCount() >= 2
                && ("not".equals(ctx.getChild(0).getText()) || "-".equals(ctx.getChild(0).getText()))) {
            ASTNode operand = visit(ctx.expression(0));
            return new PythonExpressionNode(ctx.getChild(0).getText(), operand, line);
        }

        // Identifier
        if (ctx.ID() != null) {
            return new PythonExpressionNode(ctx.ID().getText(), "identifier", line);
        }

        // Literals
        if (ctx.NUMBER() != null) {
            return new PythonExpressionNode(ctx.NUMBER().getText(), "literal", line);
        }
        if (ctx.STRING() != null) {
            return new PythonExpressionNode(ctx.STRING().getText(), "literal", line);
        }
        if (ctx.BOOLEAN() != null) {
            return new PythonExpressionNode(ctx.BOOLEAN().getText(), "literal", line);
        }

        // Parenthesized expression
        if (ctx.expression().size() == 1 && ctx.ID() == null && ctx.NUMBER() == null
                && ctx.STRING() == null && ctx.BOOLEAN() == null && ctx.op == null) {
            return visit(ctx.expression(0));
        }

        return new PythonExpressionNode("unknown", "unknown", line);
    }

    private static boolean hasChildToken(PythonParser.ExpressionContext ctx, String token) {
        for (int i = 0; i < ctx.getChildCount(); i++) {
            if (token.equals(ctx.getChild(i).getText())) return true;
        }
        return false;
    }

    private static boolean startsWithToken(PythonParser.ExpressionContext ctx, String token) {
        return ctx.getChildCount() > 0 && token.equals(ctx.getChild(0).getText());
    }

    private static String expressionToName(ASTNode node) {
        if (node instanceof PythonExpressionNode) {
            PythonExpressionNode e = (PythonExpressionNode) node;
            if ("identifier".equals(e.getExprType()) && e.getValue() != null) {
                return e.getValue();
            }
        }
        return "?";
    }

    /**
     * The parser's {@code suite} rule does not enforce continued indentation, so a
     * de-indented line (e.g. {@code print(x)} after a {@code def} body) can be folded
     * into the inner suite. Split statements by source column: only lines at or
     * beyond the block's indent belong to the block; looser-indented lines are outer.
     */
    private void dispatchSuiteStatements(PythonParser.SuiteContext suite,
                                         Consumer<ASTNode> blockConsumer) {
        if (suite == null) return;
        List<PythonParser.StatementContext> statements = suite.statement();
        int blockIndent = determineBlockIndent(statements);
        for (PythonParser.StatementContext stmt : statements) {
            if (!isSignificantStatement(stmt)) continue;
            ASTNode node = visit(stmt);
            if (node == null) continue;
            if (belongsToIndentedBlock(stmt, blockIndent)) {
                blockConsumer.accept(node);
            } else {
                pendingOuterStatements.add(node);
            }
        }
    }

    private static boolean isSignificantStatement(PythonParser.StatementContext stmt) {
        return stmt.assignment() != null
                || stmt.expression() != null
                || stmt.ifStatement() != null
                || stmt.forStatement() != null
                || stmt.functionDef() != null
                || stmt.returnStatement() != null;
    }

    /** Column of the first significant statement — the expected indent for this block. */
    private static int determineBlockIndent(List<PythonParser.StatementContext> statements) {
        for (PythonParser.StatementContext stmt : statements) {
            if (!isSignificantStatement(stmt)) continue;
            return stmt.getStart().getCharPositionInLine();
        }
        return 0;
    }

    /** A statement belongs to the block if its column is at least the block's indent level. */
    private static boolean belongsToIndentedBlock(PythonParser.StatementContext stmt,
                                                    int blockIndent) {
        return stmt.getStart().getCharPositionInLine() >= blockIndent;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }
}

