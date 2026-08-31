package ast.css;

import ast.ASTNode;

public class CSSDeclarationNode extends ASTNode {
    private String property;
    private String value;

    public CSSDeclarationNode(String property, String value, int lineNumber) {
        super("CSSDeclaration", lineNumber);
        this.property = property;
        this.value = value;
    }

    public String getProperty() {
        return property;
    }

    public String getValue() {
        return value;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Property: " + property);
        System.out.println(indent + "  Value: " + value);
    }
}

