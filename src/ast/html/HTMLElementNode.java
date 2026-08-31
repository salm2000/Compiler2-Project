package ast.html;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class HTMLElementNode extends ASTNode {
    private String tagName;
    private List<HTMLAttributeNode> attributes = new ArrayList<>();
    private List<ASTNode> children = new ArrayList<>();
    private boolean isSelfClosing;

    public HTMLElementNode(String tagName, int lineNumber, boolean isSelfClosing) {
        super("HTMLElement", lineNumber);
        this.tagName = tagName;
        this.isSelfClosing = isSelfClosing;
    }

    public void addAttribute(HTMLAttributeNode attribute) {
        attributes.add(attribute);
    }

    public void addChild(ASTNode child) {
        children.add(child);
    }

    public String getTagName() {
        return tagName;
    }

    public boolean isSelfClosing() {
        return isSelfClosing;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Tag Name: " + tagName);
        System.out.println(indent + "  Self-Closing: " + isSelfClosing);
        System.out.println(indent + "  Attributes Count: " + attributes.size());
        if (!attributes.isEmpty()) {
            for (int i = 0; i < attributes.size(); i++) {
                System.out.println(indent + "    Attribute [" + (i + 1) + "]:");
                attributes.get(i).print(indent + "      ");
            }
        }
        System.out.println(indent + "  Children Count: " + children.size());
        if (!children.isEmpty()) {
            for (int i = 0; i < children.size(); i++) {
                System.out.println(indent + "    Child [" + (i + 1) + "]:");
                children.get(i).print(indent + "      ");
            }
        }
    }
}

