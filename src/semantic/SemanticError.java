package semantic;

/**
 * Represents a single semantic error found during semantic analysis.
 * Each error has a category, a human-readable message, and the line number.
 */
public class SemanticError {

    /** The five supported error categories. */
    public enum ErrorType {
        UNDEFINED_VARIABLE,
        TYPE_ERROR,
        SCOPE_ERROR,
        TYPE_MISMATCH,
        MISSING_FLASK_VARIABLE
    }

    private final ErrorType errorType;
    private final String message;
    private final int lineNumber;

    public SemanticError(ErrorType errorType, String message, int lineNumber) {
        this.errorType  = errorType;
        this.message    = message;
        this.lineNumber = lineNumber;
    }

    public ErrorType getErrorType()  { return errorType;  }
    public String    getMessage()    { return message;    }
    public int       getLineNumber() { return lineNumber; }

    /** Human-readable label shown in the report. */
    public String getErrorTypeLabel() {
        switch (errorType) {
            case UNDEFINED_VARIABLE:      return "Undefined Variable";
            case TYPE_ERROR:              return "Type Error";
            case SCOPE_ERROR:             return "Scope Error";
            case TYPE_MISMATCH:           return "Type Mismatch";
            case MISSING_FLASK_VARIABLE:  return "Missing Flask Variable";
            default:                      return "Unknown Error";
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] Line %d: %s", getErrorTypeLabel(), lineNumber, message);
    }
}