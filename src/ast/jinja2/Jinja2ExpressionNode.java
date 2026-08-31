package ast.jinja2;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class Jinja2ExpressionNode extends ASTNode {
    private String operator;
    private ASTNode left;
    private ASTNode right;
    private String value;
    private String filterName;
    private List<ASTNode> filterArgs = new ArrayList<>();

    public Jinja2ExpressionNode(String value, int lineNumber) {
        super("Jinja2Expression", lineNumber);
        this.value = value;
    }

    public Jinja2ExpressionNode(String operator, ASTNode left, ASTNode right, int lineNumber) {
        super("Jinja2Expression", lineNumber);
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    public void setFilter(String filterName, List<ASTNode> filterArgs) {
        this.filterName = filterName;
        this.filterArgs = filterArgs != null ? filterArgs : new ArrayList<>();
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        if (value != null) {
            System.out.println(indent + "  Value: " + value);
        }
        if (operator != null) {
            System.out.println(indent + "  Operator: " + operator);
            if (left != null) {
                System.out.println(indent + "  Left:");
                left.print(indent + "    ");
            }
            if (right != null) {
                System.out.println(indent + "  Right:");
                right.print(indent + "    ");
            }
        }
        if (filterName != null) {
            System.out.println(indent + "  Filter: " + filterName);
            if (!filterArgs.isEmpty()) {
                System.out.println(indent + "  Filter Args:");
                for (ASTNode arg : filterArgs) {
                    arg.print(indent + "    ");
                }
            }
        }
    }
}

