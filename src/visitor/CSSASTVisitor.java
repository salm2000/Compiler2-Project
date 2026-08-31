package visitor;

import ast.ASTNode;
import ast.css.*;
import antlr.CSSBaseVisitor;
import antlr.CSSParser;
import org.antlr.v4.runtime.tree.TerminalNode;

public class CSSASTVisitor extends CSSBaseVisitor<ASTNode> {

    @Override
    public ASTNode visitStylesheet(CSSParser.StylesheetContext ctx) {
        CSSStylesheetNode stylesheet = new CSSStylesheetNode(ctx.getStart().getLine());
        
        // Visit all children (rules and media queries)
        for (int i = 0; i < ctx.getChildCount(); i++) {
            if (ctx.getChild(i) instanceof CSSParser.RuleContext) {
                CSSRuleNode rule = (CSSRuleNode) visitRule((CSSParser.RuleContext) ctx.getChild(i));
                if (rule != null) {
                    stylesheet.addRule(rule);
                }
            } else if (ctx.getChild(i) instanceof CSSParser.MediaQueryContext) {
                CSSMediaQueryNode media = (CSSMediaQueryNode) visitMediaQuery((CSSParser.MediaQueryContext) ctx.getChild(i));
                if (media != null) {
                    stylesheet.addRule(media);
                }
            }
        }
        
        return stylesheet;
    }

    @Override
    public ASTNode visitRule(CSSParser.RuleContext ctx) {
        CSSRuleNode rule = new CSSRuleNode(ctx.getStart().getLine());
        
        // Process selectors
        CSSParser.SelectorListContext selectorListCtx = ctx.selectorList();
        for (CSSParser.SelectorContext selectorCtx : selectorListCtx.selector()) {
            CSSSelectorNode selector = (CSSSelectorNode) visitSelector(selectorCtx);
            if (selector != null) {
                rule.addSelector(selector);
            }
        }
        
        // Process declarations
        for (CSSParser.DeclarationContext declCtx : ctx.declaration()) {
            CSSDeclarationNode decl = (CSSDeclarationNode) visitDeclaration(declCtx);
            if (decl != null) {
                rule.addDeclaration(decl);
            }
        }
        
        return rule;
    }

    @Override
    public ASTNode visitMediaQuery(CSSParser.MediaQueryContext ctx) {
        String condition = ctx.mediaCondition().getText();
        CSSMediaQueryNode media = new CSSMediaQueryNode(condition, ctx.getStart().getLine());
        
        // Visit all rule children
        for (int i = 0; i < ctx.getChildCount(); i++) {
            if (ctx.getChild(i) instanceof CSSParser.RuleContext) {
                CSSRuleNode rule = (CSSRuleNode) visitRule((CSSParser.RuleContext) ctx.getChild(i));
                if (rule != null) {
                    media.addRule(rule);
                }
            }
        }
        
        return media;
    }

    @Override
    public ASTNode visitSelector(CSSParser.SelectorContext ctx) {
        CSSSelectorNode selector = new CSSSelectorNode(ctx.getStart().getLine());
        
        // Build selector string from simple selectors and combinators
        for (int i = 0; i < ctx.simpleSelector().size(); i++) {
            CSSParser.SimpleSelectorContext simpleCtx = ctx.simpleSelector(i);
            String simpleSelector = buildSimpleSelector(simpleCtx);
            selector.addSelectorPart(simpleSelector);
            
            if (i < ctx.combinator().size()) {
                String combinator = ctx.combinator(i).getText();
                selector.addSelectorPart(combinator);
            }
        }
        
        return selector;
    }

    private String buildSimpleSelector(CSSParser.SimpleSelectorContext ctx) {
        StringBuilder sb = new StringBuilder();
        
        if (ctx.elementName() != null) {
            if (ctx.elementName().STAR() != null) {
                sb.append("*");
            } else if (ctx.elementName().ID() != null) {
                sb.append(ctx.elementName().ID().getText());
            }
        }
        
        for (CSSParser.ClassSelectorContext classCtx : ctx.classSelector()) {
            sb.append(".").append(classCtx.ID().getText());
        }
        
        for (CSSParser.IdSelectorContext idCtx : ctx.idSelector()) {
            sb.append("#").append(idCtx.ID().getText());
        }
        
        for (CSSParser.AttributeSelectorContext attrCtx : ctx.attributeSelector()) {
            sb.append("[").append(attrCtx.ID().getText());
            if (attrCtx.STRING() != null) {
                sb.append("=").append(attrCtx.STRING().getText());
            }
            sb.append("]");
        }
        
        for (CSSParser.PseudoSelectorContext pseudoCtx : ctx.pseudoSelector()) {
            if (pseudoCtx.COLON().size() == 2) {
                sb.append("::");
            } else {
                sb.append(":");
            }
            sb.append(pseudoCtx.ID().getText());
        }
        
        return sb.toString();
    }

    @Override
    public ASTNode visitDeclaration(CSSParser.DeclarationContext ctx) {
        String property = ctx.property().ID().getText();
        String value = buildValue(ctx.value());
        return new CSSDeclarationNode(property, value, ctx.getStart().getLine());
    }

    private String buildValue(CSSParser.ValueContext ctx) {
        StringBuilder sb = new StringBuilder();
        for (CSSParser.ValueItemContext itemCtx : ctx.valueItem()) {
            if (itemCtx.NUMBER() != null) {
                sb.append(itemCtx.NUMBER().getText());
                if (itemCtx.UNIT() != null) {
                    sb.append(itemCtx.UNIT().getText());
                }
            } else if (itemCtx.COLOR() != null) {
                sb.append(itemCtx.COLOR().getText());
            } else if (itemCtx.STRING() != null) {
                sb.append(itemCtx.STRING().getText());
            } else if (itemCtx.ID() != null) {
                sb.append(itemCtx.ID().getText());
            } else if (itemCtx.functionCall() != null) {
                sb.append(buildFunctionCall(itemCtx.functionCall()));
            } else if (itemCtx.COMMA() != null) {
                sb.append(",");
            }
            sb.append(" ");
        }
        return sb.toString().trim();
    }

    private String buildFunctionCall(CSSParser.FunctionCallContext ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append(ctx.ID().getText()).append("(");
        for (int i = 0; i < ctx.value().size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(buildValue(ctx.value(i)));
        }
        sb.append(")");
        return sb.toString();
    }
}

