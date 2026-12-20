package pro.androidx.activities.preview;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Powerful multi-stage broken Android XML repair engine (100% pure Java).
 *
 * Designed to recover valid, previewable Android layout XML from virtually any
 * broken, corrupted, truncated, pasted, or AI-mangled input:
 *
 *  Stage 1: Sanitization
 *    - Strips UTF-8 BOM, illegal XML 1.0 control chars, markdown code fences
 *      (```xml ... ```), and stray prose before the first '<' / after last '>'.
 *    - Converts smart/curly quotes & full-width Unicode symbols to ASCII.
 *    - Fixes malformed XML declarations and broken comments (double '--' inside comments).
 *
 *  Stage 2: Structural Tokenization & Tag Repair
 *    - Fixes spaces inside '< Tag' / '< / Tag>' and double slashes '//>'.
 *    - Fixes missing '>' before the next '<' tag.
 *    - Fixes missing '=' between attribute names and quoted values.
 *    - Fixes unquoted values, single/mismatched quotes, and stray ',' / ';' separators.
 *    - Deduplicates repeated attributes on the same tag.
 *    - Escapes raw '&', '<', '>' inside attribute values safely.
 *
 *  Stage 3: Tag Name & HTML-to-Android Auto-Correction
 *    - Converts accidental HTML tags (<div>, <p>, <span>, <input>, <button>, <img>)
 *      to Android equivalents.
 *    - Repairs exact typos & fuzzy Levenshtein matches for Android SDK, AndroidX,
 *      and Material widgets (e.g., Textvew -> TextView, ConstrainLayout -> ConstraintLayout).
 *
 *  Stage 4: Android Attribute & Value Normalization
 *    - Fixes missing/wrong namespace prefixes (android:, app:, tools:).
 *    - Fuzzy-fixes misspelled attribute names (layot_width, heigth, oriantation, etc.).
 *    - Injects missing required android:layout_width / android:layout_height.
 *    - Normalizes values: matchparent -> match_parent, wrapcontent -> wrap_content,
 *      bare numbers -> dp/sp, typoed units (16dps -> 16dp), bare/double-#/0x hex colors,
 *      named colors (red, blue, green, white, black, etc.), orientation/visibility/gravity
 *      aliases, malformed @+id/ values, and "parents" -> "parent".
 *
 *  Stage 5: Tree Balancing & Android Structural Rules
 *    - Balances unclosed tags, auto-closes mismatched tags, drops orphan closing tags.
 *    - Wraps multiple root elements in a vertical LinearLayout.
 *    - Wraps multiple direct children of ScrollView / HorizontalScrollView / NestedScrollView
 *      in a single LinearLayout so Android never crashes.
 *    - Injects missing xmlns:android, xmlns:app, xmlns:tools on the root tag.
 *    - Fixes typoed namespace URIs.
 *
 *  Stage 6: Validation, Pretty-Printing & Optional AI Escalation
 *    - Verifies output with XmlPullParser (up to 4 iterative passes).
 *    - Formats clean 4-space indented XML.
 *    - Optionally calls AiPreviewAssistant.repairBrokenXml(...) only if local repair
 *      still detects a structural parse error.
 */
public class AiXmlFixer {

    public static class FixReport {
        private final String fixedXml;
        private final List<String> fixesApplied;
        private final boolean wasModified;
        private final boolean valid;
        private final String remainingError;

        public FixReport(
                String fixedXml,
                List<String> fixesApplied,
                boolean wasModified,
                boolean valid,
                String remainingError
        ) {
            this.fixedXml = fixedXml;
            this.fixesApplied = Collections.unmodifiableList(fixesApplied);
            this.wasModified = wasModified;
            this.valid = valid;
            this.remainingError = remainingError;
        }

        public String getFixedXml() {
            return fixedXml;
        }

        public List<String> getFixesApplied() {
            return fixesApplied;
        }

        public boolean isWasModified() {
            return wasModified;
        }

        public boolean isValid() {
            return valid;
        }

        public String getRemainingError() {
            return remainingError;
        }
    }

    private static final String NS_ANDROID = "http://schemas.android.com/apk/res/android";
    private static final String NS_APP = "http://schemas.android.com/apk/res-auto";
    private static final String NS_TOOLS = "http://schemas.android.com/tools";

    private static final Set<String> NON_VIEW_TAGS = new HashSet<>(Arrays.asList(
            "merge", "include", "requestFocus", "tag", "data", "variable", "import", "layout"
    ));

    private static final Set<String> VOID_SELF_CLOSE_TAGS = new HashSet<>(Arrays.asList(
            "include", "requestFocus", "tag", "Space", "View", "ViewStub", "ImageView",
            "ImageButton", "EditText", "ProgressBar", "SeekBar", "RatingBar", "CheckBox",
            "RadioButton", "Switch", "ToggleButton", "TextView", "Button",
            "androidx.constraintlayout.widget.Guideline",
            "androidx.constraintlayout.widget.Barrier",
            "androidx.constraintlayout.widget.Group",
            "com.google.android.material.button.MaterialButton",
            "com.google.android.material.floatingactionbutton.FloatingActionButton",
            "com.google.android.material.textfield.TextInputEditText",
            "com.google.android.material.imageview.ShapeableImageView",
            "com.google.android.material.slider.Slider"
    ));

    private static final Set<String> VIEW_GROUP_TAGS = new HashSet<>(Arrays.asList(
            "LinearLayout", "FrameLayout", "RelativeLayout", "ScrollView", "HorizontalScrollView",
            "TableLayout", "TableRow", "GridLayout", "RadioGroup", "ViewSwitcher", "ViewFlipper",
            "Toolbar", "androidx.constraintlayout.widget.ConstraintLayout",
            "androidx.cardview.widget.CardView", "androidx.core.widget.NestedScrollView",
            "androidx.recyclerview.widget.RecyclerView",
            "androidx.coordinatorlayout.widget.CoordinatorLayout",
            "androidx.swiperefreshlayout.widget.SwipeRefreshLayout",
            "androidx.viewpager2.widget.ViewPager2",
            "androidx.drawerlayout.widget.DrawerLayout",
            "androidx.appcompat.widget.Toolbar",
            "com.google.android.material.card.MaterialCardView",
            "com.google.android.material.appbar.AppBarLayout",
            "com.google.android.material.appbar.MaterialToolbar",
            "com.google.android.material.textfield.TextInputLayout",
            "com.google.android.material.chip.ChipGroup",
            "com.google.android.material.tabs.TabLayout"
    ));

    private static final Set<String> SINGLE_CHILD_SCROLL_PARENTS = new HashSet<>(Arrays.asList(
            "ScrollView", "HorizontalScrollView", "androidx.core.widget.NestedScrollView"
    ));

    // Exact tag typo / shorthand / HTML tag mapping
    private static final Map<String, String> TAG_ALIASES = new HashMap<>();
    // Canonical known tags for fuzzy matching
    private static final List<String> KNOWN_TAGS = new ArrayList<>();
    // Attribute namespace ownership
    private static final Set<String> ANDROID_ATTRS = new HashSet<>();
    private static final Set<String> APP_ATTRS = new HashSet<>();
    private static final Set<String> TOOLS_ATTRS = new HashSet<>();
    private static final Set<String> UNPREFIXED_ATTRS = new HashSet<>(Arrays.asList("style", "layout", "class", "id", "package"));
    // Attribute typos -> canonical prefixed name
    private static final Map<String, String> ATTR_TYPOS = new HashMap<>();
    // All canonical unprefixed android/app attr names for fuzzy correction
    private static final List<String> KNOWN_ATTR_BASES = new ArrayList<>();
    // Named color lookup
    private static final Map<String, String> NAMED_COLORS = new HashMap<>();

