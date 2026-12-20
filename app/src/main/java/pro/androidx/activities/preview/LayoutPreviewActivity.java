package pro.androidx.activities.preview;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.NonNull;

import com.besome.sketch.lib.base.BaseAppCompatActivity;

import java.io.File;
import java.util.Map;

import pro.androidx.core.wq;
import pro.androidx.util.Helper;
import pro.androidx.R;
import pro.androidx.databinding.ActivityLayoutPreviewBinding;
import pro.androidx.utility.AndroidXUtil;
import pro.androidx.utility.UI;

/**
 * Renders an arbitrary Android layout XML file without inflating project resources.
 *
 * <p>Broken XML is repaired on the fly with {@link AiXmlFixer} and rendered by
 * {@link UniversalXmlPreviewLoader}. The toolbar also exposes an explicit "Fix XML" action
 * whose repaired XML is returned to the caller through {@link #EXTRA_FIXED_XML}.</p>
 */
public class LayoutPreviewActivity extends BaseAppCompatActivity {

    public static final String EXTRA_XML = "xml";
    public static final String EXTRA_FIXED_XML = "fixed_xml";

    private ActivityLayoutPreviewBinding binding;
    private UniversalXmlPreviewLoader previewLoader;
    private String originalXml = "";
    private String currentXml = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);

        binding = ActivityLayoutPreviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.common_word_layout_preview);
            getSupportActionBar().setSubtitle(getIntent().getStringExtra("title"));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));

        UI.addSystemWindowInsetToPadding(binding.appBarLayout, true, true, true, false);
        UI.addSystemWindowInsetToPadding(binding.bottomPanel, false, false, false, true);

        String scId = getIntent().getStringExtra("sc_id");
        ProjectResourceResolver resolver = new ProjectResourceResolver() {
        };
        if (scId != null && !scId.isEmpty()) {
            File resourceDir = new File(wq.b(scId), "files/resource");
            resolver = new FileProjectResourceResolver(this, resourceDir);
        }

        AiPreviewAssistant assistant = new AiPreviewAssistant() {
            @Override
            public String describeFallbackView(String tagName, Map<String, String> attrs) {
                String shortName = tagName.contains(".")
                        ? tagName.substring(tagName.lastIndexOf('.') + 1)
                        : tagName;
                return "[Custom View] " + shortName;
            }
        };

        previewLoader = new UniversalXmlPreviewLoader(
                this,
                resolver,
                assistant,
                true,
                true,
                6
        );

        originalXml = getIntent().getStringExtra(EXTRA_XML);
        if (originalXml == null) {
            originalXml = "";
            AndroidXUtil.toastError(Helper.getResString(R.string.layout_preview_content_is_null));
        }
        currentXml = originalXml;
        render(currentXml, null);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_layout_preview, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_preview_fix_xml) {
            fixXmlAndReturn();
            return true;
        } else if (itemId == R.id.action_preview_copy_xml) {
            copyCurrentXml();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void render(String xml, AiXmlFixer.FixReport report) {
        PreviewResult result = previewLoader.load(xml);

        String usedXml = result.getUsedXml();
        if (usedXml != null && !usedXml.isEmpty()) {
            currentXml = usedXml;
        }

        binding.previewContainer.removeAllViews();
        View rootView = result.getRootView();
        if (rootView != null) {
            ViewParent parent = rootView.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(rootView);
            }
            binding.previewContainer.addView(rootView);
        }

        int errors = 0;
        int warnings = 0;
        StringBuilder issueLog = new StringBuilder();
        if (report != null) {
            for (String fix : report.getFixesApplied()) {
                issueLog.append("• ").append(fix).append('\n');
            }
        }
        for (PreviewIssue issue : result.getIssues()) {
            if (issue.getSeverity() == PreviewIssue.Severity.ERROR) errors++;
            else if (issue.getSeverity() == PreviewIssue.Severity.WARNING) warnings++;
            issueLog.append("• ").append(issue).append('\n');
        }

        String status;
        if (report != null) {
            if (report.isValid()) {
                status = getString(R.string.layout_preview_fix_applied, report.getFixesApplied().size());
            } else {
                String error = report.getRemainingError() != null
                        ? report.getRemainingError()
                        : getString(R.string.layout_preview_unknown_error);
                status = getString(R.string.layout_preview_fix_incomplete, error);
            }
        } else if (result.isAutoFixed()) {
            status = getString(R.string.layout_preview_auto_fixed);
        } else if (errors > 0) {
            status = getString(R.string.layout_preview_error_count, errors);
        } else if (warnings > 0) {
            status = getString(R.string.layout_preview_warning_count, warnings);
        } else {
            status = getString(R.string.layout_preview_no_issues);
        }

        binding.tvPreviewStatus.setText(status);
        if (issueLog.length() == 0) {
            binding.tvPreviewIssues.setText(R.string.layout_preview_no_issues);
            binding.tvPreviewIssues.setVisibility(View.GONE);
        } else {
            binding.tvPreviewIssues.setText(issueLog.toString().trim());
            binding.tvPreviewIssues.setVisibility(View.VISIBLE);
        }
    }

    private void fixXmlAndReturn() {
        AiXmlFixer.FixReport report = previewLoader.getXmlFixer().fix(originalXml);
        currentXml = report.getFixedXml();
        if (report.isValid()) {
            // Treat the fixed XML as the new baseline so pressing Fix again only reports
            // further changes instead of repeating the fixes already shown.
            originalXml = currentXml;
        }

        setResult(RESULT_OK, new Intent().putExtra(EXTRA_FIXED_XML, currentXml));
        render(currentXml, report);
        AndroidXUtil.toast(getString(R.string.layout_preview_fix_ready));
    }

    private void copyCurrentXml() {
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("AndroidX layout XML", currentXml));
            AndroidXUtil.toast(getString(R.string.layout_preview_xml_copied));
        }
    }
}
