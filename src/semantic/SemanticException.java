package semantic;

import semantic.SemanticError.ErrorType;
import semantic.SemanticError.Severity;

/**
 * Unchecked exception thrown when semantic analysis hits a fatal condition and
 * cannot meaningfully continue (for example a malformed AST, or a critical
 * error raised while the analyzer is running in fail-fast mode).
 *
 * <p>Ordinary, recoverable findings must NOT be thrown — they are collected as
 * {@link SemanticError} objects via {@link SemanticErrorHandler} so that a single
 * analysis run can report every problem at once. Reserve this exception for cases
 * where continuing would produce nonsense output.</p>
 *
 * <p>Because it extends {@link RuntimeException}, existing signatures such as
 * {@code SemanticAnalyzer.analyze(ASTNode)} do not need a {@code throws} clause.</p>
 */
public class SemanticException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Sentinel used when an exception carries no meaningful source line. */
    public static final int UNKNOWN_LINE = -1;

    private final ErrorType errorType;
    private final int       lineNumber;

    /** Message only; no category or line information. */
    public SemanticException(String message) {
        this(message, null, UNKNOWN_LINE, null);
    }

    /** Message plus the source line where the failure occurred. */
    public SemanticException(String message, int lineNumber) {
        this(message, null, lineNumber, null);
    }

    /** Message plus the error category. */
    public SemanticException(String message, ErrorType errorType) {
        this(message, errorType, UNKNOWN_LINE, null);
    }

    /** Message, error category and source line. */
    public SemanticException(String message, ErrorType errorType, int lineNumber) {
        this(message, errorType, lineNumber, null);
    }

    /** Full form: message, category, line and an underlying cause. */
    public SemanticException(String message, ErrorType errorType, int lineNumber, Throwable cause) {
        super(message, cause);
        this.errorType  = errorType;
        this.lineNumber = lineNumber;
    }

    /** Wraps an already-built {@link SemanticError} so no information is lost. */
    public SemanticException(SemanticError error) {
        this(error != null ? error.getMessage()    : "Unknown semantic error",
             error != null ? error.getErrorType()  : null,
             error != null ? error.getLineNumber() : UNKNOWN_LINE,
             null);
    }

    /** The error category, or {@code null} if none was supplied. */
    public ErrorType getErrorType() {
        return errorType;
    }

    /** The source line, or {@link #UNKNOWN_LINE} if none was supplied. */
    public int getLineNumber() {
        return lineNumber;
    }

    public boolean hasErrorType() {
        return errorType != null;
    }

    public boolean hasLineNumber() {
        return lineNumber != UNKNOWN_LINE;
    }

    /**
     * Converts this exception into a {@link SemanticError} so a fatal failure can
     * still be shown inside the normal analysis report.
     */
    public SemanticError toSemanticError() {
        ErrorType type = (errorType != null) ? errorType : ErrorType.SCOPE_ERROR;
        return new SemanticError(type, getMessage(), lineNumber, Severity.CRITICAL);
    }

    @Override
    public String getMessage() {
        String base = super.getMessage();
        if (base == null) base = "Semantic analysis failed";
        StringBuilder sb = new StringBuilder();
        if (errorType != null) sb.append('[').append(errorType).append("] ");
        if (lineNumber != UNKNOWN_LINE) sb.append("Line ").append(lineNumber).append(": ");
        return sb.append(base).toString();
    }
}
