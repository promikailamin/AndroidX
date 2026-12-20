package pro.androidx.activities.preview;

/**
 * Structured warning or error produced while parsing, fixing, or inflating an XML layout.
 */
public class PreviewIssue {

    public enum Severity {
        INFO,
        WARNING,
        ERROR
    }

    private final Severity severity;
    private final String tag;
    private final String attribute;
    private final String message;

    public PreviewIssue(Severity severity, String tag, String attribute, String message) {
        this.severity = severity;
        this.tag = tag;
        this.attribute = attribute;
        this.message = message;
    }

    public PreviewIssue(Severity severity, String tag, String message) {
        this(severity, tag, null, message);
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getTag() {
        return tag;
    }

    public String getAttribute() {
        return attribute;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        if (attribute != null && !attribute.isEmpty()) {
            return severity + ": [" + tag + " @" + attribute + "] " + message;
        }
        return severity + ": [" + tag + "] " + message;
    }
}
