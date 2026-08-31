package semantic;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Collects lexer/parser syntax errors instead of silently ignoring them.
 */
public class SyntaxErrorCollector extends BaseErrorListener {

    private final List<SyntaxError> errors = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg,
                            RecognitionException e) {
        errors.add(new SyntaxError(line, charPositionInLine, msg));
    }

    public void clear() {
        errors.clear();
    }

    public List<SyntaxError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public void printReport() {
        String eq  = repeat("=", 80);
        String dsh = repeat("-", 80);
        System.out.println();
        System.out.println(eq);
        System.out.println("                      SYNTAX ANALYSIS REPORT");
        System.out.println(eq);
        System.out.println();
        if (errors.isEmpty()) {
            System.out.println("  Status : PASSED — No syntax errors detected.");
        } else {
            System.out.println("  Status : FAILED — " + errors.size() + " syntax error(s) found.");
            System.out.println();
            System.out.println(dsh);
            int i = 1;
            for (SyntaxError e : errors) {
                System.out.printf("  %2d.  Line %-4d, col %-3d | %s%n",
                        i++, e.getLineNumber(), e.getColumn(), e.getMessage());
            }
            System.out.println();
            System.out.println(dsh);
            System.out.println("  Total errors: " + errors.size());
        }
        System.out.println();
        System.out.println(eq);
    }

    private static String repeat(String ch, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }
}
