package ast.css;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class CSSStylesheetNode extends ASTNode {
    private List<ASTNode> rules = new ArrayList<>();

    public CSSStylesheetNode(int lineNumber) {
        super("CSSStylesheet", lineNumber);
    }

    public void addRule(ASTNode rule) {
        rules.add(rule);
    }

    public List<ASTNode> getRules() {
        return rules;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Rules Count: " + rules.size());
        for (int i = 0; i < rules.size(); i++) {
            System.out.println(indent + "    [" + (i + 1) + "]");
            rules.get(i).print(indent + "      ");
        }
    }
}

