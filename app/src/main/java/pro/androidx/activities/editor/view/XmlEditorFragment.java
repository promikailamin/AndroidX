package pro.androidx.activities.editor.view;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.besome.sketch.beans.HistoryViewBean;
import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.beans.ViewBean;

import java.io.IOException;
import java.util.ArrayList;

import pro.androidx.core.Jx;
import pro.androidx.core.Ox;
import pro.androidx.core.cC;
import pro.androidx.core.eC;
import pro.androidx.core.jC;
import pro.androidx.core.jq;
import pro.androidx.core.qA;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.widget.CodeEditor;
import pro.androidx.util.Helper;
import pro.androidx.R;
import pro.androidx.activities.preview.AiXmlFixer;
import pro.androidx.activities.preview.LayoutPreviewActivity;
import pro.androidx.managers.inject.InjectRootLayoutManager;
import pro.androidx.tools.ViewBeanParser;
import pro.androidx.utility.AndroidXUtil;
import pro.androidx.utility.EditorUtils;
import pro.androidx.utility.ProjectLayoutSync;
import pro.androidx.utility.relativelayout.CircularDependencyDetector;

/**
 * Direct XML editor used as the first tab of {@code DesignActivity}.
 *
 * <p>The editor works on the generated layout XML for the currently selected project file and
 * writes valid changes back to the project's {@link ViewBean} data, so the usual build pipeline
 * and the event/component tabs keep working without the visual layout editor.</p>
 */
public class XmlEditorFragment extends qA {

    private static final long APPLY_DELAY_MS = 450L;

    private CodeEditor editor;
    private ProjectFileBean projectFile;
    private String scId;
    private String activeXmlName;
    private String appliedContent = "";

