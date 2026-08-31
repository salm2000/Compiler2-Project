package semantic;

import semantic.SemanticError.ErrorType;
import semantic.SemanticError.Severity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central collector, categorizer and formatter for semantic errors.
 *
 * <p>{@link SemanticAnalyzer} delegates all error bookkeeping here instead of
 * managing its own list, which keeps detection logic separate from reporting
 * logic. The handler additionally provides:</p>
 *
 * <ul>
 *   <li>duplicate suppression — the same error on the same line is stored once;</li>
 *   <li>severity classification and a {@link #hasCriticalErrors()} query;</li>
 *   <li>grouping by category and by severity for reports and tests;</li>
 *   <li>an optional fail-fast mode that raises {@link SemanticException} as soon
 *       as a critical error is registered.</li>
 * </ul>
 */
public class SemanticErrorHandler {

    private static final int REPORT_WIDTH = 80;

    private final List<SemanticError> errors = new ArrayList<>();

    /** When true, registering a critical error immediately throws SemanticException. */
    private boolean failFast = false;

    /** Optional cap on stored errors; 0 or less means unlimited. */
    private int maxErrors = 0;

    public SemanticErrorHandler() {
    }

    public SemanticErrorHandler(boolean failFast) {
        this.failFast = failFast;
    }

    // -------------------------------------------------------------------------
    // Registration
    // -------------------------------------------------------------------------

    /** Registers an error using the default severity for its category. */
    public void report(ErrorType type, String message, int lineNumber) {
        report(new SemanticError(type, message, lineNumber));
    }

    /** Registers an error with an explicit severity. */
    public void report(ErrorType type, String message, int lineNumber, Severity severity) {
        report(new SemanticError(type, message, lineNumber, severity));
    }

    /**
     * Registers a pre-built error.
     * Null entries, exact duplicates and anything beyond {@link #getMaxErrors()} are ignored.
     *
     * @throws SemanticException if fail-fast mode is on and the error is critical
     */
    public void report(SemanticError error) {
        if (error == null) return;
        if (errors.contains(error)) return;
        if (maxErrors > 0 && errors.size() >= maxErrors) return;

        errors.add(error);

        if (failFast && error.isCritical()) {
            throw new SemanticException(error);
        }
    }

    /** Convenience wrappers for the five categories. */
    public void reportUndefinedVariable(String message, int line) {
        report(ErrorType.UNDEFINED_VARIABLE, message, line);
    }

    public void reportTypeError(String message, int line) {
        report(ErrorType.TYPE_ERROR, message, line);
    }

    public void reportScopeError(String message, int line) {
        report(ErrorType.SCOPE_ERROR, message, line);
    }

    public void reportTypeMismatch(String message, int line) {
        report(ErrorType.TYPE_MISMATCH, message, line);
    }

    public void reportMissingFlaskVariable(String message, int line) {
        report(ErrorType.MISSING_FLASK_VARIABLE, message, line);
    }

    /** Records a fatal failure and throws it, so the caller cannot silently continue. */
    public void fatal(String message, ErrorType type, int line) {
        SemanticError error = new SemanticError(type, message, line, Severity.CRITICAL);
        if (!errors.contains(error)) {
            errors.add(error);
        }
        throw new SemanticException(message, type, line);
    }

    /** Stores an already-thrown exception as a critical error so it appears in the report. */
    public void absorb(SemanticException exception) {
        if (exception == null) return;
        report(exception.toSemanticError());
    }

    public void clear() {
        errors.clear();
    }

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    /**
     * An unmodifiable snapshot of the errors collected so far.
     * A copy — not a live view — so a later {@link #clear()} cannot empty a list
     * a caller is still holding.
     */
    public List<SemanticError> getErrors() {
        return Collections.unmodifiableList(new ArrayList<>(errors));
    }


    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public int getErrorCount() {
        return errors.size();
    }

    /** True if at least one CRITICAL-severity error was registered. */
    public boolean hasCriticalErrors() {
        for (SemanticError e : errors) {
            if (e.isCritical()) return true;
        }
        return false;
    }

    public boolean hasErrorType(ErrorType type) {
        for (SemanticError e : errors) {
            if (e.getErrorType() == type) return true;
        }
        return false;
    }

    public List<SemanticError> getErrorsByType(ErrorType type) {
        List<SemanticError> result = new ArrayList<>();
        for (SemanticError e : errors) {
            if (e.getErrorType() == type) result.add(e);
        }
        return result;
    }

    public List<SemanticError> getErrorsBySeverity(Severity severity) {
        List<SemanticError> result = new ArrayList<>();
        for (SemanticError e : errors) {
            if (e.getSeverity() == severity) result.add(e);
        }
        return result;
    }

    public List<SemanticError> getCriticalErrors() {
        return getErrorsBySeverity(Severity.CRITICAL);
    }

    /** Errors sorted by line number, preserving insertion order within a line. */
    public List<SemanticError> getErrorsSortedByLine() {
        List<SemanticError> sorted = new ArrayList<>(errors);
        Collections.sort(sorted, new Comparator<SemanticError>() {
            @Override
            public int compare(SemanticError a, SemanticError b) {
                return Integer.compare(a.getLineNumber(), b.getLineNumber());
            }
        });
        return sorted;
    }

    public Map<ErrorType, Integer> countByType() {
        Map<ErrorType, Integer> counts = new EnumMap<>(ErrorType.class);
        for (ErrorType t : ErrorType.values()) counts.put(t, 0);
        for (SemanticError e : errors) {
            counts.put(e.getErrorType(), counts.get(e.getErrorType()) + 1);
        }
        return counts;
    }

    public Map<Severity, Integer> countBySeverity() {
        Map<Severity, Integer> counts = new EnumMap<>(Severity.class);
        for (Severity s : Severity.values()) counts.put(s, 0);
        for (SemanticError e : errors) {
            counts.put(e.getSeverity(), counts.get(e.getSeverity()) + 1);
        }
        return counts;
    }

    /** Errors grouped by category, in declaration order, empty groups omitted. */
    public Map<ErrorType, List<SemanticError>> groupByType() {
        Map<ErrorType, List<SemanticError>> grouped = new LinkedHashMap<>();
        for (ErrorType t : ErrorType.values()) {
            List<SemanticError> group = getErrorsByType(t);
            if (!group.isEmpty()) grouped.put(t, group);
        }
        return grouped;
    }

    // -------------------------------------------------------------------------
    // Configuration
    // -------------------------------------------------------------------------

    public boolean isFailFast() {
        return failFast;
    }

    public void setFailFast(boolean failFast) {
        this.failFast = failFast;
    }

    public int getMaxErrors() {
        return maxErrors;
    }

    /** Caps how many errors are stored; 0 or less means unlimited. */
    public void setMaxErrors(int maxErrors) {
        this.maxErrors = maxErrors;
    }

    /**
     * Throws if any critical error has been collected. Lets a caller run the whole
     * analysis first and only then abort before a later compilation stage.
     */
    public void throwIfCritical() {
        for (SemanticError e : errors) {
            if (e.isCritical()) {
                throw new SemanticException(e);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Formatting
    // -------------------------------------------------------------------------

    /** Builds the full report as a string (same layout the analyzer used to print). */
    public String formatReport() {
        String eq  = repeat("=", REPORT_WIDTH);
        String dsh = repeat("-", REPORT_WIDTH);
        StringBuilder sb = new StringBuilder();

        sb.append(System.lineSeparator());
        sb.append(eq).append(System.lineSeparator());
        sb.append("                    SEMANTIC ANALYSIS REPORT").append(System.lineSeparator());
        sb.append(eq).append(System.lineSeparator());
        sb.append(System.lineSeparator());

        if (errors.isEmpty()) {
            sb.append("  Status : PASSED — No semantic errors detected.").append(System.lineSeparator());
            sb.append(System.lineSeparator());
            sb.append(eq).append(System.lineSeparator());
            return sb.toString();
        }

        sb.append("  Status : FAILED — ").append(errors.size())
          .append(" semantic error(s) found.").append(System.lineSeparator());

        Map<Severity, Integer> sev = countBySeverity();
        sb.append("  Severity : ")
          .append(sev.get(Severity.CRITICAL)).append(" critical, ")
          .append(sev.get(Severity.ERROR)).append(" error, ")
          .append(sev.get(Severity.WARNING)).append(" warning")
          .append(System.lineSeparator());
        sb.append(System.lineSeparator());
        sb.append(dsh).append(System.lineSeparator());

        int idx = 1;
        for (Map.Entry<ErrorType, List<SemanticError>> entry : groupByType().entrySet()) {
            List<SemanticError> group = entry.getValue();
            sb.append("  [ ").append(group.get(0).getErrorTypeLabel())
              .append(" ]   (").append(group.size()).append(" error(s))")
              .append(System.lineSeparator());
            sb.append(dsh).append(System.lineSeparator());
            for (SemanticError e : group) {
                sb.append(String.format("  %2d.  Line %-4d | %-8s | %s",
                        idx++, e.getLineNumber(), e.getSeverityLabel(), e.getMessage()));
                sb.append(System.lineSeparator());
            }
            sb.append(System.lineSeparator());
        }

        sb.append(dsh).append(System.lineSeparator());
        sb.append("  Total errors: ").append(errors.size()).append(System.lineSeparator());
        sb.append(System.lineSeparator());
        sb.append(eq).append(System.lineSeparator());
        return sb.toString();
    }

    /** Compact one-line-per-error listing, ordered by line number. */
    public String formatSummary() {
        if (errors.isEmpty()) return "No semantic errors detected.";
        StringBuilder sb = new StringBuilder();
        for (SemanticError e : getErrorsSortedByLine()) {
            sb.append(e.toString()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    /** Prints {@link #formatReport()} to standard output. */
    public void printReport() {
        System.out.print(formatReport());
    }

    private static String repeat(String ch, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }
}
