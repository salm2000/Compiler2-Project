package semantic;

import ast.ASTNode;
import ast.python.PythonProgramNode;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import semantic.SemanticError.ErrorType;
import visitor.PythonASTVisitor;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Public entry point for generic semantic analysis.
 * Accepts arbitrary Python source (string or file), builds an AST, and reports
 * semantic errors in any of the five supported categories:
 *   Undefined Variable, Type Error, Scope Error, Type Mismatch, Missing Flask Variable.
 */
public class SemanticTestUnit {

    private final SemanticAnalyzer analyzer = new SemanticAnalyzer();
    private final SyntaxErrorCollector syntaxCollector = new SyntaxErrorCollector();
    private List<SemanticError> lastErrors = Collections.emptyList();
    private List<SyntaxError> lastSyntaxErrors = Collections.emptyList();

    /**
     * Parse and analyze Python source code.
     *
     * @param sourceCode full Python source text
     * @return unmodifiable list of detected semantic errors (empty if none)
     */
    public List<SemanticError> analyzeSource(String sourceCode) throws Exception {
        ASTNode ast = parseToAst(sourceCode);
        lastSyntaxErrors = syntaxCollector.getErrors();
        if (syntaxCollector.hasErrors()) {
            lastErrors = Collections.emptyList();
            return lastErrors;
        }
        analyzer.analyze(ast);
        lastErrors = analyzer.getErrors();
        return lastErrors;
    }

    /**
     * Read a {@code .py} file and run semantic analysis.
     */
    public List<SemanticError> analyzeFile(String filePath) throws Exception {
        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        return analyzeSource(new String(bytes, StandardCharsets.UTF_8));
    }

    /** Errors from the most recent {@link #analyzeSource} / {@link #analyzeFile} run. */
    public List<SemanticError> getErrors() {
        return lastErrors;
    }

    public boolean hasErrors() {
        return !lastErrors.isEmpty();
    }

    public boolean hasErrorType(ErrorType type) {
        for (SemanticError e : lastErrors) {
            if (e.getErrorType() == type) return true;
        }
        return false;
    }

    /** All errors of a given category from the last analysis run. */
    public List<SemanticError> getErrorsByType(ErrorType type) {
        List<SemanticError> result = new ArrayList<>();
        for (SemanticError e : lastErrors) {
            if (e.getErrorType() == type) result.add(e);
        }
        return result;
    }

    /** Count of errors per category from the last analysis run. */
    public Map<ErrorType, Integer> countByType() {
        Map<ErrorType, Integer> counts = new EnumMap<>(ErrorType.class);
        for (ErrorType t : ErrorType.values()) counts.put(t, 0);
        for (SemanticError e : lastErrors) {
            counts.merge(e.getErrorType(), 1, Integer::sum);
        }
        return counts;
    }

    public List<SyntaxError> getSyntaxErrors() {
        return lastSyntaxErrors;
    }

    public boolean hasSyntaxErrors() {
        return !lastSyntaxErrors.isEmpty();
    }

    public void printSyntaxReport() {
        syntaxCollector.printReport();
    }

    public void printReport() {
        if (syntaxCollector.hasErrors()) {
            syntaxCollector.printReport();
        } else {
            analyzer.printReport();
        }
    }

    /** Print syntax report (if any) followed by semantic report. */
    public void printAllReports() {
        if (syntaxCollector.hasErrors()) {
            syntaxCollector.printReport();
        }
        if (!syntaxCollector.hasErrors()) {
            analyzer.printReport();
        }
    }

    /** Delegate for direct AST analysis when the AST is already built. */
    public List<SemanticError> analyzeAst(ASTNode root) {
        analyzer.analyze(root);
        lastErrors = analyzer.getErrors();
        return lastErrors;
    }

    // -------------------------------------------------------------------------

    private ASTNode parseToAst(String sourceCode) {
        syntaxCollector.clear();
        CharStream cs = CharStreams.fromString(sourceCode);
        antlr.PythonLexer lexer = new antlr.PythonLexer(cs);
        lexer.removeErrorListeners();
        lexer.addErrorListener(syntaxCollector);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        antlr.PythonParser parser = new antlr.PythonParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(syntaxCollector);

        ParseTree tree = parser.program();
        PythonASTVisitor visitor = new PythonASTVisitor();
        ASTNode ast = visitor.visit(tree);
        if (!(ast instanceof PythonProgramNode)) {
            throw new IllegalStateException("Expected PythonProgramNode from parser");
        }
        return ast;
    }
}
