package ast.css;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class CSSRuleNode extends ASTNode {
    private List<CSSSelectorNode> selectors = new ArrayList<>();
    private List<CSSDeclarationNode> declarations = new ArrayList<>();

    public CSSRuleNode(int lineNumber) {
        super("CSSRule", lineNumber);
    }

    public void addSelector(CSSSelectorNode selector) {
        selectors.add(selector);
    }

    public void addDeclaration(CSSDeclarationNode declaration) {
        declarations.add(declaration);
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Selectors Count: " + selectors.size());
        for (int i = 0; i < selectors.size(); i++) {
            System.out.println(indent + "    Selector [" + (i + 1) + "]:");
            selectors.get(i).print(indent + "      ");
        }
        System.out.println(indent + "  Declarations Count: " + declarations.size());
        for (int i = 0; i < declarations.size(); i++) {
            System.out.println(indent + "    Declaration [" + (i + 1) + "]:");
            declarations.get(i).print(indent + "      ");
        }
    }
}

