// Generated from C:/Users/Omar/Desktop/Compiler/src/antlr/Product.g4 by ANTLR 4.13.1
package antlr;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link ProductParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface ProductVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link ProductParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(ProductParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProductParser#product}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProduct(ProductParser.ProductContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProductParser#productField}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProductField(ProductParser.ProductFieldContext ctx);
}