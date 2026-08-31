package ast.html;

import ast.ASTNode;

public class HTMLScriptNode extends ASTNode {
    private String scriptBody;

    public HTMLScriptNode(String scriptBody, int lineNumber) {
        super("HTMLScript", lineNumber);
        this.scriptBody = scriptBody;
    }

    public String getScriptBody() {
        return scriptBody;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Script Body Length: " + scriptBody.length() + " characters");
    }
}

