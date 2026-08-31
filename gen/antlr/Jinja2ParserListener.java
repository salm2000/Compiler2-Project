// Generated from Jinja2Parser.g4 by ANTLR 4.13.2

package antlr;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link Jinja2Parser}.
 */
public interface Jinja2ParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#template}.
	 * @param ctx the parse tree
	 */
	void enterTemplate(Jinja2Parser.TemplateContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#template}.
	 * @param ctx the parse tree
	 */
	void exitTemplate(Jinja2Parser.TemplateContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#jinjaBlock}.
	 * @param ctx the parse tree
	 */
	void enterJinjaBlock(Jinja2Parser.JinjaBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#jinjaBlock}.
	 * @param ctx the parse tree
	 */
	void exitJinjaBlock(Jinja2Parser.JinjaBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#variable}.
	 * @param ctx the parse tree
	 */
	void enterVariable(Jinja2Parser.VariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#variable}.
	 * @param ctx the parse tree
	 */
	void exitVariable(Jinja2Parser.VariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#ifBlock}.
	 * @param ctx the parse tree
	 */
	void enterIfBlock(Jinja2Parser.IfBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#ifBlock}.
	 * @param ctx the parse tree
	 */
	void exitIfBlock(Jinja2Parser.IfBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#forBlock}.
	 * @param ctx the parse tree
	 */
	void enterForBlock(Jinja2Parser.ForBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#forBlock}.
	 * @param ctx the parse tree
	 */
	void exitForBlock(Jinja2Parser.ForBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#block}.
	 * @param ctx the parse tree
	 */
	void enterBlock(Jinja2Parser.BlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#block}.
	 * @param ctx the parse tree
	 */
	void exitBlock(Jinja2Parser.BlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#comment}.
	 * @param ctx the parse tree
	 */
	void enterComment(Jinja2Parser.CommentContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#comment}.
	 * @param ctx the parse tree
	 */
	void exitComment(Jinja2Parser.CommentContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#expression}.
	 * @param ctx the parse tree
	 */
	void enterExpression(Jinja2Parser.ExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#expression}.
	 * @param ctx the parse tree
	 */
	void exitExpression(Jinja2Parser.ExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#filter}.
	 * @param ctx the parse tree
	 */
	void enterFilter(Jinja2Parser.FilterContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#filter}.
	 * @param ctx the parse tree
	 */
	void exitFilter(Jinja2Parser.FilterContext ctx);
	/**
	 * Enter a parse tree produced by {@link Jinja2Parser#text}.
	 * @param ctx the parse tree
	 */
	void enterText(Jinja2Parser.TextContext ctx);
	/**
	 * Exit a parse tree produced by {@link Jinja2Parser#text}.
	 * @param ctx the parse tree
	 */
	void exitText(Jinja2Parser.TextContext ctx);
}