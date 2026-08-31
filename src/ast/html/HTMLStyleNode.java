package ast.html;

import ast.ASTNode;

public class HTMLStyleNode extends ASTNode {
    private String styleBody;

    public HTMLStyleNode(String styleBody, int lineNumber) {
        super("HTMLStyle", lineNumber);
        this.styleBody = styleBody;
    }

    public String getStyleBody() {
        return styleBody;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Style Body Length: " + styleBody.length() + " characters");
    }
}

