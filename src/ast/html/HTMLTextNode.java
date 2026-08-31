package ast.html;

import ast.ASTNode;

public class HTMLTextNode extends ASTNode {
    private String text;

    public HTMLTextNode(String text, int lineNumber) {
        super("HTMLText", lineNumber);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Text: \"" + text.replace("\n", "\\n").replace("\r", "\\r") + "\"");
    }
}

