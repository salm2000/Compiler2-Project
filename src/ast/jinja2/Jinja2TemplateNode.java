package ast.jinja2;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class Jinja2TemplateNode extends ASTNode {
    private List<ASTNode> blocks = new ArrayList<>();

    public Jinja2TemplateNode(int lineNumber) {
        super("Jinja2Template", lineNumber);
    }

    public void addBlock(ASTNode block) {
        blocks.add(block);
    }

    public List<ASTNode> getBlocks() {
        return blocks;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Blocks Count: " + blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            System.out.println(indent + "    [" + (i + 1) + "]");
            blocks.get(i).print(indent + "      ");
        }
    }
}

