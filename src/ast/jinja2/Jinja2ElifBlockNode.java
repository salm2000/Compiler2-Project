package ast.jinja2;

import ast.ASTNode;

public class Jinja2ElifBlockNode extends ASTNode {
    private ASTNode condition;
    private ASTNode template;

    public Jinja2ElifBlockNode(ASTNode condition, ASTNode template, int lineNumber) {
        super("Jinja2ElifBlock", lineNumber);
        this.condition = condition;
        this.template = template;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        if (condition != null) {
            System.out.println(indent + "  Condition:");
            condition.print(indent + "    ");
        }
        if (template != null) {
            System.out.println(indent + "  Template:");
            template.print(indent + "    ");
        }
    }
}

