package visitor;

import ast.ASTNode;
import ast.html.*;
import antlr.HTMLBaseVisitor;
import antlr.HTMLParser;
import org.antlr.v4.runtime.tree.TerminalNode;

public class HTMLASTVisitor extends HTMLBaseVisitor<ASTNode> {

    @Override
    public ASTNode visitDocument(HTMLParser.DocumentContext ctx) {
        HTMLDocumentNode document = new HTMLDocumentNode(ctx.getStart().getLine());
        // Visit all node children
        for (HTMLParser.NodeContext nodeCtx : ctx.node()) {
            ASTNode node = visitNode(nodeCtx);
            if (node != null) {
                document.addNode(node);
            }
        }
        return document;
    }

    @Override
    public ASTNode visitNode(HTMLParser.NodeContext ctx) {
        if (ctx.element() != null) {
            return visitElement(ctx.element());
        } else if (ctx.TEXT() != null) {
            String text = ctx.TEXT().getText().trim();
            if (!text.isEmpty()) {
                return new HTMLTextNode(text, ctx.TEXT().getSymbol().getLine());
            }
        } else if (ctx.COMMENT() != null) {
            String comment = ctx.COMMENT().getText();
            return new HTMLCommentNode(comment, ctx.COMMENT().getSymbol().getLine());
        }
        return null;
    }

    @Override
    public ASTNode visitElement(HTMLParser.ElementContext ctx) {
        if (ctx.normalElement() != null) {
            return visitNormalElement(ctx.normalElement());
        } else if (ctx.selfClosingElement() != null) {
            return visitSelfClosingElement(ctx.selfClosingElement());
        } else if (ctx.scriptElement() != null) {
            return visitScriptElement(ctx.scriptElement());
        } else if (ctx.styleElement() != null) {
            return visitStyleElement(ctx.styleElement());
        }
        return null;
    }

    @Override
    public ASTNode visitNormalElement(HTMLParser.NormalElementContext ctx) {
        String tagName = ctx.elementName(0).ID().getText();
        int lineNumber = ctx.getStart().getLine();
        HTMLElementNode element = new HTMLElementNode(tagName, lineNumber, false);

        // Process attributes
        for (HTMLParser.AttributeContext attrCtx : ctx.attribute()) {
            HTMLAttributeNode attr = (HTMLAttributeNode) visitAttribute(attrCtx);
            if (attr != null) {
                element.addAttribute(attr);
            }
        }

        // Process children
        for (HTMLParser.NodeContext nodeCtx : ctx.node()) {
            ASTNode child = visitNode(nodeCtx);
            if (child != null) {
                element.addChild(child);
            }
        }

        return element;
    }

    @Override
    public ASTNode visitSelfClosingElement(HTMLParser.SelfClosingElementContext ctx) {
        String tagName = ctx.elementName().ID().getText();
        int lineNumber = ctx.getStart().getLine();
        HTMLElementNode element = new HTMLElementNode(tagName, lineNumber, true);

        // Process attributes
        for (HTMLParser.AttributeContext attrCtx : ctx.attribute()) {
            HTMLAttributeNode attr = (HTMLAttributeNode) visitAttribute(attrCtx);
            if (attr != null) {
                element.addAttribute(attr);
            }
        }

        return element;
    }

    @Override
    public ASTNode visitScriptElement(HTMLParser.ScriptElementContext ctx) {
        String scriptBody = ctx.SCRIPT_BODY() != null ? ctx.SCRIPT_BODY().getText() : "";
        return new HTMLScriptNode(scriptBody, ctx.getStart().getLine());
    }

    @Override
    public ASTNode visitStyleElement(HTMLParser.StyleElementContext ctx) {
        String styleBody = ctx.STYLE_BODY() != null ? ctx.STYLE_BODY().getText() : "";
        return new HTMLStyleNode(styleBody, ctx.getStart().getLine());
    }

    @Override
    public ASTNode visitAttribute(HTMLParser.AttributeContext ctx) {
        String name = ctx.ID().getText();
        String value = null;
        
        if (ctx.STRING() != null) {
            value = ctx.STRING().getText();
            // Remove quotes
            if (value.length() >= 2) {
                value = value.substring(1, value.length() - 1);
            }
        }
        
        return new HTMLAttributeNode(name, value, ctx.getStart().getLine());
    }
}

