package ast.html;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class HTMLDocumentNode extends ASTNode {
    private List<ASTNode> nodes = new ArrayList<>();

    public HTMLDocumentNode(int lineNumber) {
        super("HTMLDocument", lineNumber);
    }

    public void addNode(ASTNode node) {
        nodes.add(node);
    }

    public List<ASTNode> getNodes() {
        return nodes;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Nodes Count: " + nodes.size());
        for (int i = 0; i < nodes.size(); i++) {
            System.out.println(indent + "    [" + (i + 1) + "]");
            nodes.get(i).print(indent + "      ");
        }
    }
}

