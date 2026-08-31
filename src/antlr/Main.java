package antlr;

import ast.ASTNode;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import visitor.ASTBuilderVisitor;

public class Main {

    public static void main(String[] args) throws Exception {
        String input =
                "product {\n" +
                "  name = \"Laptop\"\n" +
                "  price = 1200\n" +
                "  image = \"laptop.png\"\n" +
                "  details = \"Gaming laptop\"\n" +
                "}\n";

        CharStream charStream = CharStreams.fromString(input);
        ProductLexer lexer = new ProductLexer(charStream);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ProductParser parser = new ProductParser(tokens);
        ParseTree tree = parser.program();

        ASTBuilderVisitor visitor = new ASTBuilderVisitor();
        ASTNode ast = visitor.visit(tree);
        ast.print("");

        //  System.out.println(tree.toStringTree(parser));
    }
}


