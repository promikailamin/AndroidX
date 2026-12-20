package pro.androidx.activities.preview;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Space;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.ToggleButton;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Universal zero-exception Android XML Layout Preview Loader written in pure Java.
 * Automatically integrates AiXmlFixer so broken, malformed, typoed, or pasted XML
 * is repaired on the fly and rendered smoothly without exceptions.
 */
public class UniversalXmlPreviewLoader {

    private static final Pattern DIMEN_PATTERN =
            Pattern.compile("^(-?\\d+(?:\\.\\d+)?)\\s*(dp|dip|sp|px|pt|in|mm)?$");

    private static final Map<String, String> WIDGET_CLASS_MAP = new HashMap<>();

    static {
        WIDGET_CLASS_MAP.put("View", "android.view.View");
        WIDGET_CLASS_MAP.put("Space", "android.widget.Space");
        WIDGET_CLASS_MAP.put("TextView", "android.widget.TextView");
        WIDGET_CLASS_MAP.put("EditText", "android.widget.EditText");
        WIDGET_CLASS_MAP.put("Button", "android.widget.Button");
        WIDGET_CLASS_MAP.put("ImageButton", "android.widget.ImageButton");
        WIDGET_CLASS_MAP.put("ImageView", "android.widget.ImageView");
        WIDGET_CLASS_MAP.put("CheckBox", "android.widget.CheckBox");
        WIDGET_CLASS_MAP.put("RadioButton", "android.widget.RadioButton");
        WIDGET_CLASS_MAP.put("RadioGroup", "android.widget.RadioGroup");
        WIDGET_CLASS_MAP.put("Switch", "android.widget.Switch");
        WIDGET_CLASS_MAP.put("ToggleButton", "android.widget.ToggleButton");
        WIDGET_CLASS_MAP.put("ProgressBar", "android.widget.ProgressBar");
        WIDGET_CLASS_MAP.put("SeekBar", "android.widget.SeekBar");
        WIDGET_CLASS_MAP.put("RatingBar", "android.widget.RatingBar");
        WIDGET_CLASS_MAP.put("Spinner", "android.widget.Spinner");
        WIDGET_CLASS_MAP.put("ListView", "android.widget.ListView");
        WIDGET_CLASS_MAP.put("GridView", "android.widget.GridView");
        WIDGET_CLASS_MAP.put("WebView", "android.webkit.WebView");
        WIDGET_CLASS_MAP.put("SurfaceView", "android.view.SurfaceView");
        WIDGET_CLASS_MAP.put("TextureView", "android.view.TextureView");
        WIDGET_CLASS_MAP.put("CalendarView", "android.widget.CalendarView");
        WIDGET_CLASS_MAP.put("DatePicker", "android.widget.DatePicker");
        WIDGET_CLASS_MAP.put("TimePicker", "android.widget.TimePicker");
        WIDGET_CLASS_MAP.put("VideoView", "android.widget.VideoView");
        WIDGET_CLASS_MAP.put("Chronometer", "android.widget.Chronometer");
        WIDGET_CLASS_MAP.put("TextClock", "android.widget.TextClock");
        WIDGET_CLASS_MAP.put("SearchView", "android.widget.SearchView");

        WIDGET_CLASS_MAP.put("LinearLayout", "android.widget.LinearLayout");
        WIDGET_CLASS_MAP.put("FrameLayout", "android.widget.FrameLayout");
        WIDGET_CLASS_MAP.put("RelativeLayout", "android.widget.RelativeLayout");
        WIDGET_CLASS_MAP.put("ScrollView", "android.widget.ScrollView");
        WIDGET_CLASS_MAP.put("HorizontalScrollView", "android.widget.HorizontalScrollView");
        WIDGET_CLASS_MAP.put("TableLayout", "android.widget.TableLayout");
        WIDGET_CLASS_MAP.put("TableRow", "android.widget.TableRow");
        WIDGET_CLASS_MAP.put("GridLayout", "android.widget.GridLayout");
        WIDGET_CLASS_MAP.put("ViewSwitcher", "android.widget.ViewSwitcher");
        WIDGET_CLASS_MAP.put("ViewFlipper", "android.widget.ViewFlipper");
        WIDGET_CLASS_MAP.put("Toolbar", "android.widget.Toolbar");

        WIDGET_CLASS_MAP.put("androidx.constraintlayout.widget.ConstraintLayout", "androidx.constraintlayout.widget.ConstraintLayout");
        WIDGET_CLASS_MAP.put("androidx.constraintlayout.widget.Guideline", "androidx.constraintlayout.widget.Guideline");
        WIDGET_CLASS_MAP.put("androidx.constraintlayout.widget.Barrier", "androidx.constraintlayout.widget.Barrier");
        WIDGET_CLASS_MAP.put("androidx.constraintlayout.widget.Group", "androidx.constraintlayout.widget.Group");
        WIDGET_CLASS_MAP.put("androidx.cardview.widget.CardView", "androidx.cardview.widget.CardView");
        WIDGET_CLASS_MAP.put("androidx.core.widget.NestedScrollView", "androidx.core.widget.NestedScrollView");
        WIDGET_CLASS_MAP.put("androidx.recyclerview.widget.RecyclerView", "androidx.recyclerview.widget.RecyclerView");
        WIDGET_CLASS_MAP.put("androidx.coordinatorlayout.widget.CoordinatorLayout", "androidx.coordinatorlayout.widget.CoordinatorLayout");
        WIDGET_CLASS_MAP.put("androidx.swiperefreshlayout.widget.SwipeRefreshLayout", "androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
        WIDGET_CLASS_MAP.put("androidx.viewpager2.widget.ViewPager2", "androidx.viewpager2.widget.ViewPager2");
        WIDGET_CLASS_MAP.put("androidx.drawerlayout.widget.DrawerLayout", "androidx.drawerlayout.widget.DrawerLayout");
        WIDGET_CLASS_MAP.put("androidx.appcompat.widget.Toolbar", "androidx.appcompat.widget.Toolbar");
        WIDGET_CLASS_MAP.put("androidx.appcompat.widget.AppCompatTextView", "androidx.appcompat.widget.AppCompatTextView");
        WIDGET_CLASS_MAP.put("androidx.appcompat.widget.AppCompatButton", "androidx.appcompat.widget.AppCompatButton");
        WIDGET_CLASS_MAP.put("androidx.appcompat.widget.AppCompatImageView", "androidx.appcompat.widget.AppCompatImageView");
        WIDGET_CLASS_MAP.put("androidx.appcompat.widget.AppCompatEditText", "androidx.appcompat.widget.AppCompatEditText");
        WIDGET_CLASS_MAP.put("androidx.appcompat.widget.SwitchCompat", "androidx.appcompat.widget.SwitchCompat");
        WIDGET_CLASS_MAP.put("com.google.android.material.card.MaterialCardView", "com.google.android.material.card.MaterialCardView");
        WIDGET_CLASS_MAP.put("com.google.android.material.button.MaterialButton", "com.google.android.material.button.MaterialButton");
        WIDGET_CLASS_MAP.put("com.google.android.material.floatingactionbutton.FloatingActionButton", "com.google.android.material.floatingactionbutton.FloatingActionButton");
        WIDGET_CLASS_MAP.put("com.google.android.material.appbar.AppBarLayout", "com.google.android.material.appbar.AppBarLayout");
        WIDGET_CLASS_MAP.put("com.google.android.material.appbar.MaterialToolbar", "com.google.android.material.appbar.MaterialToolbar");
        WIDGET_CLASS_MAP.put("com.google.android.material.textfield.TextInputLayout", "com.google.android.material.textfield.TextInputLayout");
        WIDGET_CLASS_MAP.put("com.google.android.material.textfield.TextInputEditText", "com.google.android.material.textfield.TextInputEditText");
        WIDGET_CLASS_MAP.put("com.google.android.material.chip.ChipGroup", "com.google.android.material.chip.ChipGroup");
        WIDGET_CLASS_MAP.put("com.google.android.material.chip.Chip", "com.google.android.material.chip.Chip");
        WIDGET_CLASS_MAP.put("com.google.android.material.tabs.TabLayout", "com.google.android.material.tabs.TabLayout");
        WIDGET_CLASS_MAP.put("com.google.android.material.bottomnavigation.BottomNavigationView", "com.google.android.material.bottomnavigation.BottomNavigationView");
        WIDGET_CLASS_MAP.put("com.google.android.material.slider.Slider", "com.google.android.material.slider.Slider");
        WIDGET_CLASS_MAP.put("com.google.android.material.switchmaterial.SwitchMaterial", "com.google.android.material.switchmaterial.SwitchMaterial");
        WIDGET_CLASS_MAP.put("com.google.android.material.textview.MaterialTextView", "com.google.android.material.textview.MaterialTextView");
        WIDGET_CLASS_MAP.put("com.google.android.material.imageview.ShapeableImageView", "com.google.android.material.imageview.ShapeableImageView");
    }

    private final Context context;
    private final ProjectResourceResolver resources;
    private final AiPreviewAssistant aiAssistant;
    private final AiXmlFixer xmlFixer;
    private final boolean autoFixBrokenXml;
    private final boolean showPlaceholdersForUnknown;
    private final int maxIncludeDepth;

    private final Map<String, Integer> idMap = new HashMap<>();
    private final List<PreviewIssue> issues = new ArrayList<>();

    public UniversalXmlPreviewLoader(Context context) {
        this(context, new ProjectResourceResolver() {}, null, true, true, 6);
    }

    public UniversalXmlPreviewLoader(
            Context context,
            ProjectResourceResolver resources,
            AiPreviewAssistant aiAssistant,
            boolean autoFixBrokenXml,
            boolean showPlaceholdersForUnknown,
            int maxIncludeDepth
    ) {
        this.context = context;
        this.resources = resources != null ? resources : new ProjectResourceResolver() {};
        this.aiAssistant = aiAssistant;
        this.xmlFixer = new AiXmlFixer(aiAssistant);
        this.autoFixBrokenXml = autoFixBrokenXml;
        this.showPlaceholdersForUnknown = showPlaceholdersForUnknown;
        this.maxIncludeDepth = Math.max(1, maxIncludeDepth);
    }

    public AiXmlFixer getXmlFixer() {
        return xmlFixer;
    }

    /**
     * Loads any raw XML layout string into a View. Guaranteed never to throw.
     */
    public PreviewResult load(String rawXml) {
        idMap.clear();
        issues.clear();

        String activeXml = rawXml;
        boolean autoFixed = false;

        if (rawXml == null || rawXml.trim().isEmpty()) {
            List<PreviewIssue> emptyIssues = new ArrayList<>();
            emptyIssues.add(new PreviewIssue(PreviewIssue.Severity.ERROR, "root", "XML input is empty"));
            return new PreviewResult(createErrorBanner("Empty XML layout"), new HashMap<>(idMap), emptyIssues, "", false);
        }

        // First try raw XML directly; if invalid, automatically run AiXmlFixer
        FrameLayout rootContainer = new FrameLayout(context);
        rootContainer.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        boolean success = tryParseInto(rawXml, rootContainer, 0);
        if (!success && autoFixBrokenXml) {
            AiXmlFixer.FixReport report = xmlFixer.fix(rawXml);
            activeXml = report.getFixedXml();
            autoFixed = report.isWasModified();
            for (String msg : report.getFixesApplied()) {
                issues.add(new PreviewIssue(PreviewIssue.Severity.INFO, "ai-fixer", msg));
            }

            rootContainer.removeAllViews();
            idMap.clear();
            tryParseInto(activeXml, rootContainer, 0);
        }

        if (rootContainer.getChildCount() == 0) {
            String msg = issues.isEmpty()
                    ? "Could not render layout preview"
                    : issues.get(issues.size() - 1).getMessage();
            rootContainer.addView(createErrorBanner(msg));
        }

        View finalRoot;
        if (rootContainer.getChildCount() == 1) {
            finalRoot = rootContainer.getChildAt(0);
            rootContainer.removeView(finalRoot);
        } else {
            finalRoot = rootContainer;
        }

        return new PreviewResult(finalRoot, new HashMap<>(idMap), new ArrayList<>(issues), activeXml, autoFixed);
    }

    private boolean tryParseInto(String xml, ViewGroup rootParent, int depth) {
        try {
            collectAllIds(xml);
            XmlPullParser parser = createParser(xml);
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    parseElement(parser, rootParent, depth);
                }
                eventType = parser.next();
            }
            return true;
        } catch (Throwable t) {
            issues.add(new PreviewIssue(
                    PreviewIssue.Severity.ERROR,
                    "parser",
                    "XML parse error: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName())
            ));
            return false;
        }
    }

    private XmlPullParser createParser(String xml) throws Exception {
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(xml));
        return parser;
    }

    private void collectAllIds(String xml) {
        try {
            XmlPullParser parser = createParser(xml);
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    for (int i = 0; i < parser.getAttributeCount(); i++) {
                        if ("id".equals(parser.getAttributeName(i))) {
                            getOrCreateId(parser.getAttributeValue(i));
                        }
                    }
                }
                event = parser.next();
            }
        } catch (Throwable ignored) {
        }
    }

    private void parseElement(XmlPullParser parser, ViewGroup parent, int depth) throws Exception {
        String rawTag = parser.getName();
        if (rawTag == null) return;

        Map<String, String> attrs = readAttributes(parser);

        if ("merge".equals(rawTag)) {
            parseChildren(parser, parent, depth);
            return;
        }
        if ("include".equals(rawTag)) {
            handleInclude(attrs, parent, depth);
            skipToEndTag(parser);
            return;
        }
        if ("requestFocus".equals(rawTag) || "tag".equals(rawTag)) {
            skipToEndTag(parser);
            return;
        }

        String effectiveTag = ("view".equals(rawTag) && attrs.containsKey("class"))
                ? attrs.get("class")
                : rawTag;

        Map<String, String> mergedAttrs = mergeStyleAttributes(attrs);
        View view = createViewSafely(effectiveTag, mergedAttrs);

        String idAttr = mergedAttrs.get("android:id");
        if (idAttr != null) view.setId(getOrCreateId(idAttr));

        ViewGroup.LayoutParams lp = createLayoutParams(parent, mergedAttrs);
        view.setLayoutParams(lp);

        applyCommonViewAttributes(view, mergedAttrs);
        applyWidgetAttributes(view, effectiveTag, mergedAttrs);

        try {
            parent.addView(view, lp);
        } catch (Throwable err) {
            issues.add(new PreviewIssue(
                    PreviewIssue.Severity.WARNING,
                    effectiveTag,
                    "Parent " + parent.getClass().getSimpleName() + " rejected child: " + err.getMessage()
            ));
        }

        if (view instanceof ViewGroup) {
            parseChildren(parser, (ViewGroup) view, depth);
        } else {
            skipToEndTag(parser);
        }
    }

    private void parseChildren(XmlPullParser parser, ViewGroup parent, int depth) throws Exception {
        int startDepth = parser.getDepth();
        int event = parser.next();
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                parseElement(parser, parent, depth);
            } else if (event == XmlPullParser.END_TAG && parser.getDepth() == startDepth) {
                return;
            }
            event = parser.next();
        }
    }

    private void skipToEndTag(XmlPullParser parser) throws Exception {
        int startDepth = parser.getDepth();
        int event = parser.next();
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.END_TAG && parser.getDepth() == startDepth) return;
            event = parser.next();
        }
    }

    private void handleInclude(Map<String, String> attrs, ViewGroup parent, int depth) {
        if (depth >= maxIncludeDepth) {
            issues.add(new PreviewIssue(
                    PreviewIssue.Severity.WARNING,
                    "include",
                    "Max include depth (" + maxIncludeDepth + ") reached"
            ));
            return;
        }
        String layoutRef = attrs.get("layout");
        if (layoutRef == null) return;
        String layoutName = stripPrefix(layoutRef, "@layout/");
        String includedXml = resources.resolveLayoutXml(layoutName);
        if (includedXml == null || includedXml.trim().isEmpty()) {
            if (showPlaceholdersForUnknown) {
                parent.addView(createPlaceholderView("include: " + layoutRef, attrs));
            }
            return;
        }
        tryParseInto(includedXml, parent, depth + 1);
    }

    private Map<String, String> readAttributes(XmlPullParser parser) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            String name = parser.getAttributeName(i);
            if (name == null) continue;
            String value = parser.getAttributeValue(i);
            if (value == null) value = "";
            String ns = parser.getAttributeNamespace(i);
            if (ns == null) ns = "";

            String prefix;
            if (ns.contains("apk/res/android")) prefix = "android:";
            else if (ns.contains("apk/res-auto")) prefix = "app:";
            else if (ns.contains("tools")) prefix = "tools:";
            else prefix = "";
            map.put(prefix + name, value);
        }
        return map;
    }

    private Map<String, String> mergeStyleAttributes(Map<String, String> attrs) {
        String styleRef = attrs.get("style");
        if (styleRef == null) return attrs;
        String styleName = stripPrefix(stripPrefix(styleRef, "@style/"), "?");
        Map<String, String> styleAttrs = resources.resolveStyleAttributes(styleName);
        if (styleAttrs == null || styleAttrs.isEmpty()) return attrs;
        Map<String, String> merged = new LinkedHashMap<>();
        merged.putAll(styleAttrs);
        merged.putAll(attrs);
        return merged;
    }

    private View createViewSafely(String tag, Map<String, String> attrs) {
        if ("fragment".equals(tag)
                || "androidx.fragment.app.FragmentContainerView".equals(tag)
                || "ViewStub".equals(tag)) {
            String label = attrs.get("android:name");
            if (label == null) label = attrs.get("app:name");
            if (label == null) label = tag;
            return createPlaceholderView(tag + "\n" + label, attrs);
        }

        switch (tag) {
            case "LinearLayout": return new LinearLayout(context);
            case "FrameLayout": return new FrameLayout(context);
            case "RelativeLayout": return new RelativeLayout(context);
            case "ScrollView": return new ScrollView(context);
            case "HorizontalScrollView": return new HorizontalScrollView(context);
            case "TextView": return new TextView(context);
            case "EditText": return new EditText(context);
            case "Button": return new Button(context);
            case "ImageView": return new ImageView(context);
            case "ImageButton": return new ImageButton(context);
            case "CheckBox": return new CheckBox(context);
            case "RadioGroup": return new RadioGroup(context);
            case "RadioButton": return new RadioButton(context);
            case "Switch": return new Switch(context);
            case "ToggleButton": return new ToggleButton(context);
            case "ProgressBar": return new ProgressBar(context);
            case "SeekBar": return new SeekBar(context);
            case "RatingBar": return new RatingBar(context);
            case "Spinner": return new Spinner(context);
            case "Space": return new Space(context);
            case "View": return new View(context);
            default: break;
        }

        String className = WIDGET_CLASS_MAP.get(tag);
        if (className == null) className = tag;

        try {
            Class<?> clazz = Class.forName(className);
            if (View.class.isAssignableFrom(clazz)) {
                Constructor<?> ctor = clazz.getConstructor(Context.class);
                return (View) ctor.newInstance(context);
            }
        } catch (Throwable ignored) {
        }

        String aiNote = null;
        if (aiAssistant != null) {
            try {
                aiNote = aiAssistant.describeFallbackView(tag, attrs);
            } catch (Throwable ignored) {
            }
        }

        issues.add(new PreviewIssue(
                PreviewIssue.Severity.WARNING,
                tag,
                "Unknown view '" + tag + "' rendered as placeholder"
        ));

        String shortName = tag.contains(".") ? tag.substring(tag.lastIndexOf('.') + 1) : tag;
        return createPlaceholderView(aiNote != null ? aiNote : shortName, attrs);
    }

    private ViewGroup.LayoutParams createLayoutParams(ViewGroup parent, Map<String, String> attrs) {
        int width = parseLayoutSize(attrs.get("android:layout_width"), ViewGroup.LayoutParams.WRAP_CONTENT);
        int height = parseLayoutSize(attrs.get("android:layout_height"), ViewGroup.LayoutParams.WRAP_CONTENT);

        ViewGroup.LayoutParams lp;
        if ("androidx.constraintlayout.widget.ConstraintLayout".equals(parent.getClass().getName())) {
            lp = createConstraintLayoutParams(width, height, attrs);
        } else if (parent instanceof LinearLayout) {
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(width, height);
            Float weight = parseFloatOrNull(attrs.get("android:layout_weight"));
            if (weight != null) llp.weight = weight;
            String gravity = attrs.get("android:layout_gravity");
            if (gravity != null) llp.gravity = parseGravity(gravity);
            lp = llp;
        } else if (parent instanceof RelativeLayout) {
            RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(width, height);
            applyRelativeRules(rlp, attrs);
            lp = rlp;
        } else if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(width, height);
            String gravity = attrs.get("android:layout_gravity");
            if (gravity != null) flp.gravity = parseGravity(gravity);
            lp = flp;
        } else if (parent instanceof TableRow) {
            TableRow.LayoutParams tlp = new TableRow.LayoutParams(width, height);
            Integer span = parseIntOrNull(attrs.get("android:layout_span"));
            if (span != null) tlp.span = span;
            Float weight = parseFloatOrNull(attrs.get("android:layout_weight"));
            if (weight != null) tlp.weight = weight;
            String gravity = attrs.get("android:layout_gravity");
            if (gravity != null) tlp.gravity = parseGravity(gravity);
            lp = tlp;
        } else {
            lp = new ViewGroup.MarginLayoutParams(width, height);
        }

        if (lp instanceof ViewGroup.MarginLayoutParams) {
            applyMargins((ViewGroup.MarginLayoutParams) lp, attrs);
        }
        return lp;
    }

    private ViewGroup.LayoutParams createConstraintLayoutParams(
            int width,
            int height,
            Map<String, String> attrs
    ) {
        try {
            Class<?> lpClass = Class.forName("androidx.constraintlayout.widget.ConstraintLayout$LayoutParams");
            Constructor<?> ctor = lpClass.getConstructor(int.class, int.class);
            ViewGroup.LayoutParams lp = (ViewGroup.LayoutParams) ctor.newInstance(width, height);

            setConstraintId(lpClass, lp, "startToStart", attrs.get("app:layout_constraintStart_toStartOf"));
            setConstraintId(lpClass, lp, "startToEnd", attrs.get("app:layout_constraintStart_toEndOf"));
            setConstraintId(lpClass, lp, "endToStart", attrs.get("app:layout_constraintEnd_toStartOf"));
            setConstraintId(lpClass, lp, "endToEnd", attrs.get("app:layout_constraintEnd_toEndOf"));
            setConstraintId(lpClass, lp, "leftToLeft", attrs.get("app:layout_constraintLeft_toLeftOf"));
            setConstraintId(lpClass, lp, "leftToRight", attrs.get("app:layout_constraintLeft_toRightOf"));
            setConstraintId(lpClass, lp, "rightToLeft", attrs.get("app:layout_constraintRight_toLeftOf"));
            setConstraintId(lpClass, lp, "rightToRight", attrs.get("app:layout_constraintRight_toRightOf"));
            setConstraintId(lpClass, lp, "topToTop", attrs.get("app:layout_constraintTop_toTopOf"));
            setConstraintId(lpClass, lp, "topToBottom", attrs.get("app:layout_constraintTop_toBottomOf"));
            setConstraintId(lpClass, lp, "bottomToTop", attrs.get("app:layout_constraintBottom_toTopOf"));
            setConstraintId(lpClass, lp, "bottomToBottom", attrs.get("app:layout_constraintBottom_toBottomOf"));
            setConstraintId(lpClass, lp, "baselineToBaseline", attrs.get("app:layout_constraintBaseline_toBaselineOf"));

            setConstraintFloat(lpClass, lp, "horizontalBias", attrs.get("app:layout_constraintHorizontal_bias"));
            setConstraintFloat(lpClass, lp, "verticalBias", attrs.get("app:layout_constraintVertical_bias"));
            setConstraintFloat(lpClass, lp, "horizontalWeight", attrs.get("app:layout_constraintHorizontal_weight"));
            setConstraintFloat(lpClass, lp, "verticalWeight", attrs.get("app:layout_constraintVertical_weight"));

            String ratio = attrs.get("app:layout_constraintDimensionRatio");
            if (ratio != null) {
                try {
                    Field f = lpClass.getField("dimensionRatio");
                    f.set(lp, ratio);
                } catch (Throwable ignored) {
                }
            }
            return lp;
        } catch (Throwable t) {
            return new ViewGroup.MarginLayoutParams(width, height);
        }
    }

    private void setConstraintId(Class<?> lpClass, Object lp, String fieldName, String raw) {
        if (raw == null) return;
        int targetId = "parent".equals(raw) ? 0 : getOrCreateId(raw);
        try {
            lpClass.getField(fieldName).setInt(lp, targetId);
        } catch (Throwable ignored) {
        }
    }

    private void setConstraintFloat(Class<?> lpClass, Object lp, String fieldName, String raw) {
        Float value = parseFloatOrNull(raw);
        if (value == null) return;
        try {
            lpClass.getField(fieldName).setFloat(lp, value);
        } catch (Throwable ignored) {
        }
    }

    private void applyRelativeRules(RelativeLayout.LayoutParams lp, Map<String, String> attrs) {
        addBoolRule(lp, attrs, "android:layout_alignParentTop", RelativeLayout.ALIGN_PARENT_TOP);
        addBoolRule(lp, attrs, "android:layout_alignParentBottom", RelativeLayout.ALIGN_PARENT_BOTTOM);
        addBoolRule(lp, attrs, "android:layout_alignParentLeft", RelativeLayout.ALIGN_PARENT_LEFT);
        addBoolRule(lp, attrs, "android:layout_alignParentRight", RelativeLayout.ALIGN_PARENT_RIGHT);
        addBoolRule(lp, attrs, "android:layout_alignParentStart", RelativeLayout.ALIGN_PARENT_START);
        addBoolRule(lp, attrs, "android:layout_alignParentEnd", RelativeLayout.ALIGN_PARENT_END);
        addBoolRule(lp, attrs, "android:layout_centerInParent", RelativeLayout.CENTER_IN_PARENT);
        addBoolRule(lp, attrs, "android:layout_centerHorizontal", RelativeLayout.CENTER_HORIZONTAL);
        addBoolRule(lp, attrs, "android:layout_centerVertical", RelativeLayout.CENTER_VERTICAL);

        addIdRule(lp, attrs, "android:layout_above", RelativeLayout.ABOVE);
        addIdRule(lp, attrs, "android:layout_below", RelativeLayout.BELOW);
        addIdRule(lp, attrs, "android:layout_toLeftOf", RelativeLayout.LEFT_OF);
        addIdRule(lp, attrs, "android:layout_toRightOf", RelativeLayout.RIGHT_OF);
        addIdRule(lp, attrs, "android:layout_toStartOf", RelativeLayout.START_OF);
        addIdRule(lp, attrs, "android:layout_toEndOf", RelativeLayout.END_OF);
        addIdRule(lp, attrs, "android:layout_alignTop", RelativeLayout.ALIGN_TOP);
        addIdRule(lp, attrs, "android:layout_alignBottom", RelativeLayout.ALIGN_BOTTOM);
        addIdRule(lp, attrs, "android:layout_alignStart", RelativeLayout.ALIGN_START);
        addIdRule(lp, attrs, "android:layout_alignEnd", RelativeLayout.ALIGN_END);
    }

    private void addBoolRule(RelativeLayout.LayoutParams lp, Map<String, String> attrs, String attr, int verb) {
        if ("true".equals(attrs.get(attr))) lp.addRule(verb);
    }

    private void addIdRule(RelativeLayout.LayoutParams lp, Map<String, String> attrs, String attr, int verb) {
        String raw = attrs.get(attr);
        if (raw != null) lp.addRule(verb, getOrCreateId(raw));
    }

    private void applyMargins(ViewGroup.MarginLayoutParams lp, Map<String, String> attrs) {
        int all = attrs.containsKey("android:layout_margin") ? parseDimenPx(attrs.get("android:layout_margin")) : 0;
        int h = attrs.containsKey("android:layout_marginHorizontal") ? parseDimenPx(attrs.get("android:layout_marginHorizontal")) : all;
        int v = attrs.containsKey("android:layout_marginVertical") ? parseDimenPx(attrs.get("android:layout_marginVertical")) : all;

        int left = attrs.containsKey("android:layout_marginLeft") ? parseDimenPx(attrs.get("android:layout_marginLeft")) : h;
        int right = attrs.containsKey("android:layout_marginRight") ? parseDimenPx(attrs.get("android:layout_marginRight")) : h;
        int top = attrs.containsKey("android:layout_marginTop") ? parseDimenPx(attrs.get("android:layout_marginTop")) : v;
        int bottom = attrs.containsKey("android:layout_marginBottom") ? parseDimenPx(attrs.get("android:layout_marginBottom")) : v;

        lp.setMargins(left, top, right, bottom);
        if (attrs.containsKey("android:layout_marginStart")) lp.setMarginStart(parseDimenPx(attrs.get("android:layout_marginStart")));
        if (attrs.containsKey("android:layout_marginEnd")) lp.setMarginEnd(parseDimenPx(attrs.get("android:layout_marginEnd")));
    }

    private void applyCommonViewAttributes(View view, Map<String, String> attrs) {
        int pAll = attrs.containsKey("android:padding") ? parseDimenPx(attrs.get("android:padding")) : -1;
        int pH = attrs.containsKey("android:paddingHorizontal") ? parseDimenPx(attrs.get("android:paddingHorizontal")) : pAll;
        int pV = attrs.containsKey("android:paddingVertical") ? parseDimenPx(attrs.get("android:paddingVertical")) : pAll;

        int pStart = firstPresentDimen(attrs, "android:paddingStart", "android:paddingLeft", pH, view.getPaddingStart());
        int pEnd = firstPresentDimen(attrs, "android:paddingEnd", "android:paddingRight", pH, view.getPaddingEnd());
        int pTop = attrs.containsKey("android:paddingTop") ? parseDimenPx(attrs.get("android:paddingTop")) : (pV >= 0 ? pV : view.getPaddingTop());
        int pBottom = attrs.containsKey("android:paddingBottom") ? parseDimenPx(attrs.get("android:paddingBottom")) : (pV >= 0 ? pV : view.getPaddingBottom());
        view.setPaddingRelative(pStart, pTop, pEnd, pBottom);

        String bg = attrs.get("android:background");
        if (bg != null) {
            Integer color = parseColorOrNull(bg);
            if (color != null) {
                view.setBackgroundColor(color);
            } else if (bg.startsWith("@drawable/") || bg.startsWith("@mipmap/")) {
                String resName = bg.substring(bg.indexOf('/') + 1);
                Drawable d = resources.resolveDrawable(resName);
                if (d != null) view.setBackground(d);
            }
        }

        String bgTint = firstNonNull(attrs.get("android:backgroundTint"), attrs.get("app:backgroundTint"));
        if (bgTint != null) {
            Integer color = parseColorOrNull(bgTint);
            if (color != null) view.setBackgroundTintList(ColorStateList.valueOf(color));
        }

        String vis = firstNonNull(attrs.get("tools:visibility"), attrs.get("android:visibility"));
        if (vis != null) {
            if ("invisible".equals(vis)) view.setVisibility(View.INVISIBLE);
            else if ("gone".equals(vis)) view.setVisibility(View.GONE);
            else view.setVisibility(View.VISIBLE);
        }

        Float alpha = parseFloatOrNull(attrs.get("android:alpha"));
        if (alpha != null) view.setAlpha(alpha);
        if (attrs.containsKey("android:elevation")) view.setElevation(parseDimenPx(attrs.get("android:elevation")));
        Float rotation = parseFloatOrNull(attrs.get("android:rotation"));
        if (rotation != null) view.setRotation(rotation);
        Float scaleX = parseFloatOrNull(attrs.get("android:scaleX"));
        if (scaleX != null) view.setScaleX(scaleX);
        Float scaleY = parseFloatOrNull(attrs.get("android:scaleY"));
        if (scaleY != null) view.setScaleY(scaleY);
        if (attrs.containsKey("android:translationX")) view.setTranslationX(parseDimenPx(attrs.get("android:translationX")));
        if (attrs.containsKey("android:translationY")) view.setTranslationY(parseDimenPx(attrs.get("android:translationY")));
        if (attrs.containsKey("android:minWidth")) view.setMinimumWidth(parseDimenPx(attrs.get("android:minWidth")));
        if (attrs.containsKey("android:minHeight")) view.setMinimumHeight(parseDimenPx(attrs.get("android:minHeight")));
        if (attrs.containsKey("android:contentDescription")) view.setContentDescription(resolveString(attrs.get("android:contentDescription")));
        if (attrs.containsKey("android:enabled")) view.setEnabled(!"false".equals(attrs.get("android:enabled")));
        if (attrs.containsKey("android:clickable")) view.setClickable("true".equals(attrs.get("android:clickable")));
        if (attrs.containsKey("android:tag")) view.setTag(attrs.get("android:tag"));
    }

    private void applyWidgetAttributes(View view, String tag, Map<String, String> attrs) {
        if (view instanceof LinearLayout) {
            LinearLayout ll = (LinearLayout) view;
            ll.setOrientation("horizontal".equals(attrs.get("android:orientation"))
                    ? LinearLayout.HORIZONTAL
                    : LinearLayout.VERTICAL);
            if (attrs.containsKey("android:gravity")) ll.setGravity(parseGravity(attrs.get("android:gravity")));
            Float ws = parseFloatOrNull(attrs.get("android:weightSum"));
            if (ws != null) ll.setWeightSum(ws);
        }

        if (view instanceof RelativeLayout && attrs.containsKey("android:gravity")) {
            ((RelativeLayout) view).setGravity(parseGravity(attrs.get("android:gravity")));
        }

        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            String previewText = firstNonNull(attrs.get("tools:text"), attrs.get("android:text"));
            if (previewText != null) tv.setText(resolveString(previewText));

            if (attrs.containsKey("android:hint")) tv.setHint(resolveString(attrs.get("android:hint")));
            Integer textColor = parseColorOrNull(attrs.get("android:textColor"));
            if (textColor != null) tv.setTextColor(textColor);
            Integer hintColor = parseColorOrNull(attrs.get("android:textColorHint"));
            if (hintColor != null) tv.setHintTextColor(hintColor);

            if (attrs.containsKey("android:textSize")) {
                Float sp = parseTextSizeSp(attrs.get("android:textSize"));
                if (sp != null) tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            }
            if (attrs.containsKey("android:gravity")) tv.setGravity(parseGravity(attrs.get("android:gravity")));
            String textStyle = attrs.get("android:textStyle");
            if (textStyle != null) {
                int tf = Typeface.NORMAL;
                if (textStyle.contains("bold") && textStyle.contains("italic")) tf = Typeface.BOLD_ITALIC;
                else if (textStyle.contains("bold")) tf = Typeface.BOLD;
                else if (textStyle.contains("italic")) tf = Typeface.ITALIC;
                tv.setTypeface(tv.getTypeface(), tf);
            }
            if (attrs.containsKey("android:textAllCaps")) tv.setAllCaps("true".equals(attrs.get("android:textAllCaps")));
            if (attrs.containsKey("android:singleLine")) tv.setSingleLine("true".equals(attrs.get("android:singleLine")));
            Integer maxLines = parseIntOrNull(attrs.get("android:maxLines"));
            if (maxLines != null) tv.setMaxLines(maxLines);
            Integer lines = parseIntOrNull(attrs.get("android:lines"));
            if (lines != null) tv.setLines(lines);

            String ell = attrs.get("android:ellipsize");
            if (ell != null) {
                switch (ell) {
                    case "start": tv.setEllipsize(TextUtils.TruncateAt.START); break;
                    case "middle": tv.setEllipsize(TextUtils.TruncateAt.MIDDLE); break;
                    case "marquee": tv.setEllipsize(TextUtils.TruncateAt.MARQUEE); break;
                    case "end": tv.setEllipsize(TextUtils.TruncateAt.END); break;
                    default: break;
                }
            }
            if (attrs.containsKey("android:inputType")) tv.setInputType(parseInputType(attrs.get("android:inputType")));
            Float ls = parseFloatOrNull(attrs.get("android:letterSpacing"));
            if (ls != null) tv.setLetterSpacing(ls);

            String align = attrs.get("android:textAlignment");
            if (align != null) {
                switch (align) {
                    case "center": tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); break;
                    case "textEnd":
                    case "viewEnd": tv.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END); break;
                    case "textStart":
                    case "viewStart": tv.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START); break;
                    default: tv.setTextAlignment(View.TEXT_ALIGNMENT_INHERIT); break;
                }
            }
            if (view instanceof CompoundButton && attrs.containsKey("android:checked")) {
                ((CompoundButton) view).setChecked("true".equals(attrs.get("android:checked")));
            }
        }

        if (view instanceof ImageView) {
            ImageView iv = (ImageView) view;
            String src = firstNonNull(attrs.get("tools:src"), firstNonNull(attrs.get("app:srcCompat"), attrs.get("android:src")));
            if (src != null) {
                Integer color = parseColorOrNull(src);
                if (color != null) {
                    iv.setImageDrawable(new ColorDrawable(color));
                } else {
                    String resName = src.substring(src.indexOf('/') + 1);
                    Drawable drawable = resources.resolveDrawable(resName);
                    if (drawable != null) iv.setImageDrawable(drawable);
                    else iv.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }
            String st = attrs.get("android:scaleType");
            if (st != null) {
                try {
                    switch (st) {
                        case "center": iv.setScaleType(ImageView.ScaleType.CENTER); break;
                        case "centerCrop": iv.setScaleType(ImageView.ScaleType.CENTER_CROP); break;
                        case "centerInside": iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE); break;
                        case "fitCenter": iv.setScaleType(ImageView.ScaleType.FIT_CENTER); break;
                        case "fitStart": iv.setScaleType(ImageView.ScaleType.FIT_START); break;
                        case "fitEnd": iv.setScaleType(ImageView.ScaleType.FIT_END); break;
                        case "fitXY": iv.setScaleType(ImageView.ScaleType.FIT_XY); break;
                        case "matrix": iv.setScaleType(ImageView.ScaleType.MATRIX); break;
                        default: iv.setScaleType(ImageView.ScaleType.FIT_CENTER); break;
                    }
                } catch (Throwable ignored) {
                }
            }
            String tint = firstNonNull(attrs.get("app:tint"), attrs.get("android:tint"));
            if (tint != null) {
                Integer color = parseColorOrNull(tint);
                if (color != null) iv.setImageTintList(ColorStateList.valueOf(color));
            }
        }

        if (view instanceof ProgressBar) {
            ProgressBar pb = (ProgressBar) view;
            Integer max = parseIntOrNull(attrs.get("android:max"));
            if (max != null) pb.setMax(max);
            Integer progress = parseIntOrNull(attrs.get("android:progress"));
            if (progress != null) pb.setProgress(progress);
            if (attrs.containsKey("android:indeterminate")) pb.setIndeterminate("true".equals(attrs.get("android:indeterminate")));
        }

        if (view instanceof RatingBar) {
            RatingBar rb = (RatingBar) view;
            Integer numStars = parseIntOrNull(attrs.get("android:numStars"));
            if (numStars != null) rb.setNumStars(numStars);
            Float rating = parseFloatOrNull(attrs.get("android:rating"));
            if (rating != null) rb.setRating(rating);
            Float step = parseFloatOrNull(attrs.get("android:stepSize"));
            if (step != null) rb.setStepSize(step);
        }

        if (tag.contains("CardView")) {
            if (attrs.containsKey("app:cardCornerRadius")) invokeIfExists(view, "setRadius", float.class, (float) parseDimenPx(attrs.get("app:cardCornerRadius")));
            if (attrs.containsKey("app:cardElevation")) invokeIfExists(view, "setCardElevation", float.class, (float) parseDimenPx(attrs.get("app:cardElevation")));
            Integer cardBg = parseColorOrNull(attrs.get("app:cardBackgroundColor"));
            if (cardBg != null) invokeIfExists(view, "setCardBackgroundColor", int.class, cardBg);
            if (attrs.containsKey("app:strokeWidth")) invokeIfExists(view, "setStrokeWidth", int.class, parseDimenPx(attrs.get("app:strokeWidth")));
            Integer strokeColor = parseColorOrNull(attrs.get("app:strokeColor"));
            if (strokeColor != null) invokeIfExists(view, "setStrokeColor", int.class, strokeColor);
        }

        if (tag.contains("MaterialButton") && attrs.containsKey("app:cornerRadius")) {
            invokeIfExists(view, "setCornerRadius", int.class, parseDimenPx(attrs.get("app:cornerRadius")));
        }

        if (tag.contains("Toolbar")) {
            String title = firstNonNull(attrs.get("app:title"), attrs.get("android:title"));
            if (title != null) invokeIfExists(view, "setTitle", CharSequence.class, resolveString(title));
            String subtitle = firstNonNull(attrs.get("app:subtitle"), attrs.get("android:subtitle"));
            if (subtitle != null) invokeIfExists(view, "setSubtitle", CharSequence.class, resolveString(subtitle));
        }

        if (tag.contains("TextInputLayout") && attrs.containsKey("android:hint")) {
            invokeIfExists(view, "setHint", CharSequence.class, resolveString(attrs.get("android:hint")));
        }
    }

    private void invokeIfExists(Object target, String methodName, Class<?> paramType, Object value) {
        if (value == null) return;
        try {
            Method method = target.getClass().getMethod(methodName, paramType);
            method.invoke(target, value);
        } catch (Throwable ignored) {
        }
    }

    private int getOrCreateId(String rawId) {
        String clean = stripPrefix(rawId, "@+id/");
        clean = stripPrefix(clean, "@id/");
        clean = stripPrefix(clean, "@android:id/");
        Integer existing = idMap.get(clean);
        if (existing != null) return existing;
        int generated = View.generateViewId();
        idMap.put(clean, generated);
        return generated;
    }

    private String resolveString(String raw) {
        if (raw == null) return "";
        if (raw.startsWith("@string/")) {
            String key = stripPrefix(raw, "@string/");
            String resolved = resources.resolveString(key);
            return resolved != null ? resolved : raw;
        }
        return raw.replace("\\n", "\n");
    }

    private int parseLayoutSize(String raw, int defaultValue) {
        if (raw == null || raw.trim().isEmpty()) return defaultValue;
        if ("match_parent".equals(raw) || "fill_parent".equals(raw)) return ViewGroup.LayoutParams.MATCH_PARENT;
        if ("wrap_content".equals(raw)) return ViewGroup.LayoutParams.WRAP_CONTENT;
        return parseDimenPx(raw);
    }

    private int parseDimenPx(String raw) {
        if (raw == null) return 0;
        String trimmed = raw.trim();
        if (trimmed.startsWith("@dimen/")) {
            Integer resolved = resources.resolveDimenPx(stripPrefix(trimmed, "@dimen/"));
            return resolved != null ? resolved : 0;
        }
        Matcher matcher = DIMEN_PATTERN.matcher(trimmed);
        if (!matcher.find()) return 0;
        Float value = parseFloatOrNull(matcher.group(1));
        if (value == null) return 0;
        String unitStr = matcher.group(2);
        int unit = TypedValue.COMPLEX_UNIT_DIP;
        if ("sp".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_SP;
        else if ("px".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_PX;
        else if ("pt".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_PT;
        else if ("in".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_IN;
        else if ("mm".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_MM;
        return Math.round(TypedValue.applyDimension(unit, value, context.getResources().getDisplayMetrics()));
    }

    private Float parseTextSizeSp(String raw) {
        if (raw == null) return null;
        String clean = raw.trim();
        if (clean.startsWith("@dimen/")) {
            Integer px = resources.resolveDimenPx(stripPrefix(clean, "@dimen/"));
            if (px == null) return null;
            if (Build.VERSION.SDK_INT >= 34) {
                return TypedValue.deriveDimension(
                        TypedValue.COMPLEX_UNIT_SP,
                        px.floatValue(),
                        context.getResources().getDisplayMetrics()
                );
            }
            return px / context.getResources().getDisplayMetrics().scaledDensity;
        }
        clean = clean.replace("sp", "").replace("dp", "").replace("dip", "");
        return parseFloatOrNull(clean);
    }

    private Integer parseColorOrNull(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.startsWith("@color/")) return resources.resolveColor(stripPrefix(value, "@color/"));
        if (value.startsWith("@android:color/")) {
            Integer androidColor = parseAndroidColor(stripPrefix(value, "@android:color/"));
            if (androidColor != null) return androidColor;
        }
        if (value.startsWith("?") || value.startsWith("?attr/")
                || value.startsWith("?android:attr/")) {
            Integer themeColor = resolveThemeColor(value);
            if (themeColor != null) return themeColor;
        }
        if (!value.startsWith("#")) return null;
        String hex = value.substring(1);
        String normalized;
        if (hex.length() == 3) {
            normalized = "#" + hex.charAt(0) + hex.charAt(0)
                    + hex.charAt(1) + hex.charAt(1)
                    + hex.charAt(2) + hex.charAt(2);
        } else if (hex.length() == 4) {
            normalized = "#" + hex.charAt(0) + hex.charAt(0)
                    + hex.charAt(1) + hex.charAt(1)
                    + hex.charAt(2) + hex.charAt(2)
                    + hex.charAt(3) + hex.charAt(3);
        } else if (hex.length() == 6 || hex.length() == 8) {
            normalized = "#" + hex;
        } else {
            return null;
        }
        try {
            return Color.parseColor(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Integer parseAndroidColor(String name) {
        if (name == null) return null;
        switch (name) {
            case "white": return Color.WHITE;
            case "black": return Color.BLACK;
            case "transparent": return Color.TRANSPARENT;
            case "darker_gray": return Color.DKGRAY;
            case "darkgray": return Color.DKGRAY;
            case "gray": return Color.GRAY;
            case "lighter_gray": return Color.LTGRAY;
            case "lightgray": return Color.LTGRAY;
            case "red": return Color.RED;
            case "green": return Color.GREEN;
            case "blue": return Color.BLUE;
            case "yellow": return Color.YELLOW;
            case "cyan": return Color.CYAN;
            case "magenta": return Color.MAGENTA;
            case "holo_blue_light": return Color.parseColor("#FF33B5E5");
            case "holo_blue_dark": return Color.parseColor("#FF0099CC");
            case "holo_green_light": return Color.parseColor("#FF99CC00");
            case "holo_green_dark": return Color.parseColor("#FF669900");
            case "holo_red_light": return Color.parseColor("#FFFF4444");
            case "holo_red_dark": return Color.parseColor("#FFCC0000");
            case "holo_orange_light": return Color.parseColor("#FFFFBB33");
            case "holo_orange_dark": return Color.parseColor("#FFFF8800");
            case "holo_purple": return Color.parseColor("#FFAA66CC");
            case "holo_blue_bright": return Color.parseColor("#FF00DDFF");
            default:
                try {
                    return Color.parseColor(name);
                } catch (IllegalArgumentException ignored) {
                    return null;
                }
        }
    }

    private Integer resolveThemeColor(String raw) {
        String attrName = raw.trim();
        if (attrName.startsWith("?")) attrName = attrName.substring(1);
        if (attrName.startsWith("attr/")) attrName = attrName.substring("attr/".length());
        if (attrName.isEmpty()) return null;
        try {
            int attrId;
            if (attrName.startsWith("android:")) {
                String name = attrName.substring("android:".length());
                if (name.startsWith("attr/")) name = name.substring("attr/".length());
                attrId = context.getResources().getIdentifier(name, "attr", "android");
            } else if (attrName.startsWith("androidx.")) {
                attrId = context.getResources().getIdentifier(attrName, "attr", context.getPackageName());
            } else {
                attrId = context.getResources().getIdentifier(attrName, "attr", context.getPackageName());
                if (attrId == 0) {
                    attrId = context.getResources().getIdentifier(attrName, "attr", "android");
                }
            }
            if (attrId == 0) return null;
            TypedValue typedValue = new TypedValue();
            if (!context.getTheme().resolveAttribute(attrId, typedValue, true)) return null;
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data;
            }
            if (typedValue.resourceId != 0) {
                return context.getColor(typedValue.resourceId);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private int parseGravity(String raw) {
        int result = Gravity.NO_GRAVITY;
        if (raw == null) return result;
        for (String part : raw.split("\\|")) {
            switch (part.trim()) {
                case "top": result |= Gravity.TOP; break;
                case "bottom": result |= Gravity.BOTTOM; break;
                case "left": result |= Gravity.LEFT; break;
                case "right": result |= Gravity.RIGHT; break;
                case "start": result |= Gravity.START; break;
                case "end": result |= Gravity.END; break;
                case "center": result |= Gravity.CENTER; break;
                case "center_vertical": result |= Gravity.CENTER_VERTICAL; break;
                case "center_horizontal": result |= Gravity.CENTER_HORIZONTAL; break;
                case "fill": result |= Gravity.FILL; break;
                case "fill_horizontal": result |= Gravity.FILL_HORIZONTAL; break;
                case "fill_vertical": result |= Gravity.FILL_VERTICAL; break;
                default: break;
            }
        }
        return result;
    }

    private int parseInputType(String raw) {
        int flags = 0;
        if (raw == null) return InputType.TYPE_CLASS_TEXT;
        for (String part : raw.split("\\|")) {
            switch (part.trim()) {
                case "text": flags |= InputType.TYPE_CLASS_TEXT; break;
                case "textPassword": flags |= InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD; break;
                case "textEmailAddress": flags |= InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS; break;
                case "textMultiLine": flags |= InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE; break;
                case "number": flags |= InputType.TYPE_CLASS_NUMBER; break;
                case "numberDecimal": flags |= InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL; break;
                case "phone": flags |= InputType.TYPE_CLASS_PHONE; break;
                default: break;
            }
        }
        return flags == 0 ? InputType.TYPE_CLASS_TEXT : flags;
    }

    private View createPlaceholderView(String label, Map<String, String> attrs) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1A6750A4"));
        bg.setStroke(dp(1), Color.parseColor("#6750A4"), dp(4), dp(3));
        bg.setCornerRadius(dp(6));

        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setTextSize(11f);
        tv.setTextColor(Color.parseColor("#4A3A7A"));
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(bg);
        tv.setPadding(dp(8), dp(6), dp(8), dp(6));
        tv.setMinimumWidth(attrs.containsKey("android:minWidth") ? parseDimenPx(attrs.get("android:minWidth")) : dp(64));
        tv.setMinimumHeight(attrs.containsKey("android:minHeight") ? parseDimenPx(attrs.get("android:minHeight")) : dp(36));
        return tv;
    }

    private View createErrorBanner(String message) {
        TextView tv = new TextView(context);
        tv.setText("Preview notice: " + message);
        tv.setTextSize(12f);
        tv.setTextColor(Color.parseColor("#B3261E"));
        tv.setBackgroundColor(Color.parseColor("#F9DEDC"));
        tv.setPadding(dp(12), dp(12), dp(12), dp(12));
        tv.setGravity(Gravity.CENTER_VERTICAL);
        return tv;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    private int firstPresentDimen(Map<String, String> attrs, String k1, String k2, int fallbackGroup, int current) {
        if (attrs.containsKey(k1)) return parseDimenPx(attrs.get(k1));
        if (attrs.containsKey(k2)) return parseDimenPx(attrs.get(k2));
        return fallbackGroup >= 0 ? fallbackGroup : current;
    }

    private String stripPrefix(String s, String prefix) {
        return s != null && s.startsWith(prefix) ? s.substring(prefix.length()) : s;
    }

    private String firstNonNull(String a, String b) {
        return a != null ? a : b;
    }

    private Float parseFloatOrNull(String raw) {
        if (raw == null) return null;
        try {
            return Float.parseFloat(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseIntOrNull(String raw) {
        if (raw == null) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
