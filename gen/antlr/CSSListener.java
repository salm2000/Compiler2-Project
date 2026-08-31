// Generated from CSS.g4 by ANTLR 4.13.2

package antlr;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link CSSParser}.
 */
public interface CSSListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link CSSParser#stylesheet}.
	 * @param ctx the parse tree
	 */
	void enterStylesheet(CSSParser.StylesheetContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#stylesheet}.
	 * @param ctx the parse tree
	 */
	void exitStylesheet(CSSParser.StylesheetContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#rule}.
	 * @param ctx the parse tree
	 */
	void enterRule(CSSParser.RuleContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#rule}.
	 * @param ctx the parse tree
	 */
	void exitRule(CSSParser.RuleContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#mediaQuery}.
	 * @param ctx the parse tree
	 */
	void enterMediaQuery(CSSParser.MediaQueryContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#mediaQuery}.
	 * @param ctx the parse tree
	 */
	void exitMediaQuery(CSSParser.MediaQueryContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#mediaCondition}.
	 * @param ctx the parse tree
	 */
	void enterMediaCondition(CSSParser.MediaConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#mediaCondition}.
	 * @param ctx the parse tree
	 */
	void exitMediaCondition(CSSParser.MediaConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#selectorList}.
	 * @param ctx the parse tree
	 */
	void enterSelectorList(CSSParser.SelectorListContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#selectorList}.
	 * @param ctx the parse tree
	 */
	void exitSelectorList(CSSParser.SelectorListContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#selector}.
	 * @param ctx the parse tree
	 */
	void enterSelector(CSSParser.SelectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#selector}.
	 * @param ctx the parse tree
	 */
	void exitSelector(CSSParser.SelectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#simpleSelector}.
	 * @param ctx the parse tree
	 */
	void enterSimpleSelector(CSSParser.SimpleSelectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#simpleSelector}.
	 * @param ctx the parse tree
	 */
	void exitSimpleSelector(CSSParser.SimpleSelectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#elementName}.
	 * @param ctx the parse tree
	 */
	void enterElementName(CSSParser.ElementNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#elementName}.
	 * @param ctx the parse tree
	 */
	void exitElementName(CSSParser.ElementNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#classSelector}.
	 * @param ctx the parse tree
	 */
	void enterClassSelector(CSSParser.ClassSelectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#classSelector}.
	 * @param ctx the parse tree
	 */
	void exitClassSelector(CSSParser.ClassSelectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#idSelector}.
	 * @param ctx the parse tree
	 */
	void enterIdSelector(CSSParser.IdSelectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#idSelector}.
	 * @param ctx the parse tree
	 */
	void exitIdSelector(CSSParser.IdSelectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#attributeSelector}.
	 * @param ctx the parse tree
	 */
	void enterAttributeSelector(CSSParser.AttributeSelectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#attributeSelector}.
	 * @param ctx the parse tree
	 */
	void exitAttributeSelector(CSSParser.AttributeSelectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#pseudoSelector}.
	 * @param ctx the parse tree
	 */
	void enterPseudoSelector(CSSParser.PseudoSelectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#pseudoSelector}.
	 * @param ctx the parse tree
	 */
	void exitPseudoSelector(CSSParser.PseudoSelectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#combinator}.
	 * @param ctx the parse tree
	 */
	void enterCombinator(CSSParser.CombinatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#combinator}.
	 * @param ctx the parse tree
	 */
	void exitCombinator(CSSParser.CombinatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#declaration}.
	 * @param ctx the parse tree
	 */
	void enterDeclaration(CSSParser.DeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#declaration}.
	 * @param ctx the parse tree
	 */
	void exitDeclaration(CSSParser.DeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#property}.
	 * @param ctx the parse tree
	 */
	void enterProperty(CSSParser.PropertyContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#property}.
	 * @param ctx the parse tree
	 */
	void exitProperty(CSSParser.PropertyContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#value}.
	 * @param ctx the parse tree
	 */
	void enterValue(CSSParser.ValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#value}.
	 * @param ctx the parse tree
	 */
	void exitValue(CSSParser.ValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#valueItem}.
	 * @param ctx the parse tree
	 */
	void enterValueItem(CSSParser.ValueItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#valueItem}.
	 * @param ctx the parse tree
	 */
	void exitValueItem(CSSParser.ValueItemContext ctx);
	/**
	 * Enter a parse tree produced by {@link CSSParser#functionCall}.
	 * @param ctx the parse tree
	 */
	void enterFunctionCall(CSSParser.FunctionCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link CSSParser#functionCall}.
	 * @param ctx the parse tree
	 */
	void exitFunctionCall(CSSParser.FunctionCallContext ctx);
}