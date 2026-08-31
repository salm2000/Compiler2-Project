// Generated from Jinja2Parser.g4 by ANTLR 4.13.2

package antlr;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link Jinja2Parser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface Jinja2ParserVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#template}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTemplate(Jinja2Parser.TemplateContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#jinjaBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitJinjaBlock(Jinja2Parser.JinjaBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#variable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariable(Jinja2Parser.VariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#ifBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfBlock(Jinja2Parser.IfBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#forBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForBlock(Jinja2Parser.ForBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlock(Jinja2Parser.BlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#comment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComment(Jinja2Parser.CommentContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpression(Jinja2Parser.ExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#filter}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFilter(Jinja2Parser.FilterContext ctx);
	/**
	 * Visit a parse tree produced by {@link Jinja2Parser#text}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitText(Jinja2Parser.TextContext ctx);
}