    private boolean isSettingText;
    private InjectRootLayoutManager rootLayoutManager;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable applyRunnable = () -> applyContent(false);
    private final ActivityResultLauncher<Intent> layoutPreviewLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && editor != null) {
                    String fixedXml = result.getData().getStringExtra(LayoutPreviewActivity.EXTRA_FIXED_XML);
                    if (fixedXml != null && !fixedXml.equals(editor.getText().toString())) {
                        editor.setText(fixedXml);
                        AndroidXUtil.toast(Helper.getResString(R.string.xml_fixer_applied_from_preview));
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fr_xml_editor, container, false);
        editor = root.findViewById(R.id.xml_editor);

        if (scId == null) {
            scId = savedInstanceState != null
                    ? savedInstanceState.getString("sc_id")
                    : requireActivity().getIntent().getStringExtra("sc_id");
        }
        if (rootLayoutManager == null) {
            rootLayoutManager = new InjectRootLayoutManager(scId);
        }

        editor.setTypefaceText(EditorUtils.getTypeface(requireContext()));
        editor.setTextSize(14);
        EditorUtils.loadXmlConfig(editor);
        editor.subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {
            if (!isSettingText) {
                handler.removeCallbacks(applyRunnable);
                handler.postDelayed(applyRunnable, APPLY_DELAY_MS);
            }
        });

        if (projectFile != null) {
            loadContent(generateXml(projectFile));
        }
        return root;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        if (savedInstanceState != null) {
            scId = savedInstanceState.getString("sc_id");
        }
        if (scId == null) {
            scId = requireActivity().getIntent().getStringExtra("sc_id");
        }
        if (rootLayoutManager == null) {
            rootLayoutManager = new InjectRootLayoutManager(scId);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString("sc_id", scId);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.design_view_menu, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_view_undo) {
            if (editor != null) editor.undo();
            return true;
        } else if (itemId == R.id.menu_view_redo) {
            if (editor != null) editor.redo();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void showLayoutPreview() {
        if (editor == null) return;
        Intent intent = new Intent(requireContext(), LayoutPreviewActivity.class);
        intent.putExtra("sc_id", scId);
        if (projectFile != null) {
            intent.putExtra("title", Jx.getEffectiveXmlName(scId, projectFile));
        }
        intent.putExtra(LayoutPreviewActivity.EXTRA_XML, editor.getText().toString());
        layoutPreviewLauncher.launch(intent);
    }

    public void fixXml() {
        if (editor == null) return;
        String source = editor.getText().toString();
        AiXmlFixer.FixReport report = new AiXmlFixer().fix(source);
        if (report.isWasModified()) {
            editor.setText(report.getFixedXml());
        }
        if (!report.isValid()) {
            String error = report.getRemainingError() != null
                    ? report.getRemainingError()
                    : Helper.getResString(R.string.layout_preview_unknown_error);
            AndroidXUtil.toastError(Helper.getResString(R.string.xml_fixer_incomplete, error));
        } else if (!report.getFixesApplied().isEmpty()) {
            AndroidXUtil.toast(Helper.getResString(
                    R.string.xml_fixer_applied, report.getFixesApplied().size()));
        } else if (report.isWasModified()) {
            AndroidXUtil.toast(Helper.getResString(R.string.xml_fixer_formatted));
        } else {
            AndroidXUtil.toast(Helper.getResString(R.string.xml_fixer_no_changes));
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        saveNow(false);
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacks(applyRunnable);
        editor = null;
        super.onDestroyView();
    }

    /**
     * Loads the given project file into the editor. Called by {@code DesignActivity} whenever the
     * selected XML file changes or the project data is refreshed.
     */
    public void initialize(ProjectFileBean projectFile) {
        if (projectFile == null) return;

        String targetXmlName = Jx.getEffectiveXmlName(scId, projectFile);
        boolean fileChanged = this.projectFile == null
                || activeXmlName == null
                || !activeXmlName.equals(targetXmlName);
        if (!fileChanged) {
            this.projectFile = projectFile;
            if (editor != null) {
                if (appliedContent.isEmpty()) {
                    loadContent(generateXml(projectFile));
                } else if (!hasPendingChanges()) {
                    String freshContent = generateXml(projectFile);
                    if (!freshContent.equals(appliedContent)) {
                        loadContent(freshContent);
                    }
                }
            }
            return;
        }

        if (editor != null && this.projectFile != null) {
            // Commit any valid edits for the file we are leaving.
            applyContent(false);
        }
        this.projectFile = projectFile;
        activeXmlName = targetXmlName;
        if (editor != null) {
            loadContent(generateXml(projectFile));
        }
    }

    /**
     * Discards the editor's current buffer and regenerates the XML from the project data.
     * Used after an external manager changed data that the layout XML depends on.
     */
    public void reload() {
        if (editor == null || projectFile == null) return;
        handler.removeCallbacks(applyRunnable);
        if (hasPendingChanges() && !applyContent(false)) {
            return;
        }
        loadContent(generateXml(projectFile));
    }

    /**
     * Applies the current editor content to project data if it is valid.
     *
     * @return {@code true} when the current content is valid and has been applied (or when there
     * is nothing to apply), {@code false} when the XML could not be parsed or validated.
     */
    public boolean saveNow(boolean notifyUser) {
        handler.removeCallbacks(applyRunnable);
        return applyContent(notifyUser);
    }

    public boolean hasPendingChanges() {
        return editor != null && !editor.getText().toString().equals(appliedContent);
    }

    private void loadContent(String content) {
        if (editor == null) return;
        handler.removeCallbacks(applyRunnable);
        isSettingText = true;
        try {
            editor.setText(content);
        } finally {
            isSettingText = false;
        }
        appliedContent = content;
    }

    private String generateXml(ProjectFileBean projectFile) {
        String xmlName = Jx.getEffectiveXmlName(scId, projectFile);
        if (xmlName == null || xmlName.isEmpty()) {
            xmlName = projectFile.getXmlName();
        }
        String existing = ProjectLayoutSync.readLayoutIfExists(scId, xmlName);
        if (existing != null) {
            ProjectLayoutSync.syncModelFromLayout(scId, xmlName, existing);
            return existing;
        }

        jq buildConfig = new jq();
        buildConfig.sc_id = scId;

        eC projectDataManager = jC.a(scId);

        Ox generator = new Ox(buildConfig, projectFile);
        generator.setExcludeAppCompat(true);
        generator.a(eC.a(projectDataManager.d(xmlName)), projectDataManager.h(xmlName));
        String xml = generator.b();
        return xml != null ? xml : "";
    }

    private boolean applyContent(boolean notifyUser) {
        if (editor == null || projectFile == null) return true;

        String content = editor.getText().toString();
        if (content.equals(appliedContent)) {
            return true;
        }

        String filename = Jx.getEffectiveXmlName(scId, projectFile);
        if (filename == null || filename.isEmpty()) {
            filename = projectFile.getXmlName();
        }
        try {
            ViewBeanParser parser = new ViewBeanParser(content);
            parser.setSkipRoot(true);
            ArrayList<ViewBean> parsedLayout = parser.parse();

            for (ViewBean viewBean : parsedLayout) {
                CircularDependencyDetector detector = new CircularDependencyDetector(parsedLayout, viewBean);
                for (String attr : viewBean.parentAttributes.keySet()) {
                    String targetId = viewBean.parentAttributes.get(attr);
                    if (!detector.isLegalAttribute(targetId, attr)) {
                        if (notifyUser) {
                            AndroidXUtil.toastError(Helper.getResString(
                                    R.string.view_code_editor_circular_dependency_found, viewBean.name));
                        }
                        return false;
                    }
                }
            }

            var root = parser.getRootAttributes();
            if (root == null) {
                throw new IOException("Layout XML must have a root element");
            }
            rootLayoutManager.set(filename, InjectRootLayoutManager.toRoot(root));

            HistoryViewBean historyBean = new HistoryViewBean();
            historyBean.actionOverride(parsedLayout, jC.a(scId).d(filename));
            var historyManager = cC.c(scId);
            if (!historyManager.c.containsKey(filename)) {
                historyManager.e(filename);
            }
            historyManager.a(filename);
            historyManager.a(filename, historyBean);

            jC.a(scId).c.put(filename, parsedLayout);
            if (ProjectLayoutSync.layoutExists(scId, filename)) {
                ProjectLayoutSync.writeLayout(scId, filename, content);
            }
            activeXmlName = filename;
            appliedContent = content;
            if (notifyUser) {
                AndroidXUtil.toast(Helper.getResString(R.string.common_word_saved));
            }
            return true;
        } catch (Exception e) {
            if (notifyUser) {
                String message = e.getMessage();
                AndroidXUtil.toastError(message == null || message.isEmpty() ? e.toString() : message);
            }
            return false;
        }
    }
}
