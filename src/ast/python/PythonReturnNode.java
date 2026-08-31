package ast.python;

import ast.ASTNode;

public class PythonReturnNode extends ASTNode {
    private ASTNode expression; // null if no return value

    public PythonReturnNode(ASTNode expression, int lineNumber) {
        super("ReturnStatement", lineNumber);
        this.expression = expression;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        if (expression != null) {
            System.out.println(indent + "  Return Value:");
            expression.print(indent + "    ");
        } else {
            System.out.println(indent + "  Return Value: None");
        }
    }

    public ASTNode getExpression() {
        return expression;
    }
}

