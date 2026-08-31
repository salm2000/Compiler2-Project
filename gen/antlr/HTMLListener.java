// Generated from HTML.g4 by ANTLR 4.13.2

package antlr;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link HTMLParser}.
 */
public interface HTMLListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link HTMLParser#document}.
	 * @param ctx the parse tree
	 */
	void enterDocument(HTMLParser.DocumentContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#document}.
	 * @param ctx the parse tree
	 */
	void exitDocument(HTMLParser.DocumentContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#node}.
	 * @param ctx the parse tree
	 */
	void enterNode(HTMLParser.NodeContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#node}.
	 * @param ctx the parse tree
	 */
	void exitNode(HTMLParser.NodeContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#element}.
	 * @param ctx the parse tree
	 */
	void enterElement(HTMLParser.ElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#element}.
	 * @param ctx the parse tree
	 */
	void exitElement(HTMLParser.ElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#normalElement}.
	 * @param ctx the parse tree
	 */
	void enterNormalElement(HTMLParser.NormalElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#normalElement}.
	 * @param ctx the parse tree
	 */
	void exitNormalElement(HTMLParser.NormalElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#selfClosingElement}.
	 * @param ctx the parse tree
	 */
	void enterSelfClosingElement(HTMLParser.SelfClosingElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#selfClosingElement}.
	 * @param ctx the parse tree
	 */
	void exitSelfClosingElement(HTMLParser.SelfClosingElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#scriptElement}.
	 * @param ctx the parse tree
	 */
	void enterScriptElement(HTMLParser.ScriptElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#scriptElement}.
	 * @param ctx the parse tree
	 */
	void exitScriptElement(HTMLParser.ScriptElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#styleElement}.
	 * @param ctx the parse tree
	 */
	void enterStyleElement(HTMLParser.StyleElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#styleElement}.
	 * @param ctx the parse tree
	 */
	void exitStyleElement(HTMLParser.StyleElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#elementName}.
	 * @param ctx the parse tree
	 */
	void enterElementName(HTMLParser.ElementNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#elementName}.
	 * @param ctx the parse tree
	 */
	void exitElementName(HTMLParser.ElementNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link HTMLParser#attribute}.
	 * @param ctx the parse tree
	 */
	void enterAttribute(HTMLParser.AttributeContext ctx);
	/**
	 * Exit a parse tree produced by {@link HTMLParser#attribute}.
	 * @param ctx the parse tree
	 */
	void exitAttribute(HTMLParser.AttributeContext ctx);
}