package ast.jinja2;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class Jinja2IfBlockNode extends ASTNode {
    private ASTNode condition;
    private ASTNode thenTemplate;
    private List<Jinja2ElifBlockNode> elifBlocks = new ArrayList<>();
    private ASTNode elseTemplate;

    public Jinja2IfBlockNode(ASTNode condition, ASTNode thenTemplate, int lineNumber) {
        super("Jinja2IfBlock", lineNumber);
        this.condition = condition;
        this.thenTemplate = thenTemplate;
    }

    public void addElifBlock(Jinja2ElifBlockNode elifBlock) {
        elifBlocks.add(elifBlock);
    }

    public void setElseTemplate(ASTNode elseTemplate) {
        this.elseTemplate = elseTemplate;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        if (condition != null) {
            System.out.println(indent + "  Condition:");
            condition.print(indent + "    ");
        }
        if (thenTemplate != null) {
            System.out.println(indent + "  Then Template:");
            thenTemplate.print(indent + "    ");
        }
        if (!elifBlocks.isEmpty()) {
            System.out.println(indent + "  Elif Blocks Count: " + elifBlocks.size());
            for (int i = 0; i < elifBlocks.size(); i++) {
                System.out.println(indent + "    Elif [" + (i + 1) + "]:");
                elifBlocks.get(i).print(indent + "      ");
            }
        }
        if (elseTemplate != null) {
            System.out.println(indent + "  Else Template:");
            elseTemplate.print(indent + "    ");
        }
    }
}

