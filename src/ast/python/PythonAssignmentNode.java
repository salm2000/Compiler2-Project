package ast.python;

import ast.ASTNode;

public class PythonAssignmentNode extends ASTNode {
    private String variableName;
    private ASTNode expression;

    public PythonAssignmentNode(String variableName, ASTNode expression, int lineNumber) {
        super("Assignment", lineNumber);
        this.variableName = variableName;
        this.expression = expression;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Variable: " + variableName);
        System.out.println(indent + "  Children Count: 1");
        System.out.println(indent + "  Children:");
        System.out.println(indent + "    [1] Expression:");
        expression.print(indent + "      ");
    }

    public String getVariableName() {
        return variableName;
    }

    public ASTNode getExpression() {
        return expression;
    }
}

