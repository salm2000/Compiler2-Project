package ast.jinja2;

import ast.ASTNode;

public class Jinja2TextNode extends ASTNode {
    private String text;

    public Jinja2TextNode(String text, int lineNumber) {
        super("Jinja2Text", lineNumber);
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

