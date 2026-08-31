package semantic;

/**
 * Represents a single semantic error found during semantic analysis.
 * Each error has a category, a severity, a human-readable message, and the line number.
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

    /**
     * How severe an error is.
     * <ul>
     *   <li>{@code WARNING}  — suspicious but the program may still run.</li>
     *   <li>{@code ERROR}    — a genuine defect that should be fixed.</li>
     *   <li>{@code CRITICAL} — the program cannot run correctly; blocks later stages.</li>
     * </ul>
     */
    public enum Severity {
        WARNING,
        ERROR,
        CRITICAL
    }

    private final ErrorType errorType;
    private final Severity  severity;
    private final String    message;
    private final int       lineNumber;

    /**
     * Creates an error using the default severity for the given category.
     * Kept for backward compatibility with existing call sites.
     */
    public SemanticError(ErrorType errorType, String message, int lineNumber) {
        this(errorType, message, lineNumber, defaultSeverityFor(errorType));
    }

    /** Creates an error with an explicit severity. */
    public SemanticError(ErrorType errorType, String message, int lineNumber, Severity severity) {
        this.errorType  = errorType;
        this.message    = message;
        this.lineNumber = lineNumber;
        this.severity   = (severity != null) ? severity : defaultSeverityFor(errorType);
    }

    public ErrorType getErrorType()  { return errorType;  }
    public Severity  getSeverity()   { return severity;   }
    public String    getMessage()    { return message;    }
    public int       getLineNumber() { return lineNumber; }

    /** True when this error prevents the program from running correctly. */
    public boolean isCritical() {
        return severity == Severity.CRITICAL;
    }

    /**
     * Default severity per category:
     * undefined names and scope violations are fatal at runtime, so they are CRITICAL;
     * operator misuse is an ERROR; a re-assigned inferred type is only a WARNING.
     */
    public static Severity defaultSeverityFor(ErrorType type) {
        if (type == null) return Severity.ERROR;
        switch (type) {
            case UNDEFINED_VARIABLE:     return Severity.CRITICAL;
            case SCOPE_ERROR:            return Severity.CRITICAL;
            case MISSING_FLASK_VARIABLE: return Severity.CRITICAL;
            case TYPE_ERROR:             return Severity.ERROR;
            case TYPE_MISMATCH:          return Severity.WARNING;
            default:                     return Severity.ERROR;
        }
    }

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

    /** Human-readable severity label shown in the report. */
    public String getSeverityLabel() {
        switch (severity) {
            case WARNING:  return "WARNING";
            case CRITICAL: return "CRITICAL";
            case ERROR:
            default:       return "ERROR";
        }
    }

    /** Used by {@link SemanticErrorHandler} to suppress exact duplicates. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SemanticError)) return false;
        SemanticError other = (SemanticError) o;
        return lineNumber == other.lineNumber
                && errorType == other.errorType
                && (message == null ? other.message == null : message.equals(other.message));
    }

    @Override
    public int hashCode() {
        int result = (errorType != null) ? errorType.hashCode() : 0;
        result = 31 * result + lineNumber;
        result = 31 * result + ((message != null) ? message.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return String.format("[%s] Line %d: %s", getErrorTypeLabel(), lineNumber, message);
    }
}
