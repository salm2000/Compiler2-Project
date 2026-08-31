package ast.css;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class CSSSelectorNode extends ASTNode {
    private List<String> selectorParts = new ArrayList<>();

    public CSSSelectorNode(int lineNumber) {
        super("CSSSelector", lineNumber);
    }

    public void addSelectorPart(String part) {
        selectorParts.add(part);
    }

    public List<String> getSelectorParts() {
        return selectorParts;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Selector: " + String.join(" ", selectorParts));
    }
}

