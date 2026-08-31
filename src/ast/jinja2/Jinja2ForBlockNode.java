package ast.jinja2;

import ast.ASTNode;

public class Jinja2ForBlockNode extends ASTNode {
    private String variableName;
    private String indexVariableName;
    private ASTNode iterable;
    private ASTNode template;

    public Jinja2ForBlockNode(String variableName, ASTNode iterable, ASTNode template, int lineNumber) {
        super("Jinja2ForBlock", lineNumber);
        this.variableName = variableName;
        this.iterable = iterable;
        this.template = template;
    }

    public void setIndexVariableName(String indexVariableName) {
        this.indexVariableName = indexVariableName;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Variable: " + variableName);
        if (indexVariableName != null) {
            System.out.println(indent + "  Index Variable: " + indexVariableName);
        }
        if (iterable != null) {
            System.out.println(indent + "  Iterable:");
            iterable.print(indent + "    ");
        }
        if (template != null) {
            System.out.println(indent + "  Template:");
            template.print(indent + "    ");
        }
    }
}

