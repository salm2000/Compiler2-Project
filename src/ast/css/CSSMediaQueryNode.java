package ast.css;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class CSSMediaQueryNode extends ASTNode {
    private String condition;
    private List<CSSRuleNode> rules = new ArrayList<>();

    public CSSMediaQueryNode(String condition, int lineNumber) {
        super("CSSMediaQuery", lineNumber);
        this.condition = condition;
    }

    public void addRule(CSSRuleNode rule) {
        rules.add(rule);
    }

    public String getCondition() {
        return condition;
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Condition: " + condition);
        System.out.println(indent + "  Rules Count: " + rules.size());
        for (int i = 0; i < rules.size(); i++) {
            System.out.println(indent + "    Rule [" + (i + 1) + "]:");
            rules.get(i).print(indent + "      ");
        }
    }
}

