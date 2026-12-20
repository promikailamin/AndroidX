package pro.androidx.activities.preview;

import java.util.Map;

/**
 * Optional hook for integrating a live AI/LLM backend (e.g., Gemini API) on top
 * of the built-in deterministic AiXmlFixer engine.
 */
public interface AiPreviewAssistant {

    /**
     * Called only if local multi-pass AiXmlFixer still cannot produce valid XML.
     * Return corrected XML or null to keep the local result.
     */
    default String repairBrokenXml(String rawXml, String errorMessage) {
        return null;
    }

    /**
     * Called when a custom or third-party View class cannot be instantiated.
     * Return a human-readable placeholder label or null to use the class name.
     */
    default String describeFallbackView(String tagName, Map<String, String> attrs) {
        return null;
    }
}
