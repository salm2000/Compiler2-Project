// Generated from C:/Users/Omar/Desktop/Compiler/src/antlr/Product.g4 by ANTLR 4.13.1
package antlr;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link ProductParser}.
 */
public interface ProductListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link ProductParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(ProductParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProductParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(ProductParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProductParser#product}.
	 * @param ctx the parse tree
	 */
	void enterProduct(ProductParser.ProductContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProductParser#product}.
	 * @param ctx the parse tree
	 */
	void exitProduct(ProductParser.ProductContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProductParser#productField}.
	 * @param ctx the parse tree
	 */
	void enterProductField(ProductParser.ProductFieldContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProductParser#productField}.
	 * @param ctx the parse tree
	 */
	void exitProductField(ProductParser.ProductFieldContext ctx);
}