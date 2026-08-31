package ast.html;

import ast.ASTNode;

public class HTMLCommentNode extends ASTNode {
    private String comment;

    public HTMLCommentNode(String comment, int lineNumber) {
        super("HTMLComment", lineNumber);
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Comment: " + comment);
    }
}

