package codeformatter;

/**
 * Single entry point for the formatter. Pure Java, no dependencies, safe for Android.
 *
 * <pre>
 *   String pretty = CodeFormatter.format(text);                       // auto-detect Java / XML
 *   String java   = CodeFormatter.formatJava(javaText);
 *   String xml    = CodeFormatter.formatXml(xmlText);
 * </pre>
 *
 * All methods are thread-safe and never throw: if something unexpected happens
 * the original text is returned unchanged. Indentation is always 4 spaces.
 * Run it on a background thread for very large files.
 */
public final class CodeFormatter {

    public enum Language { AUTO, JAVA, XML }

    private CodeFormatter() {
    }

    public static String format(String source) {
        return format(source, Language.AUTO);
    }

    public static String format(String source, Language language) {
        if (source == null) {
            return "";
        }
        Language lang = language == null || language == Language.AUTO ? detect(source) : language;
        try {
            return lang == Language.XML ? new XmlFormatter().format(source) : new JavaFormatter().format(source);
        } catch (RuntimeException e) {
            return source;
        } catch (StackOverflowError e) {
            return source;
        }
    }

    public static String formatJava(String source) {
        return format(source, Language.JAVA);
    }

    public static String formatXml(String source) {
        return format(source, Language.XML);
    }

    /** XML if the text starts with a tag, comment or declaration, otherwise Java. */
    public static Language detect(String source) {
        if (source == null) {
            return Language.JAVA;
        }
        int i = 0;
        int n = source.length();
        while (i < n && (Character.isWhitespace(source.charAt(i)) || source.charAt(i) == '\uFEFF')) {
            i++;
        }
        if (i + 1 < n && source.charAt(i) == '<') {
            char c = source.charAt(i + 1);
            if (c == '?' || c == '!' || c == '/' || Character.isLetter(c) || c == '_' || c == ':') {
                return Language.XML;
            }
        }
        return Language.JAVA;
    }
}
