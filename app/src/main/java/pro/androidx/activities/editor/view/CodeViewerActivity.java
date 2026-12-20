package pro.androidx.activities.editor.view;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.besome.sketch.lib.base.BaseAppCompatActivity;

import codeformatter.CodeFormatter;

import mod.hey.studios.util.Helper;
import pro.androidx.databinding.ActivityCodeViewerBinding;
import pro.androidx.utility.EditorUtils;
import pro.androidx.utility.UI;

public class CodeViewerActivity extends BaseAppCompatActivity {

    public static final String SCHEME_XML = "xml";
    public static final String SCHEME_JAVA = "java";
    public static final String SCHEME_KOTLIN = "kotlin";

    private ActivityCodeViewerBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);

        binding = ActivityCodeViewerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        var code = getIntent().getStringExtra("code");
        var scheme = getIntent().getStringExtra("scheme");
        var scId = getIntent().getStringExtra("sc_id");

        binding.toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
        binding.toolbar.setSubtitle(scId);

        binding.editor.setTypefaceText(EditorUtils.getTypeface(this));
        binding.editor.setTextSize(14);
        CodeFormatter.Language language = CodeFormatter.Language.AUTO;
        if (SCHEME_JAVA.equals(scheme)) {
            language = CodeFormatter.Language.JAVA;
        } else if (SCHEME_KOTLIN.equals(scheme)) {
            language = CodeFormatter.Language.KOTLIN;
        } else if (SCHEME_XML.equals(scheme)) {
            language = CodeFormatter.Language.XML;
        }
        binding.editor.setText(CodeFormatter.format(code, language));
        binding.editor.setEditable(false);
        binding.editor.setWordwrap(false);
        loadColorScheme(scheme);

        UI.addSystemWindowInsetToPadding(binding.appBarLayout, true, true, true, false);
        UI.addSystemWindowInsetToMargin(binding.editor, true, false, true, true);
    }

    private void loadColorScheme(String scheme) {
        if (SCHEME_XML.equals(scheme)) {
            EditorUtils.loadXmlConfig(binding.editor);
        } else if (SCHEME_KOTLIN.equals(scheme)) {
            EditorUtils.loadKotlinConfig(binding.editor);
        } else {
            EditorUtils.loadJavaConfig(binding.editor);
        }
    }
}