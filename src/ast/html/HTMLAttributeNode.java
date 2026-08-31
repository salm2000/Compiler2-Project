package ast.html;

import ast.ASTNode;

public class HTMLAttributeNode extends ASTNode {
    private String name;
    private String value;

    public HTMLAttributeNode(String name, String value, int lineNumber) {
        super("HTMLAttribute", lineNumber);
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Name: " + name);
        System.out.println(indent + "  Value: " + (value != null ? value : "(no value)"));
    }
}

