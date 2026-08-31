package ast.jinja2;

import ast.ASTNode;

public class Jinja2VariableNode extends ASTNode {
    private ASTNode expression;

    public Jinja2VariableNode(ASTNode expression, int lineNumber) {
        super("Jinja2Variable", lineNumber);
        this.expression = expression;
    }

    public ASTNode getExpression() {
        return expression;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        if (expression != null) {
            System.out.println(indent + "  Expression:");
            expression.print(indent + "    ");
        }
    }
}

