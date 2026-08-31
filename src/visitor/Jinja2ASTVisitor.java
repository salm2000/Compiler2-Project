package visitor;

import ast.ASTNode;
import ast.jinja2.*;
import antlr.Jinja2ParserBaseVisitor;
import antlr.Jinja2Parser;

public class Jinja2ASTVisitor extends Jinja2ParserBaseVisitor<ASTNode> {

    @Override
    public ASTNode visitTemplate(Jinja2Parser.TemplateContext ctx) {
        Jinja2TemplateNode template = new Jinja2TemplateNode(ctx.getStart().getLine());
        
        // Visit children in order to preserve the sequence
        for (int i = 0; i < ctx.getChildCount(); i++) {
            org.antlr.v4.runtime.tree.ParseTree child = ctx.getChild(i);
            
            // Skip EOF token
            if (child instanceof org.antlr.v4.runtime.tree.TerminalNode) {
                continue;
            }
            
            ASTNode childNode = null;
            if (child instanceof Jinja2Parser.TextContext) {
                childNode = visitText((Jinja2Parser.TextContext) child);
            } else if (child instanceof Jinja2Parser.JinjaBlockContext) {
                childNode = visitJinjaBlock((Jinja2Parser.JinjaBlockContext) child);
            } else if (child instanceof Jinja2Parser.TemplateContext) {
                // Nested template (shouldn't happen at top level, but handle it)
                childNode = visitTemplate((Jinja2Parser.TemplateContext) child);
            }
            
            if (childNode != null) {
                template.addBlock(childNode);
            }
        }
        
        return template;
    }

    @Override
    public ASTNode visitJinjaBlock(Jinja2Parser.JinjaBlockContext ctx) {
        if (ctx.variable() != null) {
            return visitVariable(ctx.variable());
        } else if (ctx.ifBlock() != null) {
            return visitIfBlock(ctx.ifBlock());
        } else if (ctx.forBlock() != null) {
            return visitForBlock(ctx.forBlock());
        } else if (ctx.block() != null) {
            return visitBlock(ctx.block());
        } else if (ctx.comment() != null) {
            // Comments are skipped, return null
            return null;
        }
        return null;
    }

    @Override
    public ASTNode visitVariable(Jinja2Parser.VariableContext ctx) {
        ASTNode expression = visitExpression(ctx.expression());
        return new Jinja2VariableNode(expression, ctx.getStart().getLine());
    }

    @Override
    public ASTNode visitIfBlock(Jinja2Parser.IfBlockContext ctx) {
        ASTNode condition = visitExpression(ctx.expression(0));
        ASTNode thenTemplate = visitTemplate(ctx.template(0));
        Jinja2IfBlockNode ifBlock = new Jinja2IfBlockNode(condition, thenTemplate, ctx.getStart().getLine());
        
        // Process elif blocks
        int elifCount = ctx.ELIF().size();
        for (int i = 0; i < elifCount; i++) {
            ASTNode elifCondition = visitExpression(ctx.expression(i + 1));
            ASTNode elifTemplate = visitTemplate(ctx.template(i + 1));
            Jinja2ElifBlockNode elifBlock = new Jinja2ElifBlockNode(elifCondition, elifTemplate, 
                ctx.ELIF(i).getSymbol().getLine());
            ifBlock.addElifBlock(elifBlock);
        }
        
        // Process else block
        if (ctx.ELSE() != null) {
            ASTNode elseTemplate = visitTemplate(ctx.template(ctx.template().size() - 1));
            ifBlock.setElseTemplate(elseTemplate);
        }
        
        return ifBlock;
    }

    @Override
    public ASTNode visitForBlock(Jinja2Parser.ForBlockContext ctx) {
        String variableName = ctx.ID(0).getText();
        String indexVariableName = null;
        if (ctx.COMMA() != null && ctx.ID().size() > 1) {
            indexVariableName = ctx.ID(1).getText();
        }
        ASTNode iterable = visitExpression(ctx.expression());
        ASTNode template = visitTemplate(ctx.template());
        
        Jinja2ForBlockNode forBlock = new Jinja2ForBlockNode(variableName, iterable, template, 
            ctx.getStart().getLine());
        if (indexVariableName != null) {
            forBlock.setIndexVariableName(indexVariableName);
        }
        
        return forBlock;
    }

    @Override
    public ASTNode visitBlock(Jinja2Parser.BlockContext ctx) {
        // For now, treat block as a simple template
        return visitTemplate(ctx.template());
    }

    @Override
    public ASTNode visitExpression(Jinja2Parser.ExpressionContext ctx) {
        // Handle binary operators
        if (ctx.OP() != null && ctx.expression().size() == 2) {
            String operator = ctx.OP().getText();
            ASTNode left = visitExpression(ctx.expression(0));
            ASTNode right = visitExpression(ctx.expression(1));
            return new Jinja2ExpressionNode(operator, left, right, ctx.getStart().getLine());
        }
        
        // Handle filter (pipe)
        if (ctx.PIPE() != null) {
            ASTNode left = visitExpression(ctx.expression(0));
            Jinja2Parser.FilterContext filterCtx = ctx.filter();
            String filterName = filterCtx.ID().getText();
            java.util.List<ASTNode> filterArgs = new java.util.ArrayList<>();
            if (filterCtx.LPAREN() != null && filterCtx.expression() != null) {
                for (Jinja2Parser.ExpressionContext argCtx : filterCtx.expression()) {
                    filterArgs.add(visitExpression(argCtx));
                }
            }
            Jinja2ExpressionNode expr = new Jinja2ExpressionNode("|", left, null, ctx.getStart().getLine());
            expr.setFilter(filterName, filterArgs);
            return expr;
        }
        
        // Handle unary minus
        if (ctx.MINUS() != null && ctx.expression().size() == 1) {
            ASTNode operand = visitExpression(ctx.expression(0));
            return new Jinja2ExpressionNode("-", null, operand, ctx.getStart().getLine());
        }
        
        // Handle NOT
        if (ctx.NOT() != null && ctx.expression().size() == 1) {
            ASTNode operand = visitExpression(ctx.expression(0));
            return new Jinja2ExpressionNode("not", null, operand, ctx.getStart().getLine());
        }
        
        // Handle parentheses
        if (ctx.LPAREN() != null && ctx.expression().size() == 1) {
            return visitExpression(ctx.expression(0));
        }
        
        // Handle literals
        if (ctx.ID() != null) {
            return new Jinja2ExpressionNode(ctx.ID().getText(), ctx.getStart().getLine());
        }
        if (ctx.NUMBER() != null) {
            return new Jinja2ExpressionNode(ctx.NUMBER().getText(), ctx.getStart().getLine());
        }
        if (ctx.STRING() != null) {
            String str = ctx.STRING().getText();
            // Remove quotes
            if (str.length() >= 2) {
                str = str.substring(1, str.length() - 1);
            }
            return new Jinja2ExpressionNode("\"" + str + "\"", ctx.getStart().getLine());
        }
        if (ctx.BOOLEAN() != null) {
            return new Jinja2ExpressionNode(ctx.BOOLEAN().getText(), ctx.getStart().getLine());
        }
        
        return null;
    }

    @Override
    public ASTNode visitText(Jinja2Parser.TextContext ctx) {
        if (ctx.TEXT() != null) {
            String text = ctx.TEXT().getText();
            if (!text.trim().isEmpty()) {
                return new Jinja2TextNode(text, ctx.TEXT().getSymbol().getLine());
            }
        }
        return null;
    }
}

