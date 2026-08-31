package ast.python;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class PythonForNode extends ASTNode {
    private String variableName;
    private ASTNode iterable;
    private List<ASTNode> bodyStatements = new ArrayList<>();

    public PythonForNode(String variableName, ASTNode iterable, int lineNumber) {
        super("ForStatement", lineNumber);
        this.variableName = variableName;
        this.iterable = iterable;
    }

    public void addBodyStatement(ASTNode statement) {
        bodyStatements.add(statement);
    }


    // --- Getters for SemanticAnalyzer ---
    public List<ASTNode> getBodyStatements() { return bodyStatements; }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Variable: " + variableName);
        System.out.println(indent + "  Iterable:");
        iterable.print(indent + "    ");
        System.out.println(indent + "  Body Statements: " + bodyStatements.size());
        for (int i = 0; i < bodyStatements.size(); i++) {
            System.out.println(indent + "    [" + (i + 1) + "]");
            bodyStatements.get(i).print(indent + "      ");
        }
    }

    public String getVariableName() {
        return variableName;
    }

    public ASTNode getIterable() {
        return iterable;
    }
}