    private static final Pattern BARE_AMP_PATTERN =
            Pattern.compile("&(?!([a-zA-Z][a-zA-Z0-9]*|#\\d+|#x[0-9a-fA-F]+);)");
    private static final Pattern CONTROL_CHAR_PATTERN =
            Pattern.compile("[\u0000-\u0008\u000B\u000C\u000E-\u001F]");
    private static final Pattern MARKDOWN_FENCE_PATTERN =
            Pattern.compile("^```[a-zA-Z]*\\s*|\\s*```$");
    private static final Pattern NUMBER_ONLY_PATTERN =
            Pattern.compile("^(-?\\d+(?:\\.\\d+)?)$");
    private static final Pattern NUMBER_UNIT_TYPO_PATTERN =
            Pattern.compile("^(-?\\d+(?:\\.\\d+)?)\\s*(dps|dpi|dip|dp|sps|sp|pxs|px|pts|pt|mm|in|pxdp|dpsp)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern HEX_NO_HASH_PATTERN =
            Pattern.compile("^(?:0x)?([0-9a-fA-F]{3}|[0-9a-fA-F]{4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$");

    static {
        // Known short SDK & full AndroidX/Material tags
        KNOWN_TAGS.addAll(Arrays.asList(
                "View", "Space", "TextView", "EditText", "Button", "ImageButton", "ImageView",
                "CheckBox", "RadioButton", "RadioGroup", "Switch", "ToggleButton", "ProgressBar",
                "SeekBar", "RatingBar", "Spinner", "ListView", "GridView", "WebView", "SurfaceView",
                "TextureView", "CalendarView", "DatePicker", "TimePicker", "VideoView", "Chronometer",
                "TextClock", "SearchView", "LinearLayout", "FrameLayout", "RelativeLayout",
                "ScrollView", "HorizontalScrollView", "TableLayout", "TableRow", "GridLayout",
                "ViewSwitcher", "ViewFlipper", "Toolbar", "ViewStub", "fragment",
                "androidx.constraintlayout.widget.ConstraintLayout",
                "androidx.constraintlayout.widget.Guideline",
                "androidx.constraintlayout.widget.Barrier",
                "androidx.constraintlayout.widget.Group",
                "androidx.cardview.widget.CardView",
                "androidx.core.widget.NestedScrollView",
                "androidx.recyclerview.widget.RecyclerView",
                "androidx.coordinatorlayout.widget.CoordinatorLayout",
                "androidx.swiperefreshlayout.widget.SwipeRefreshLayout",
                "androidx.viewpager2.widget.ViewPager2",
                "androidx.drawerlayout.widget.DrawerLayout",
                "androidx.appcompat.widget.Toolbar",
                "androidx.appcompat.widget.AppCompatTextView",
                "androidx.appcompat.widget.AppCompatButton",
                "androidx.appcompat.widget.AppCompatImageView",
                "androidx.appcompat.widget.AppCompatEditText",
                "androidx.appcompat.widget.SwitchCompat",
                "com.google.android.material.card.MaterialCardView",
                "com.google.android.material.button.MaterialButton",
                "com.google.android.material.floatingactionbutton.FloatingActionButton",
                "com.google.android.material.appbar.AppBarLayout",
                "com.google.android.material.appbar.MaterialToolbar",
                "com.google.android.material.textfield.TextInputLayout",
                "com.google.android.material.textfield.TextInputEditText",
                "com.google.android.material.chip.ChipGroup",
                "com.google.android.material.chip.Chip",
                "com.google.android.material.tabs.TabLayout",
                "com.google.android.material.bottomnavigation.BottomNavigationView",
                "com.google.android.material.slider.Slider",
                "com.google.android.material.switchmaterial.SwitchMaterial",
                "com.google.android.material.textview.MaterialTextView",
                "com.google.android.material.imageview.ShapeableImageView"
        ));

        // Common tag typos, shorthand names, and accidental HTML tags
        TAG_ALIASES.put("linearlayout", "LinearLayout");
        TAG_ALIASES.put("linerlayout", "LinearLayout");
        TAG_ALIASES.put("linearlayot", "LinearLayout");
        TAG_ALIASES.put("relativelayout", "RelativeLayout");
        TAG_ALIASES.put("realtivelayout", "RelativeLayout");
        TAG_ALIASES.put("framelayout", "FrameLayout");
        TAG_ALIASES.put("framelayot", "FrameLayout");
        TAG_ALIASES.put("scrollview", "ScrollView");
        TAG_ALIASES.put("scrolview", "ScrollView");
        TAG_ALIASES.put("horizontalscrollview", "HorizontalScrollView");
        TAG_ALIASES.put("nestedscrollview", "androidx.core.widget.NestedScrollView");
        TAG_ALIASES.put("constraintlayout", "androidx.constraintlayout.widget.ConstraintLayout");
        TAG_ALIASES.put("constrainlayout", "androidx.constraintlayout.widget.ConstraintLayout");
        TAG_ALIASES.put("constraintlayot", "androidx.constraintlayout.widget.ConstraintLayout");
        TAG_ALIASES.put("guideline", "androidx.constraintlayout.widget.Guideline");
        TAG_ALIASES.put("barrier", "androidx.constraintlayout.widget.Barrier");
        TAG_ALIASES.put("cardview", "androidx.cardview.widget.CardView");
        TAG_ALIASES.put("materialcardview", "com.google.android.material.card.MaterialCardView");
        TAG_ALIASES.put("recyclerview", "androidx.recyclerview.widget.RecyclerView");
        TAG_ALIASES.put("recylerview", "androidx.recyclerview.widget.RecyclerView");
        TAG_ALIASES.put("recycleview", "androidx.recyclerview.widget.RecyclerView");
        TAG_ALIASES.put("coordinatorlayout", "androidx.coordinatorlayout.widget.CoordinatorLayout");
        TAG_ALIASES.put("swiperefreshlayout", "androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
        TAG_ALIASES.put("viewpager2", "androidx.viewpager2.widget.ViewPager2");
        TAG_ALIASES.put("drawerlayout", "androidx.drawerlayout.widget.DrawerLayout");
        TAG_ALIASES.put("materialbutton", "com.google.android.material.button.MaterialButton");
        TAG_ALIASES.put("materialbuton", "com.google.android.material.button.MaterialButton");
        TAG_ALIASES.put("fab", "com.google.android.material.floatingactionbutton.FloatingActionButton");
        TAG_ALIASES.put("floatingactionbutton", "com.google.android.material.floatingactionbutton.FloatingActionButton");
        TAG_ALIASES.put("appbarlayout", "com.google.android.material.appbar.AppBarLayout");
        TAG_ALIASES.put("materialtoolbar", "com.google.android.material.appbar.MaterialToolbar");
        TAG_ALIASES.put("textinputlayout", "com.google.android.material.textfield.TextInputLayout");
        TAG_ALIASES.put("textinputedittext", "com.google.android.material.textfield.TextInputEditText");
        TAG_ALIASES.put("chipgroup", "com.google.android.material.chip.ChipGroup");
        TAG_ALIASES.put("chip", "com.google.android.material.chip.Chip");
        TAG_ALIASES.put("tablayout", "com.google.android.material.tabs.TabLayout");
        TAG_ALIASES.put("bottomnavigationview", "com.google.android.material.bottomnavigation.BottomNavigationView");
        TAG_ALIASES.put("switchmaterial", "com.google.android.material.switchmaterial.SwitchMaterial");
        TAG_ALIASES.put("slider", "com.google.android.material.slider.Slider");
        TAG_ALIASES.put("materialtextview", "com.google.android.material.textview.MaterialTextView");
        TAG_ALIASES.put("shapeableimageview", "com.google.android.material.imageview.ShapeableImageView");
        TAG_ALIASES.put("textview", "TextView");
        TAG_ALIASES.put("textvew", "TextView");
        TAG_ALIASES.put("textveiw", "TextView");
        TAG_ALIASES.put("txtview", "TextView");
        TAG_ALIASES.put("edittext", "EditText");
        TAG_ALIASES.put("edittxt", "EditText");
        TAG_ALIASES.put("editext", "EditText");
        TAG_ALIASES.put("button", "Button");
        TAG_ALIASES.put("buton", "Button");
        TAG_ALIASES.put("btn", "Button");
        TAG_ALIASES.put("imageview", "ImageView");
        TAG_ALIASES.put("imageveiw", "ImageView");
        TAG_ALIASES.put("imagevew", "ImageView");
        TAG_ALIASES.put("imgview", "ImageView");
        TAG_ALIASES.put("imagebutton", "ImageButton");
        TAG_ALIASES.put("checkbox", "CheckBox");
        TAG_ALIASES.put("radiobutton", "RadioButton");
        TAG_ALIASES.put("radiogroup", "RadioGroup");
        TAG_ALIASES.put("switch", "Switch");
        TAG_ALIASES.put("togglebutton", "ToggleButton");
        TAG_ALIASES.put("progressbar", "ProgressBar");
        TAG_ALIASES.put("progresbar", "ProgressBar");
        TAG_ALIASES.put("seekbar", "SeekBar");
        TAG_ALIASES.put("ratingbar", "RatingBar");
        TAG_ALIASES.put("spinner", "Spinner");
        TAG_ALIASES.put("listview", "ListView");
        TAG_ALIASES.put("gridview", "GridView");
        TAG_ALIASES.put("webview", "WebView");
        TAG_ALIASES.put("space", "Space");
        TAG_ALIASES.put("view", "View");
        TAG_ALIASES.put("toolbar", "androidx.appcompat.widget.Toolbar");
        TAG_ALIASES.put("tablelayout", "TableLayout");
        TAG_ALIASES.put("tablerow", "TableRow");
        TAG_ALIASES.put("gridlayout", "GridLayout");
        // HTML tag conversions
        TAG_ALIASES.put("div", "LinearLayout");
        TAG_ALIASES.put("section", "LinearLayout");
        TAG_ALIASES.put("main", "LinearLayout");
        TAG_ALIASES.put("p", "TextView");
        TAG_ALIASES.put("span", "TextView");
        TAG_ALIASES.put("label", "TextView");
        TAG_ALIASES.put("h1", "TextView");
        TAG_ALIASES.put("h2", "TextView");
        TAG_ALIASES.put("h3", "TextView");
        TAG_ALIASES.put("input", "EditText");
        TAG_ALIASES.put("textarea", "EditText");
        TAG_ALIASES.put("img", "ImageView");
        TAG_ALIASES.put("hr", "View");

        // Known android:* attributes
        ANDROID_ATTRS.addAll(Arrays.asList(
                "id", "layout_width", "layout_height", "layout_margin", "layout_marginTop",
                "layout_marginBottom", "layout_marginLeft", "layout_marginRight", "layout_marginStart",
                "layout_marginEnd", "layout_marginHorizontal", "layout_marginVertical",
                "layout_weight", "layout_gravity", "layout_span", "layout_below", "layout_above",
                "layout_toLeftOf", "layout_toRightOf", "layout_toStartOf", "layout_toEndOf",
                "layout_alignParentTop", "layout_alignParentBottom", "layout_alignParentLeft",
                "layout_alignParentRight", "layout_alignParentStart", "layout_alignParentEnd",
                "layout_centerInParent", "layout_centerHorizontal", "layout_centerVertical",
                "layout_alignTop", "layout_alignBottom", "layout_alignStart", "layout_alignEnd",
                "padding", "paddingTop", "paddingBottom", "paddingLeft", "paddingRight",
                "paddingStart", "paddingEnd", "paddingHorizontal", "paddingVertical",
                "orientation", "gravity", "weightSum", "background", "backgroundTint",
                "visibility", "alpha", "elevation", "rotation", "scaleX", "scaleY",
                "translationX", "translationY", "minWidth", "minHeight", "enabled", "clickable",
                "focusable", "tag", "contentDescription", "text", "hint", "textColor",
                "textColorHint", "textSize", "textStyle", "textAllCaps", "textAlignment",
                "singleLine", "maxLines", "lines", "ellipsize", "inputType", "letterSpacing",
                "lineSpacingExtra", "fontFamily", "checked", "src", "scaleType", "tint",
                "max", "progress", "indeterminate", "numStars", "rating", "stepSize",
                "scrollbars", "fillViewport", "clipToPadding", "clipChildren", "name",
                "title", "subtitle", "drawableStart", "drawableEnd", "drawablePadding"
        ));

        // Known app:* attributes
        APP_ATTRS.addAll(Arrays.asList(
                "layout_constraintStart_toStartOf", "layout_constraintStart_toEndOf",
                "layout_constraintEnd_toStartOf", "layout_constraintEnd_toEndOf",
                "layout_constraintLeft_toLeftOf", "layout_constraintLeft_toRightOf",
                "layout_constraintRight_toLeftOf", "layout_constraintRight_toRightOf",
                "layout_constraintTop_toTopOf", "layout_constraintTop_toBottomOf",
                "layout_constraintBottom_toTopOf", "layout_constraintBottom_toBottomOf",
                "layout_constraintBaseline_toBaselineOf", "layout_constraintHorizontal_bias",
                "layout_constraintVertical_bias", "layout_constraintHorizontal_weight",
                "layout_constraintVertical_weight", "layout_constraintDimensionRatio",
                "layout_constraintChainStyle", "layout_constrainedWidth", "layout_constrainedHeight",
                "cardCornerRadius", "cardElevation", "cardBackgroundColor", "strokeWidth",
                "strokeColor", "cornerRadius", "backgroundTint", "srcCompat", "tint",
                "title", "subtitle", "layout_behavior", "layout_scrollFlags", "icon",
                "iconTint", "chipBackgroundColor", "boxBackgroundMode", "boxCornerRadiusTopStart",
                "boxCornerRadiusTopEnd", "boxCornerRadiusBottomStart", "boxCornerRadiusBottomEnd"
        ));

        TOOLS_ATTRS.addAll(Arrays.asList(
                "context", "text", "visibility", "src", "listitem", "itemCount", "ignore", "showIn"
        ));

        KNOWN_ATTR_BASES.addAll(ANDROID_ATTRS);
        for (String a : APP_ATTRS) {
            if (!KNOWN_ATTR_BASES.contains(a)) KNOWN_ATTR_BASES.add(a);
        }

        // Common attribute typos
        ATTR_TYPOS.put("width", "android:layout_width");
        ATTR_TYPOS.put("height", "android:layout_height");
        ATTR_TYPOS.put("widht", "android:layout_width");
        ATTR_TYPOS.put("heigth", "android:layout_height");
        ATTR_TYPOS.put("layout_widht", "android:layout_width");
        ATTR_TYPOS.put("layout_heigth", "android:layout_height");
        ATTR_TYPOS.put("layot_width", "android:layout_width");
        ATTR_TYPOS.put("layot_height", "android:layout_height");
        ATTR_TYPOS.put("oriantation", "android:orientation");
        ATTR_TYPOS.put("orentation", "android:orientation");
        ATTR_TYPOS.put("backgorund", "android:background");
        ATTR_TYPOS.put("backround", "android:background");
        ATTR_TYPOS.put("bg", "android:background");
        ATTR_TYPOS.put("textcoler", "android:textColor");
        ATTR_TYPOS.put("textcolor", "android:textColor");
        ATTR_TYPOS.put("color", "android:textColor");
        ATTR_TYPOS.put("fontsize", "android:textSize");
        ATTR_TYPOS.put("textsize", "android:textSize");
        ATTR_TYPOS.put("pading", "android:padding");
        ATTR_TYPOS.put("margn", "android:layout_margin");
        ATTR_TYPOS.put("margin", "android:layout_margin");
        ATTR_TYPOS.put("margintop", "android:layout_marginTop");
        ATTR_TYPOS.put("marginbottom", "android:layout_marginBottom");
        ATTR_TYPOS.put("marginleft", "android:layout_marginLeft");
        ATTR_TYPOS.put("marginright", "android:layout_marginRight");
        ATTR_TYPOS.put("marginstart", "android:layout_marginStart");
        ATTR_TYPOS.put("marginend", "android:layout_marginEnd");
        ATTR_TYPOS.put("gravit", "android:gravity");
        ATTR_TYPOS.put("visiblity", "android:visibility");
        ATTR_TYPOS.put("srccompact", "app:srcCompat");
        ATTR_TYPOS.put("cornerradius", "app:cornerRadius");
        ATTR_TYPOS.put("cardcornerradius", "app:cardCornerRadius");
        ATTR_TYPOS.put("cardelevation", "app:cardElevation");

        // Named CSS/common colors
        NAMED_COLORS.put("black", "#000000");
        NAMED_COLORS.put("white", "#FFFFFF");
        NAMED_COLORS.put("red", "#F44336");
        NAMED_COLORS.put("green", "#4CAF50");
        NAMED_COLORS.put("blue", "#2196F3");
        NAMED_COLORS.put("yellow", "#FFEB3B");
        NAMED_COLORS.put("orange", "#FF9800");
        NAMED_COLORS.put("purple", "#9C27B0");
        NAMED_COLORS.put("pink", "#E91E63");
        NAMED_COLORS.put("cyan", "#00BCD4");
        NAMED_COLORS.put("teal", "#009688");
        NAMED_COLORS.put("indigo", "#3F51B5");
        NAMED_COLORS.put("gray", "#9E9E9E");
        NAMED_COLORS.put("grey", "#9E9E9E");
        NAMED_COLORS.put("darkgray", "#424242");
        NAMED_COLORS.put("darkgrey", "#424242");
        NAMED_COLORS.put("lightgray", "#E0E0E0");
        NAMED_COLORS.put("lightgrey", "#E0E0E0");
        NAMED_COLORS.put("transparent", "#00000000");
    }

    private final AiPreviewAssistant aiAssistant;

    public AiXmlFixer() {
        this(null);
    }

    public AiXmlFixer(AiPreviewAssistant aiAssistant) {
        this.aiAssistant = aiAssistant;
    }

    /**
     * Repairs any broken, partial, typoed, or malformed Android layout XML string.
     * Never throws an exception.
     */
    public FixReport fix(String rawXml) {
        List<String> log = new ArrayList<>();

        if (rawXml == null || rawXml.trim().isEmpty()) {
            String fallback = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                    + "<LinearLayout xmlns:android=\"" + NS_ANDROID + "\"\n"
                    + "    android:layout_width=\"match_parent\"\n"
                    + "    android:layout_height=\"match_parent\"\n"
                    + "    android:orientation=\"vertical\" />";
            log.add("Empty input replaced with valid starter LinearLayout.");
            return new FixReport(fallback, log, true, true, null);
        }

        String original = rawXml;
        String current = rawXml;

        // Stage 1: Sanitize BOM, fences, prose, smart quotes, fullwidth chars, comments
        current = sanitizeText(current, log);

        // If completely missing '<', wrap text inside a TextView inside LinearLayout
        if (!current.contains("<")) {
            String escaped = escapeXmlText(current.trim());
            String wrapped = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                    + "<LinearLayout xmlns:android=\"" + NS_ANDROID + "\"\n"
                    + "    android:layout_width=\"match_parent\"\n"
                    + "    android:layout_height=\"wrap_content\"\n"
                    + "    android:orientation=\"vertical\"\n"
                    + "    android:padding=\"16dp\">\n\n"
                    + "    <TextView\n"
                    + "        android:layout_width=\"match_parent\"\n"
                    + "        android:layout_height=\"wrap_content\"\n"
                    + "        android:text=\"" + escaped + "\" />\n"
                    + "</LinearLayout>";
            log.add("Plain text had no XML tags; wrapped content inside a TextView.");
            return new FixReport(wrapped, log, true, true, null);
        }

        // Stages 2-5: Parse into repaired AST, fix tags/attrs/values/namespaces/tree, pretty print
        String lastError = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            List<XmlNode> roots = parseAndRepairTokens(current, log, attempt == 0);
            if (roots.isEmpty()) {
                lastError = "No XML elements could be recovered.";
                break;
            }

            XmlNode singleRoot = ensureSingleRoot(roots, log);
            fixTreeRules(singleRoot, log);
            ensureNamespaces(singleRoot, log);

            StringBuilder out = new StringBuilder();
            out.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
            writeNode(singleRoot, 0, out, true);
            current = out.toString().trim();

            lastError = validateXml(current);
            if (lastError == null) {
                break;
            }
        }

        // Stage 6: Optional AI escalation if local repair still left a syntax error
        if (lastError != null && aiAssistant != null) {
            try {
                String aiFixed = aiAssistant.repairBrokenXml(current, lastError);
                if (aiFixed != null && !aiFixed.trim().isEmpty()) {
                    String aiSanitized = sanitizeText(aiFixed, log);
                    if (validateXml(aiSanitized) == null) {
                        current = aiSanitized;
                        lastError = null;
                        log.add("Applied external AI repair fallback for remaining error.");
                    }
                }
            } catch (Throwable ignored) {
                // Keep fixer 100% exception-free
            }
        }

        boolean modified = !normalizeLineEndings(original).trim().equals(current.trim());
        return new FixReport(current, log, modified, lastError == null, lastError);
    }

    /**
     * Quick check whether an XML string parses cleanly with XmlPullParser.
     */
    public static String validateXml(String xml) {
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader(xml));
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                event = parser.next();
            }
            return null;
        } catch (Throwable t) {
            return t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
        }
    }

    // ===================== Stage 1: Sanitization =====================

    private String sanitizeText(String input, List<String> log) {
        String s = normalizeLineEndings(input);

        // Strip UTF-8 BOM
        if (s.startsWith("\uFEFF")) {
            s = s.substring(1);
            log.add("Removed UTF-8 BOM header.");
        }

        // Strip illegal control chars
        String noCtrl = CONTROL_CHAR_PATTERN.matcher(s).replaceAll("");
        if (!noCtrl.equals(s)) {
            s = noCtrl;
            log.add("Removed illegal XML control characters.");
        }

        // Strip markdown code fences (```xml ... ```)
        String trimmed = s.trim();
        if (trimmed.startsWith("```")) {
            trimmed = MARKDOWN_FENCE_PATTERN.matcher(trimmed).replaceAll("").trim();
            s = trimmed;
            log.add("Removed Markdown code fences (```xml).");
        }

        // Replace smart quotes and full-width symbols
        String normalizedChars = s
                .replace('\u201C', '"').replace('\u201D', '"')
                .replace('\u2018', '\'').replace('\u2019', '\'')
                .replace('\uFF1C', '<').replace('\uFF1E', '>')
                .replace('\uFF1D', '=').replace('\uFF0F', '/')
                .replace('\uFF1A', ':').replace('\u00A0', ' ');
        if (!normalizedChars.equals(s)) {
            s = normalizedChars;
            log.add("Replaced smart/Unicode quotes or symbols with standard ASCII.");
        }

        // Strip stray prose before first '<' and after last '>'
        int firstLt = s.indexOf('<');
        int lastGt = s.lastIndexOf('>');
        if (firstLt > 0) {
            String prefix = s.substring(0, firstLt).trim();
            if (!prefix.isEmpty()) {
                log.add("Stripped leading non-XML text before first '<'.");
            }
            s = s.substring(firstLt);
            lastGt = s.lastIndexOf('>');
        }
        if (lastGt >= 0 && lastGt < s.length() - 1) {
            String suffix = s.substring(lastGt + 1).trim();
            if (!suffix.isEmpty()) {
                log.add("Stripped trailing non-XML text after last '>'.");
                s = s.substring(0, lastGt + 1);
            }
        }

        // Remove XML processing instructions (we will emit a clean one at the top)
        if (s.contains("<?xml")) {
            s = s.replaceAll("<\\?xml[^>]*\\?>", "");
            s = s.replaceAll("<\\?xml[^<\n]*", "");
            log.add("Normalized XML declaration header.");
        }

        // Remove/repair XML comments containing illegal '--' or unclosed '<!--'
        s = repairComments(s, log);

        // Fix spaces right after '<' or '</'
        String fixedTagSpace = s.replaceAll("<\\s+/", "</").replaceAll("<\\s+([A-Za-z_])", "<$1");
        if (!fixedTagSpace.equals(s)) {
            s = fixedTagSpace;
            log.add("Removed illegal whitespace after '<' or '</'.");
        }

        // Fix typoed android/app/tools namespace URIs
        String fixedNs = s
                .replaceAll("http://schema\\.android\\.com/apk/res/android[a-zA-Z]*", NS_ANDROID)
                .replaceAll("http://schemas\\.android\\.com/apk/res/android[a-zA-Z]+", NS_ANDROID)
                .replaceAll("http://schemas\\.android\\.com/apk/res-auto[a-zA-Z]+", NS_APP)
                .replaceAll("http://schemas\\.android\\.com/tools[a-zA-Z]+", NS_TOOLS);
        if (!fixedNs.equals(s)) {
            s = fixedNs;
            log.add("Fixed misspelled Android XML namespace URI.");
        }

        return s;
    }

    private String repairComments(String s, List<String> log) {
        StringBuilder out = new StringBuilder();
        int idx = 0;
        boolean changed = false;
        while (idx < s.length()) {
            int start = s.indexOf("<!--", idx);
            if (start < 0) {
                out.append(s.substring(idx));
                break;
            }
            out.append(s, idx, start);
            int end = s.indexOf("-->", start + 4);
            if (end < 0) {
                changed = true;
                break; // Drop unclosed comment
            }
            String body = s.substring(start + 4, end);
            if (body.contains("--")) {
                body = body.replaceAll("-{2,}", "-");
                changed = true;
            }
            // Strip comments from repaired output so they never break structure
            changed = true;
            idx = end + 3;
        }
        if (changed) {
            log.add("Removed or sanitized malformed XML comments.");
        }
        return out.toString();
    }

    // ===================== Stages 2-4: Tokenize & Repair =====================

    private static class XmlNode {
        String tag;
        final LinkedHashMap<String, String> attrs = new LinkedHashMap<>();
        final List<XmlNode> children = new ArrayList<>();
        String text = "";

        XmlNode(String tag) {
            this.tag = tag;
        }
    }

    private List<XmlNode> parseAndRepairTokens(String xml, List<String> log, boolean emitLogs) {
        List<XmlNode> roots = new ArrayList<>();
        Deque<XmlNode> stack = new ArrayDeque<>();

        int i = 0;
        int n = xml.length();
        while (i < n) {
            int lt = xml.indexOf('<', i);
            if (lt < 0) {
                appendText(xml.substring(i), stack);
                break;
            }
            if (lt > i) {
                appendText(xml.substring(i, lt), stack);
            }

            // Ignore stray text outside tags in layout XML (keeps preview clean)
            i = lt;
            if (i + 1 >= n) break;

            char next = xml.charAt(i + 1);
            if (next == '!' || next == '?') {
                int gt = xml.indexOf('>', i + 2);
                i = (gt >= 0) ? gt + 1 : n;
                continue;
            }

            // Read tag token up to matching '>' (or before next '<' if '>' was forgotten!)
            int tokenEnd = findTagEnd(xml, i + 1);
            boolean missingGt = tokenEnd < n && xml.charAt(tokenEnd) == '<';
            if (missingGt && emitLogs) {
                log.add("Inserted missing '>' before next tag.");
            }
            String inside = xml.substring(i + 1, Math.min(tokenEnd, n)).trim();
            i = (tokenEnd < n && xml.charAt(tokenEnd) == '>') ? tokenEnd + 1 : tokenEnd;

            if (inside.isEmpty()) continue;

            // Closing tag: </Tag>
            if (inside.startsWith("/")) {
                String rawClose = inside.substring(1).replace("/", "").trim();
                if (rawClose.isEmpty()) continue;
                String fixedClose = fixTagName(rawClose, log, false);

                if (stack.isEmpty()) {
                    if (emitLogs) log.add("Dropped orphan closing tag </" + rawClose + ">.");
                    continue;
                }

                if (stack.peek().tag.equals(fixedClose)) {
                    stack.pop();
                } else {
                    // Check if it matches an ancestor higher up on the stack
                    boolean foundAncestor = false;
                    for (XmlNode anc : stack) {
                        if (anc.tag.equals(fixedClose)) {
                            foundAncestor = true;
                            break;
                        }
                    }
                    if (foundAncestor) {
                        while (!stack.isEmpty() && !stack.peek().tag.equals(fixedClose)) {
                            XmlNode autoClosed = stack.pop();
                            if (emitLogs) log.add("Auto-closed unclosed tag <" + autoClosed.tag + ">.");
                        }
                        if (!stack.isEmpty()) stack.pop();
                    } else {
                        // Mismatched closer -> assume user mistyped the closing tag for the current top
                        XmlNode top = stack.peek();
                        if (emitLogs) log.add("Corrected mismatched closing tag </" + rawClose + "> to </" + top.tag + ">.");
                        stack.pop();
                    }
                }
                continue;
            }

            // Detect self-closing ending (including typos like '//>' or '/ >')
            boolean selfClosing = false;
            if (inside.endsWith("/")) {
                selfClosing = true;
                while (inside.endsWith("/")) {
                    inside = inside.substring(0, inside.length() - 1).trim();
                }
            }

            // Split tag name and attribute section
            int wsIdx = firstWhitespaceIndex(inside);
            String rawTagName = (wsIdx >= 0) ? inside.substring(0, wsIdx) : inside;
            String attrStr = (wsIdx >= 0) ? inside.substring(wsIdx + 1).trim() : "";

            // Clean illegal characters in tag name
            rawTagName = rawTagName.replaceAll("[^A-Za-z0-9._$:-]", "");
            if (rawTagName.isEmpty()) continue;

            String fixedTagName = fixTagName(rawTagName, log, emitLogs);
            XmlNode node = new XmlNode(fixedTagName);

            parseAndRepairAttributes(node, attrStr, log, emitLogs);

            // Inject required layout_width / layout_height on View nodes
            ensureRequiredLayoutSize(node, log, emitLogs);

            // Attach to parent or roots
            if (stack.isEmpty()) {
                roots.add(node);
            } else {
                stack.peek().children.add(node);
            }

            if (!selfClosing && !VOID_SELF_CLOSE_TAGS.contains(fixedTagName) && !NON_VIEW_TAGS.contains(fixedTagName)) {
                stack.push(node);
            } else if (!selfClosing && VOID_SELF_CLOSE_TAGS.contains(fixedTagName) && !hasExplicitCloserAhead(xml, i, rawTagName)) {
                // Treat void widget missing '/' as self-closing so it won't swallow siblings
                if (emitLogs) log.add("Converted unclosed widget <" + fixedTagName + "> to self-closing.");
            } else if (!selfClosing) {
                stack.push(node);
            }
        }

        // Auto-close any remaining open tags at EOF
        while (!stack.isEmpty()) {
            XmlNode unclosed = stack.pop();
            if (emitLogs) log.add("Auto-closed unclosed tag <" + unclosed.tag + "> at end of file.");
        }

        return roots;
    }

    private void appendText(String rawText, Deque<XmlNode> stack) {
        if (rawText == null || rawText.isEmpty() || stack.isEmpty()) return;
        String text = rawText.trim();
        if (text.isEmpty()) return;
        XmlNode current = stack.peek();
        if (current == null) return;
        if (current.text.isEmpty()) {
            current.text = text;
        } else {
            current.text += "\n" + text;
        }
    }

    private int findTagEnd(String s, int start) {
        boolean inDouble = false;
        boolean inSingle = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && !inSingle) {
                inDouble = !inDouble;
            } else if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
            } else if (c == '>' && !inDouble && !inSingle) {
                return i;
            } else if (c == '<' && !inDouble && !inSingle) {
                return i; // Forgot '>' before next tag
            } else if (c == '<' && (inDouble || inSingle) && i > start && s.charAt(i - 1) == '\n') {
                return i; // Unclosed quote ran into next line's tag
            }
        }
        return s.length();
    }

    private boolean hasExplicitCloserAhead(String xml, int fromIndex, String rawTag) {
        return xml.toLowerCase(Locale.ROOT).indexOf("</" + rawTag.toLowerCase(Locale.ROOT), fromIndex) >= 0;
    }

    private void parseAndRepairAttributes(XmlNode node, String attrStr, List<String> log, boolean emitLogs) {
        int i = 0;
        int n = attrStr.length();
        while (i < n) {
            while (i < n && (Character.isWhitespace(attrStr.charAt(i))
                    || attrStr.charAt(i) == ','
                    || attrStr.charAt(i) == ';')) {
                i++;
            }
            if (i >= n) break;

            // Read attribute name
            int nameStart = i;
            while (i < n && !Character.isWhitespace(attrStr.charAt(i))
                    && attrStr.charAt(i) != '='
                    && attrStr.charAt(i) != ','
                    && attrStr.charAt(i) != ';') {
                i++;
            }
            String rawName = attrStr.substring(nameStart, i).trim();
            if (rawName.isEmpty() || "/".equals(rawName)) break;

            // Skip whitespace before '='
            while (i < n && Character.isWhitespace(attrStr.charAt(i))) i++;

            String rawValue;
            if (i < n && attrStr.charAt(i) == '=') {
                i++; // consume '='
                while (i < n && Character.isWhitespace(attrStr.charAt(i))) i++;
                if (i < n && (attrStr.charAt(i) == '"' || attrStr.charAt(i) == '\'')) {
                    char quote = attrStr.charAt(i++);
                    if (quote == '\'' && emitLogs) {
                        log.add("Converted single-quoted attribute '" + rawName + "' to double quotes.");
                    }
                    StringBuilder vb = new StringBuilder();
                    while (i < n) {
                        char c = attrStr.charAt(i);
                        if (c == quote) {
                            i++;
                            break;
                        }
                        // Recover from mismatched quote at end of line or before next attribute
                        if ((c == '"' || c == '\'') && (i + 1 >= n || Character.isWhitespace(attrStr.charAt(i + 1)))) {
                            if (emitLogs) log.add("Fixed mismatched quote on attribute '" + rawName + "'.");
                            i++;
                            break;
                        }
                        if (c == '\n' && i + 1 < n && attrStr.substring(i + 1).trim().matches("^[a-zA-Z]+:.*")) {
                            if (emitLogs) log.add("Closed missing quote on attribute '" + rawName + "'.");
                            break;
                        }
                        vb.append(c);
                        i++;
                    }
                    rawValue = vb.toString();
                } else {
                    // Unquoted value!
                    int valStart = i;
                    while (i < n && !Character.isWhitespace(attrStr.charAt(i))
                            && attrStr.charAt(i) != ','
                            && attrStr.charAt(i) != ';') {
                        i++;
                    }
                    rawValue = attrStr.substring(valStart, i);
                    if (emitLogs) log.add("Added missing quotes for attribute '" + rawName + "'.");
                }
            } else if (i < n && (attrStr.charAt(i) == '"' || attrStr.charAt(i) == '\'')) {
                // Missing '=' before quoted value
                char quote = attrStr.charAt(i++);
                int endQ = attrStr.indexOf(quote, i);
                if (endQ >= 0) {
                    rawValue = attrStr.substring(i, endQ);
                    i = endQ + 1;
                } else {
                    rawValue = attrStr.substring(i);
                    i = n;
                }
                if (emitLogs) log.add("Inserted missing '=' for attribute '" + rawName + "'.");
            } else {
                // Attribute with no value at all -> skip cleanly
                if (emitLogs) log.add("Removed incomplete attribute '" + rawName + "' with no value.");
                continue;
            }

            // Preserve xmlns declarations as-is
            if (rawName.startsWith("xmlns:")) {
                node.attrs.put(rawName, rawValue.trim());
                continue;
            }

            String fixedName = fixAttributeName(rawName, log, emitLogs);
            String fixedValue = fixAttributeValue(fixedName, rawValue, log, emitLogs);

            if (node.attrs.containsKey(fixedName) && emitLogs) {
                log.add("Removed duplicate attribute '" + fixedName + "' on <" + node.tag + ">.");
            }
            node.attrs.put(fixedName, fixedValue);
        }
    }

    private String fixTagName(String rawTag, List<String> log, boolean emitLogs) {
        if (KNOWN_TAGS.contains(rawTag) || NON_VIEW_TAGS.contains(rawTag)) {
            return rawTag;
        }

        String lower = rawTag.toLowerCase(Locale.ROOT);
        if (TAG_ALIASES.containsKey(lower)) {
            String corrected = TAG_ALIASES.get(lower);
            if (emitLogs && !corrected.equals(rawTag)) {
                log.add("Fixed tag name <" + rawTag + "> -> <" + corrected + ">.");
            }
            return corrected;
        }

        // Only fuzzy-match simple (non-package) tag names to preserve custom classes
        if (!rawTag.contains(".")) {
            String best = findClosestMatch(rawTag, KNOWN_TAGS, 2, true);
            if (best != null && !best.equals(rawTag)) {
                if (emitLogs) {
                    log.add("Fuzzy-corrected tag typo <" + rawTag + "> -> <" + best + ">.");
                }
                return best;
            }
        }

        return rawTag;
    }

    private String fixAttributeName(String rawName, List<String> log, boolean emitLogs) {
        String clean = rawName.replaceAll("[^A-Za-z0-9_:]", "");
        if (clean.isEmpty()) return rawName;

        // Normalize duplicated colons like android::text
        clean = clean.replaceAll(":{2,}", ":");

        String prefix = "";
        String base = clean;
        int colon = clean.indexOf(':');
        if (colon >= 0) {
            prefix = clean.substring(0, colon);
            base = clean.substring(colon + 1);
        }

        String baseLower = base.toLowerCase(Locale.ROOT);

        // Unprefixed special attributes
        if (UNPREFIXED_ATTRS.contains(baseLower) && prefix.isEmpty()) {
            return baseLower;
        }

        // Known typo dictionary
        if (ATTR_TYPOS.containsKey(baseLower)) {
            String mapped = ATTR_TYPOS.get(baseLower);
            if (emitLogs && !mapped.equals(clean)) {
                log.add("Fixed attribute typo '" + rawName + "' -> '" + mapped + "'.");
            }
            return mapped;
        }

        // Fuzzy-match base attribute name if unknown
        if (!ANDROID_ATTRS.contains(base) && !APP_ATTRS.contains(base) && !TOOLS_ATTRS.contains(base)) {
            String closest = findClosestMatch(base, KNOWN_ATTR_BASES, 2, false);
            if (closest != null) {
                if (emitLogs) {
                    log.add("Fuzzy-corrected attribute '" + base + "' -> '" + closest + "'.");
                }
                base = closest;
            }
        }

        // Correct missing or wrong namespace prefix
        if ("tools".equals(prefix)) {
            return "tools:" + base;
        }
        if (APP_ATTRS.contains(base) && !ANDROID_ATTRS.contains(base)) {
            if (!"app".equals(prefix) && emitLogs) {
                log.add("Corrected namespace prefix for '" + base + "' to 'app:" + base + "'.");
            }
            return "app:" + base;
        }
        if (ANDROID_ATTRS.contains(base)) {
            if (!"android".equals(prefix) && emitLogs) {
                log.add("Corrected namespace prefix for '" + base + "' to 'android:" + base + "'.");
            }
            return "android:" + base;
        }

        return prefix.isEmpty() ? base : prefix + ":" + base;
    }

    private String fixAttributeValue(String attrName, String rawValue, List<String> log, boolean emitLogs) {
        String val = rawValue.trim();

        // Escape bare '&' and '<' inside attribute values
        String escaped = BARE_AMP_PATTERN.matcher(val).replaceAll("&amp;");
        escaped = escaped.replace("<", "&lt;");
        if (!escaped.equals(val)) {
            val = escaped;
            if (emitLogs) log.add("Escaped special XML characters in '" + attrName + "'.");
        }

        // Layout width/height aliases
        if ("android:layout_width".equals(attrName) || "android:layout_height".equals(attrName)) {
            String lower = val.toLowerCase(Locale.ROOT).replace("-", "").replace("_", "");
            if ("matchparent".equals(lower) || "fillparent".equals(lower) || "fill".equals(lower) || "full".equals(lower)) {
                if (emitLogs && !"match_parent".equals(val)) log.add("Normalized " + attrName + "='" + val + "' -> 'match_parent'.");
                return "match_parent";
            }
            if ("wrapcontent".equals(lower) || "wrap".equals(lower) || "auto".equals(lower)) {
                if (emitLogs && !"wrap_content".equals(val)) log.add("Normalized " + attrName + "='" + val + "' -> 'wrap_content'.");
                return "wrap_content";
            }
            return normalizeDimen(attrName, val, "dp", log, emitLogs);
        }

        // Dimensions (padding, margin, elevation, cornerRadius, minWidth, minHeight)
        if (attrName.contains("padding") || attrName.contains("margin")
                || attrName.contains("elevation") || attrName.contains("Radius")
                || attrName.contains("strokeWidth") || attrName.contains("minWidth")
                || attrName.contains("minHeight")) {
            return normalizeDimen(attrName, val, "dp", log, emitLogs);
        }

        // Text size -> sp
        if ("android:textSize".equals(attrName)) {
            return normalizeDimen(attrName, val, "sp", log, emitLogs);
        }

        // Colors
        if (attrName.toLowerCase(Locale.ROOT).contains("color")
                || attrName.endsWith(":tint")
                || "android:background".equals(attrName)) {
            if (!val.startsWith("@") && !val.startsWith("?")) {
                String fixedColor = normalizeColor(val);
                if (fixedColor != null && !fixedColor.equals(val)) {
                    if (emitLogs) log.add("Fixed color value on " + attrName + ": '" + val + "' -> '" + fixedColor + "'.");
                    return fixedColor;
                }
            }
        }

        // Orientation
        if ("android:orientation".equals(attrName)) {
            String lower = val.toLowerCase(Locale.ROOT);
            if (lower.startsWith("v") || "col".equals(lower) || "column".equals(lower)) {
                if (emitLogs && !"vertical".equals(val)) log.add("Normalized orientation '" + val + "' -> 'vertical'.");
                return "vertical";
            }
            if (lower.startsWith("h") || "row".equals(lower)) {
                if (emitLogs && !"horizontal".equals(val)) log.add("Normalized orientation '" + val + "' -> 'horizontal'.");
                return "horizontal";
            }
        }

        // Visibility
        if ("android:visibility".equals(attrName) || "tools:visibility".equals(attrName)) {
            String lower = val.toLowerCase(Locale.ROOT);
            if ("hide".equals(lower) || "hidden".equals(lower) || "false".equals(lower)) {
                if (emitLogs) log.add("Normalized visibility '" + val + "' -> 'gone'.");
                return "gone";
            }
            if ("show".equals(lower) || "true".equals(lower)) {
                if (emitLogs) log.add("Normalized visibility '" + val + "' -> 'visible'.");
                return "visible";
            }
            if ("invis".equals(lower)) {
                return "invisible";
            }
        }

        // Gravity aliases
        if ("android:gravity".equals(attrName) || "android:layout_gravity".equals(attrName)) {
            String g = val.replace("middle", "center")
                    .replace("centerVertical", "center_vertical")
                    .replace("centerHorizontal", "center_horizontal");
            if (emitLogs && !g.equals(val)) log.add("Normalized gravity value on " + attrName + ".");
            return g;
        }

        // ConstraintLayout "parents" typo
        if (attrName.startsWith("app:layout_constraint") && "parents".equalsIgnoreCase(val)) {
            if (emitLogs) log.add("Fixed constraint target 'parents' -> 'parent'.");
            return "parent";
        }

        // Android ID sanitization
        if ("android:id".equals(attrName)) {
            String id = val.replace(" ", "_").replaceAll("[^A-Za-z0-9_@+/:-]", "");
            if (!id.startsWith("@+id/") && !id.startsWith("@id/") && !id.startsWith("@android:id/")) {
                id = "@+id/" + id.replace("@", "").replace("+", "").replace("id/", "");
                if (emitLogs) log.add("Normalized android:id '" + val + "' -> '" + id + "'.");
            }
            return id;
        }

        return val;
    }

    private String normalizeDimen(String attrName, String val, String defaultUnit, List<String> log, boolean emitLogs) {
        if (val.startsWith("@") || val.startsWith("?")) return val;
        if (NUMBER_ONLY_PATTERN.matcher(val).matches()) {
            String fixed = val + defaultUnit;
            if (emitLogs) log.add("Added missing unit '" + defaultUnit + "' on " + attrName + " (" + val + " -> " + fixed + ").");
            return fixed;
        }
        Matcher m = NUMBER_UNIT_TYPO_PATTERN.matcher(val);
        if (m.find()) {
            String num = m.group(1);
            String u = m.group(2).toLowerCase(Locale.ROOT);
            String cleanUnit;
            if (u.startsWith("sp") || "dpsp".equals(u)) cleanUnit = "sp";
            else if (u.startsWith("px")) cleanUnit = "px";
            else if (u.startsWith("pt")) cleanUnit = "pt";
            else if ("mm".equals(u) || "in".equals(u)) cleanUnit = u;
            else cleanUnit = "dp";
            String fixed = num + cleanUnit;
            if (emitLogs && !fixed.equals(val)) {
                log.add("Fixed dimension unit on " + attrName + ": '" + val + "' -> '" + fixed + "'.");
            }
            return fixed;
        }
        return val;
    }

    private String normalizeColor(String val) {
        String lower = val.toLowerCase(Locale.ROOT);
        if (NAMED_COLORS.containsKey(lower)) {
            return NAMED_COLORS.get(lower);
        }
        String stripped = val.replaceAll("^#+", "");
        if (val.startsWith("##")) {
            return "#" + stripped;
        }
        Matcher m = HEX_NO_HASH_PATTERN.matcher(stripped);
        if (m.matches()) {
            return "#" + m.group(1).toUpperCase(Locale.ROOT);
        }
        return null;
    }

    // ===================== Stage 5: Tree Rules & Formatting =====================

    private void ensureRequiredLayoutSize(XmlNode node, List<String> log, boolean emitLogs) {
        if (NON_VIEW_TAGS.contains(node.tag)) return;
        boolean isGroup = VIEW_GROUP_TAGS.contains(node.tag);
        if (!node.attrs.containsKey("android:layout_width")) {
            node.attrs.put("android:layout_width", isGroup ? "match_parent" : "wrap_content");
            if (emitLogs) log.add("Added missing android:layout_width on <" + node.tag + ">.");
        }
        if (!node.attrs.containsKey("android:layout_height")) {
            node.attrs.put("android:layout_height", "wrap_content");
            if (emitLogs) log.add("Added missing android:layout_height on <" + node.tag + ">.");
        }
    }

    private XmlNode ensureSingleRoot(List<XmlNode> roots, List<String> log) {
        if (roots.size() == 1) {
            return roots.get(0);
        }
        XmlNode wrapper = new XmlNode("LinearLayout");
        wrapper.attrs.put("android:layout_width", "match_parent");
        wrapper.attrs.put("android:layout_height", "match_parent");
        wrapper.attrs.put("android:orientation", "vertical");
        wrapper.children.addAll(roots);
        log.add("Wrapped " + roots.size() + " root elements inside a single vertical LinearLayout.");
        return wrapper;
    }

    private void fixTreeRules(XmlNode node, List<String> log) {
        // ScrollView / HorizontalScrollView / NestedScrollView can host ONLY 1 direct child
        if (SINGLE_CHILD_SCROLL_PARENTS.contains(node.tag) && node.children.size() > 1) {
            XmlNode container = new XmlNode("LinearLayout");
            container.attrs.put("android:layout_width", "match_parent");
            container.attrs.put("android:layout_height", "wrap_content");
            container.attrs.put("android:orientation", "HorizontalScrollView".equals(node.tag) ? "horizontal" : "vertical");
            container.children.addAll(node.children);
            node.children.clear();
            node.children.add(container);
            log.add("Wrapped multiple children inside <" + node.tag + "> in a single LinearLayout.");
        }
        for (XmlNode child : node.children) {
            fixTreeRules(child, log);
        }
    }

    private void ensureNamespaces(XmlNode root, List<String> log) {
        boolean usesAndroid = usesPrefix(root, "android:");
        boolean usesApp = usesPrefix(root, "app:");
        boolean usesTools = usesPrefix(root, "tools:");

        if (usesAndroid && !root.attrs.containsKey("xmlns:android")) {
            root.attrs.put("xmlns:android", NS_ANDROID);
            log.add("Injected missing xmlns:android namespace declaration on root element.");
        }
        if (usesApp && !root.attrs.containsKey("xmlns:app")) {
            root.attrs.put("xmlns:app", NS_APP);
            log.add("Injected missing xmlns:app namespace declaration on root element.");
        }
        if (usesTools && !root.attrs.containsKey("xmlns:tools")) {
            root.attrs.put("xmlns:tools", NS_TOOLS);
            log.add("Injected missing xmlns:tools namespace declaration on root element.");
        }
    }

    private boolean usesPrefix(XmlNode node, String prefix) {
        for (String key : node.attrs.keySet()) {
            if (key.startsWith(prefix)) return true;
        }
        for (XmlNode child : node.children) {
            if (usesPrefix(child, prefix)) return true;
        }
        return false;
    }

    private void writeNode(XmlNode node, int indent, StringBuilder out, boolean isRoot) {
        String pad = repeat("    ", indent);
        out.append(pad).append("<").append(node.tag);

        // Emit xmlns first on root for clean readability
        List<Map.Entry<String, String>> entries = new ArrayList<>(node.attrs.entrySet());
        if (isRoot) {
            entries.sort((a, b) -> {
                boolean ax = a.getKey().startsWith("xmlns:");
                boolean bx = b.getKey().startsWith("xmlns:");
                if (ax && !bx) return -1;
                if (!ax && bx) return 1;
                return 0;
            });
        }

        if (entries.size() == 1 && !isRoot) {
            Map.Entry<String, String> e = entries.get(0);
            out.append(" ").append(e.getKey()).append("=\"").append(escapeAttrValue(e.getValue())).append("\"");
        } else {
            for (Map.Entry<String, String> e : entries) {
                out.append("\n").append(pad).append("    ")
                        .append(e.getKey()).append("=\"").append(escapeAttrValue(e.getValue())).append("\"");
            }
        }

        if (node.children.isEmpty()) {
            if (!node.text.isEmpty()) {
                out.append(">").append(escapeXmlText(node.text))
                        .append("</").append(node.tag).append(">\n");
            } else {
                out.append(" />\n");
            }
            return;
        }

        out.append(">");
        out.append("\n\n");
        for (XmlNode child : node.children) {
            writeNode(child, indent + 1, out, false);
        }
        out.append(pad).append("</").append(node.tag).append(">\n");
    }

    // ===================== Utilities =====================

    private int firstWhitespaceIndex(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) return i;
        }
        return -1;
    }

    private String normalizeLineEndings(String s) {
        return s.replace("\r\n", "\n").replace("\r", "\n");
    }

    private String escapeAttrValue(String s) {
        return BARE_AMP_PATTERN.matcher(s).replaceAll("&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String escapeXmlText(String s) {
        return BARE_AMP_PATTERN.matcher(s).replaceAll("&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String repeat(String unit, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(unit);
        return sb.toString();
    }

    private String findClosestMatch(String input, List<String> candidates, int maxDistance, boolean matchSimpleName) {
        String target = input.toLowerCase(Locale.ROOT);
        int bestDist = maxDistance + 1;
        String bestCandidate = null;
        for (String cand : candidates) {
            String compare = (matchSimpleName && cand.contains("."))
                    ? cand.substring(cand.lastIndexOf('.') + 1)
                    : cand;
            int dist = levenshtein(target, compare.toLowerCase(Locale.ROOT));
            if (dist < bestDist) {
                bestDist = dist;
                bestCandidate = cand;
            }
        }
        return bestCandidate;
    }

    private int levenshtein(String a, String b) {
        int m = a.length();
        int n = b.length();
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        for (int j = 0; j <= n; j++) prev[j] = j;
        for (int i = 1; i <= m; i++) {
            curr[0] = i;
            for (int j = 1; j <= n; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                );
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[n];
    }
}
