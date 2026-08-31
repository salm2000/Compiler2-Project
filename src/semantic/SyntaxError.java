package semantic;

/**
 * A lexical or syntactic error detected while parsing Python source.
 */
public class SyntaxError {

    private final int lineNumber;
    private final int column;
    private final String message;

    public SyntaxError(int lineNumber, int column, String message) {
        this.lineNumber = lineNumber;
        this.column    = column;
        this.message   = message;
    }

    public int getLineNumber() { return lineNumber; }
    public int getColumn()     { return column;     }
    public String getMessage() { return message;    }

    @Override
    public String toString() {
        return String.format("Line %d, column %d: %s", lineNumber, column, message);
    }
}
