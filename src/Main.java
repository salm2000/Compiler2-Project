import antlr.*;
import ast.ASTNode;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import visitor.*;
import symbol.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import semantic.SemanticAnalyzer;
import semantic.SemanticTestUnit;

public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java Main <language> [file]");
            System.out.println("Languages: python, jinja2, html, css, product, symbol");
            System.out.println("Examples:");
            System.out.println("  java Main html              - Test HTML with built-in code");
            System.out.println("  java Main html test.html    - Test HTML from file");
            System.out.println("  java Main css test.css      - Test CSS from file");
            System.out.println("  java Main semantic test.py  - Semantic analysis only (no AST dump)");
            return;
        }

        String language = args[0].toLowerCase();
        String filePath = args.length > 1 ? args[1] : null;

        switch (language) {
            case "python":
                if (filePath != null) {
                    testPythonFromFile(filePath);
                } else {
                    testPython();
                }
                break;
            case "jinja2":
                if (filePath != null) {
                    testJinja2FromFile(filePath);
                } else {
                    testJinja2();
                }
                break;
            case "html":
                if (filePath != null) {
                    testHTMLFromFile(filePath);
                } else {
                    // محاولة قراءة test_input.txt إذا كان موجوداً
                    try {
                        testHTMLFromFile("my_test.html");
                    } catch (Exception e) {
                        // إذا لم يوجد الملف، استخدم الكود المدمج
                        testHTML();
                    }
                }
                break;
            case "css":
                if (filePath != null) {
                    testCSSFromFile(filePath);
                } else {
                    testCSS();
                }
                break;
            case "product":
                if (filePath != null) {
                    testProduct(filePath);
                } else {
                    // محاولة قراءة test_product.txt إذا كان موجوداً
                    try {
                        testProduct("test_product.txt");
                    } catch (Exception e) {
                        // إذا لم يوجد الملف، استخدم مثال مدمج
                        testProductWithString();
                    }
                }
                break;
            case "semantic":
                if (filePath != null) {
                    testSemanticOnly(filePath);
                } else {
                    System.out.println("Usage: java Main semantic <file.py>");
                    System.out.println("Example: java Main semantic test_undefined.py");
                }
                break;
            case "symbol":
                testSymbolTable();
                break;
            default:
                System.out.println("Unknown language: " + language);
                System.out.println("Supported languages: python, jinja2, html, css, product, symbol");
        }
    }

    private static void testPython() throws Exception {
        System.out.println("=== Testing Python Parser ===");
        String input =
                "x = 10\n" +
                        "y = 20\n" +
                        "if x > y:\n" +
                        "    print(\"x is greater\")\n" +
                        "else:\n" +
                        "    print(\"y is greater\")\n" +
                        "for i in [1, 2, 3]:\n" +
                        "    print(i)\n";

        CharStream cs = CharStreams.fromString(input);
        PythonLexer lexer = new PythonLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PythonParser parser = new PythonParser(tokens);
        ParseTree tree = parser.program();

        // بناء AST
        PythonASTVisitor visitor = new PythonASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }

        // --- Semantic Analysis ---
        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        semanticAnalyzer.analyze(ast);
        semanticAnalyzer.printReport();
    }

    private static void testPythonFromFile(String filePath) throws Exception {
        System.out.println("=== Testing Python Parser from File: " + filePath + " ===");

        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        String code = new String(bytes, StandardCharsets.UTF_8);

        CharStream cs = CharStreams.fromString(code);
        PythonLexer lexer = new PythonLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PythonParser parser = new PythonParser(tokens);

        // إضافة error recovery
        parser.removeErrorListeners();
        parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
            @Override
            public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                    Object offendingSymbol,
                                    int line, int charPositionInLine,
                                    String msg,
                                    org.antlr.v4.runtime.RecognitionException e) {
                // تجاهل الأخطاء والاستمرار
            }
        });

        ParseTree tree = parser.program();

        // بناء AST
        PythonASTVisitor visitor = new PythonASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }

        // --- Semantic Analysis ---
        SemanticAnalyzer semanticAnalyzerFile = new SemanticAnalyzer();
        semanticAnalyzerFile.analyze(ast);
        semanticAnalyzerFile.printReport();
    }

    private static void testJinja2() throws Exception {
        System.out.println("=== Testing Jinja2 Parser ===");
        String input =
                "Hello {{ name }}!\n" +
                        "{% if age > 18 %}\n" +
                        "    You are an adult.\n" +
                        "{% else %}\n" +
                        "    You are a minor.\n" +
                        "{% endif %}\n" +
                        "{% for item in items %}\n" +
                        "    {{ item }}\n" +
                        "{% endfor %}\n";

        CharStream cs = CharStreams.fromString(input);
        Jinja2Lexer lexer = new Jinja2Lexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        Jinja2Parser parser = new Jinja2Parser(tokens);
        ParseTree tree = parser.template();

        // بناء AST
        Jinja2ASTVisitor visitor = new Jinja2ASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }
    }

    private static void testJinja2FromFile(String filePath) throws Exception {
        System.out.println("=== Testing Jinja2 Parser from File: " + filePath + " ===");

        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        String code = new String(bytes, StandardCharsets.UTF_8);

        CharStream cs = CharStreams.fromString(code);
        Jinja2Lexer lexer = new Jinja2Lexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        Jinja2Parser parser = new Jinja2Parser(tokens);

        // إضافة error recovery
        parser.removeErrorListeners();
        parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
            @Override
            public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                    Object offendingSymbol,
                                    int line, int charPositionInLine,
                                    String msg,
                                    org.antlr.v4.runtime.RecognitionException e) {
                // تجاهل الأخطاء والاستمرار
            }
        });

        ParseTree tree = parser.template();

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // بناء AST
        Jinja2ASTVisitor visitor = new Jinja2ASTVisitor();
        ASTNode ast = visitor.visit(tree);

        // طباعة AST
        System.out.println("\n======================================================================");
        System.out.println("                    ABSTRACT SYNTAX TREE (AST)");
        System.out.println("======================================================================\n");
        if (ast != null) {
            ast.printTree();
        } else {
            System.out.println("AST is null!");
        }
    }

    private static void testHTML() throws Exception {
        System.out.println("=== Testing HTML Parser ===");
        String input =
                "<html>\n" +
                        "  <head>\n" +
                        "    <title>Test Page</title>\n" +
                        "  </head>\n" +
                        "  <body>\n" +
                        "    <h1>Hello World</h1>\n" +
                        "    <p class=\"intro\">This is a test.</p>\n" +
                        "    <img src=\"image.jpg\" alt=\"Image\" />\n" +
                        "  </body>\n" +
                        "</html>\n";

        CharStream cs = CharStreams.fromString(input);
        HTMLLexer lexer = new HTMLLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        HTMLParser parser = new HTMLParser(tokens);
        ParseTree tree = parser.document();

        // بناء AST
        HTMLASTVisitor visitor = new HTMLASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }
    }

    private static void testHTMLFromFile(String filePath) throws Exception {
        System.out.println("=== Testing HTML Parser from File: " + filePath + " ===");

        // قراءة الملف باستخدام Files.readAllBytes (متوافق مع Java 8)
        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        String code = new String(bytes, StandardCharsets.UTF_8);

        CharStream cs = CharStreams.fromString(code);
        HTMLLexer lexer = new HTMLLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        HTMLParser parser = new HTMLParser(tokens);

        // إضافة error recovery - تجاهل الأخطاء والاستمرار في parsing
        parser.removeErrorListeners();
        parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
            @Override
            public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                    Object offendingSymbol,
                                    int line, int charPositionInLine,
                                    String msg,
                                    org.antlr.v4.runtime.RecognitionException e) {
                // تجاهل الأخطاء والاستمرار
            }
        });

        ParseTree tree = parser.document();

        // بناء AST
        HTMLASTVisitor visitor = new HTMLASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }
    }

    private static void testCSS() throws Exception {
        System.out.println("=== Testing CSS Parser ===");
        String input =
                "body {\n" +
                        "    margin: 0;\n" +
                        "    padding: 20px;\n" +
                        "    background-color: #ffffff;\n" +
                        "}\n" +
                        ".header {\n" +
                        "    font-size: 24px;\n" +
                        "    color: rgb(255, 0, 0);\n" +
                        "}\n" +
                        "#main {\n" +
                        "    width: 100%;\n" +
                        "    height: calc(100vh - 50px);\n" +
                        "}\n";

        CharStream cs = CharStreams.fromString(input);
        CSSLexer lexer = new CSSLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CSSParser parser = new CSSParser(tokens);
        ParseTree tree = parser.stylesheet();

        // بناء AST
        CSSASTVisitor visitor = new CSSASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }
    }

    private static void testCSSFromFile(String filePath) throws Exception {
        System.out.println("=== Testing CSS Parser from File: " + filePath + " ===");

        CharStream cs = CharStreams.fromFileName(filePath);
        CSSLexer lexer = new CSSLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CSSParser parser = new CSSParser(tokens);

        // إضافة error recovery - تجاهل الأخطاء والاستمرار في parsing
        parser.removeErrorListeners();
        parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
            @Override
            public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                    Object offendingSymbol,
                                    int line, int charPositionInLine,
                                    String msg,
                                    org.antlr.v4.runtime.RecognitionException e) {
                // تجاهل الأخطاء والاستمرار
            }
        });

        ParseTree tree = parser.stylesheet();

        // بناء AST
        CSSASTVisitor visitor = new CSSASTVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة AST
        if (ast != null) {
            ast.printTree();
        }
    }

    private static void testProduct(String filePath) throws Exception {
        System.out.println("=== Testing Product Parser ===");
        System.out.println("Reading from file: " + filePath);

        // Read from file using Files.readAllBytes (compatible with Java 8+)
        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        String input = new String(bytes, StandardCharsets.UTF_8);

        // Print file content for confirmation
        System.out.println("\n--- File Content ---");
        System.out.println(input);
        System.out.println("--- End of File Content ---\n");

        CharStream cs = CharStreams.fromString(input);
        ProductLexer lexer = new ProductLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ProductParser parser = new ProductParser(tokens);
        ParseTree tree = parser.program();

        // بناء AST باستخدام Visitor
        ASTBuilderVisitor visitor = new ASTBuilderVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة الشجرة كاملة بشكل منسق
        ast.printTree();

        // طباعة Symbol Table
        System.out.println("\n");
        System.out.println("==================================================================================");
        System.out.println("                    SYMBOL TABLE");
        System.out.println("==================================================================================");
        System.out.println();
        visitor.getSymbolTable().printFormatted();
        System.out.println();
        visitor.getSymbolTable().printStatistics();
        System.out.println();
        System.out.println("==================================================================================");
    }

    private static void testProductWithString() throws Exception {
        System.out.println("=== Testing Product Parser (Built-in Example) ===");
        String input =
                "product {\n" +
                        "  name = \"Test Product\"\n" +
                        "  price = 100.0\n" +
                        "  image = \"test.jpg\"\n" +
                        "  details = \"This is a test product\"\n" +
                        "}\n";

        System.out.println("\n--- Input Code ---");
        System.out.println(input);
        System.out.println("--- End of Input Code ---\n");

        CharStream cs = CharStreams.fromString(input);
        ProductLexer lexer = new ProductLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ProductParser parser = new ProductParser(tokens);
        ParseTree tree = parser.program();

        // بناء AST باستخدام Visitor
        ASTBuilderVisitor visitor = new ASTBuilderVisitor();
        ASTNode ast = visitor.visit(tree);

        System.out.println("\n--- Parse Tree ---");
        System.out.println(tree.toStringTree(parser));

        // طباعة الشجرة كاملة بشكل منسق
        ast.printTree();

        // طباعة Symbol Table
        System.out.println("\n");
        System.out.println("==================================================================================");
        System.out.println("                    SYMBOL TABLE");
        System.out.println("==================================================================================");
        System.out.println();
        visitor.getSymbolTable().printFormatted();
        System.out.println();
        visitor.getSymbolTable().printStatistics();
        System.out.println();
        System.out.println("==================================================================================");
    }

    /**
     * Semantic-only mode: parses the Python file, runs the SemanticAnalyzer,
     * and prints ONLY the semantic analysis report to the terminal.
     * No parse-tree dump, no AST print — clean terminal output.
     */
    private static void testSemanticOnly(String filePath) throws Exception {
        System.out.println(repeat("=", 80));
        System.out.println("  SEMANTIC ANALYSIS");
        System.out.println("  File : " + filePath);
        System.out.println(repeat("=", 80));

        // Read source file
        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        String code  = new String(bytes, StandardCharsets.UTF_8);

        // Print source code with line numbers
        System.out.println();
        System.out.println("  Source Code:");
        System.out.println(repeat("-", 80));
        String[] lines = code.split("\\n", -1);
        for (int i = 0; i < lines.length; i++) {
            System.out.printf("  %3d | %s%n", i + 1, lines[i]);
        }
        System.out.println(repeat("-", 80));

        SemanticTestUnit testUnit = new SemanticTestUnit();
        testUnit.analyzeSource(code);
        if (testUnit.hasSyntaxErrors()) {
            testUnit.printSyntaxReport();
        } else {
            testUnit.printReport();
        }
    }

    /** Utility used by testSemanticOnly for separator lines. */
    private static String repeat(String ch, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }

    private static void testSymbolTable() {
        System.out.println("=== Testing Symbol Table ===");
        System.out.println();

        // إنشاء جدول رموز جديد
        SymbolTable symbolTable = new SymbolTable();

        // إضافة رموز في الـ global scope
        System.out.println("1. Adding symbols to global scope:");
        symbolTable.addSymbol("x", SymbolType.VARIABLE, "int", 1, 10);
        symbolTable.addSymbol("y", SymbolType.VARIABLE, "int", 2, 20);
        symbolTable.addSymbol("name", SymbolType.VARIABLE, "String", 3, "John");
        symbolTable.addSymbol("calculate", SymbolType.FUNCTION, "int", 4);
        System.out.println("   Added: x, y, name, calculate");
        System.out.println();

        // إدخال scope جديد
        System.out.println("2. Entering new scope:");
        symbolTable.enterScope();
        symbolTable.addSymbol("temp", SymbolType.VARIABLE, "int", 5, 100);
        symbolTable.addSymbol("result", SymbolType.VARIABLE, "int", 6);
        System.out.println("   Added: temp, result");
        System.out.println("   Current scope level: " + symbolTable.getCurrentScopeLevel());
        System.out.println();

        // إدخال scope آخر (nested)
        System.out.println("3. Entering nested scope:");
        symbolTable.enterScope();
        symbolTable.addSymbol("local", SymbolType.VARIABLE, "String", 7, "local value");
        System.out.println("   Added: local");
        System.out.println("   Current scope level: " + symbolTable.getCurrentScopeLevel());
        System.out.println();

        // البحث عن رموز
        System.out.println("4. Looking up symbols:");
        Symbol x = symbolTable.getSymbol("x");
        Symbol temp = symbolTable.getSymbol("temp");
        Symbol local = symbolTable.getSymbol("local");
        System.out.println("   x (global): " + (x != null ? x.toString() : "not found"));
        System.out.println("   temp (scope 2): " + (temp != null ? temp.toString() : "not found"));
        System.out.println("   local (scope 3): " + (local != null ? local.toString() : "not found"));
        System.out.println();

        // الخروج من scope
        System.out.println("5. Exiting nested scope:");
        symbolTable.exitScope();
        System.out.println("   Current scope level: " + symbolTable.getCurrentScopeLevel());
        System.out.println("   local still exists? " + symbolTable.contains("local"));
        System.out.println();

        // محاولة إضافة رمز موجود في نفس الـ scope
        System.out.println("6. Trying to add duplicate symbol in same scope:");
        boolean added = symbolTable.addSymbol("temp", SymbolType.VARIABLE, "int", 8);
        System.out.println("   Result: " + (added ? "Added" : "Failed (already exists)"));
        System.out.println();

        // طباعة جدول الرموز
        System.out.println("7. Symbol Table Contents:");
        symbolTable.printFormatted();
        System.out.println();

        // الخروج من scope الثاني
        System.out.println("8. Exiting second scope:");
        symbolTable.exitScope();
        System.out.println("   Current scope level: " + symbolTable.getCurrentScopeLevel());
        System.out.println("   temp still exists? " + symbolTable.contains("temp"));
        System.out.println();

        // طباعة نهائية
        System.out.println("9. Final Symbol Table:");
        symbolTable.printFormatted();
        System.out.println();

        // اختبار التوابع المساعدة الإضافية
        System.out.println("10. Testing Additional Helper Methods:");
        System.out.println("   - Getting all VARIABLE symbols: " +
                symbolTable.getSymbolsByType(SymbolType.VARIABLE).size());
        System.out.println("   - Getting all FUNCTION symbols: " +
                symbolTable.getSymbolsByType(SymbolType.FUNCTION).size());
        System.out.println("   - Getting symbols with 'int' data type: " +
                symbolTable.getSymbolsByDataType("int").size());
        System.out.println("   - Has shadowing for 'x': " + symbolTable.hasShadowing("x"));
        System.out.println("   - Shadowed symbols: " + symbolTable.getShadowedSymbols());
        System.out.println();

        // اختبار تحديث قيمة
        System.out.println("11. Updating symbol value:");
        boolean updated = symbolTable.updateSymbolValue("x", 50);
        System.out.println("   Updated 'x' value: " + updated);
        Symbol xUpdated = symbolTable.getSymbol("x");
        System.out.println("   New value of 'x': " + xUpdated.getValue());
        System.out.println();

        // طباعة الإحصائيات
        System.out.println("12. Symbol Table Statistics:");
        symbolTable.printStatistics();
        System.out.println();

        // التحقق من صحة الجدول
        System.out.println("13. Validating Symbol Table:");
        List<String> validationErrors = symbolTable.validate();
        if (validationErrors.isEmpty()) {
            System.out.println("   ✓ Symbol table is valid!");
        } else {
            System.out.println("   ✗ Validation errors found:");
            for (String error : validationErrors) {
                System.out.println("     - " + error);
            }
        }
        System.out.println();

        // اختبار البحث
        System.out.println("14. Searching symbols by name pattern:");
        List<Symbol> searchResults = symbolTable.searchSymbolsByName("temp");
        System.out.println("   Symbols containing 'temp': " + searchResults.size());
        for (Symbol symbol : searchResults) {
            System.out.println("     - " + symbol.getName() + " (scope: " +
                    symbol.getScopeLevel() + ")");
        }
        System.out.println();

        // اختبار الحصول على الرموز حسب الـ scope
        System.out.println("15. Getting symbols by scope map:");
        Map<Integer, List<Symbol>> symbolsByScope = symbolTable.getSymbolsByScopeMap();
        for (Map.Entry<Integer, List<Symbol>> entry : symbolsByScope.entrySet()) {
            System.out.println("   Scope " + entry.getKey() + ": " +
                    entry.getValue().size() + " symbols");
        }
        System.out.println();

        System.out.println("=== Symbol Table Testing Complete ===");
    }
}