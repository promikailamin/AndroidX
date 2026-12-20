package pro.androidx.activities.preview;

import android.view.View;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Result returned by UniversalXmlPreviewLoader.load(...).
 */
public class PreviewResult {

    private final View rootView;
    private final Map<String, Integer> idMap;
    private final List<PreviewIssue> issues;
    private final String usedXml;
    private final boolean autoFixed;

    public PreviewResult(
            View rootView,
            Map<String, Integer> idMap,
            List<PreviewIssue> issues,
            String usedXml,
            boolean autoFixed
    ) {
        this.rootView = rootView;
        this.idMap = Collections.unmodifiableMap(idMap);
        this.issues = Collections.unmodifiableList(issues);
        this.usedXml = usedXml;
        this.autoFixed = autoFixed;
    }

    public View getRootView() {
        return rootView;
    }

    public Map<String, Integer> getIdMap() {
        return idMap;
    }

    public List<PreviewIssue> getIssues() {
        return issues;
    }

    public String getUsedXml() {
        return usedXml;
    }

    public boolean isAutoFixed() {
        return autoFixed;
    }
}
