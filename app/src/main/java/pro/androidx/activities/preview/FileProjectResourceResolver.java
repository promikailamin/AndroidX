package pro.androidx.activities.preview;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Picture;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.PictureDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.TypedValue;

import com.caverock.androidsvg.SVG;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Disk-based resolver for a project's {@code files/resource} directory.
 *
 * <p>It reads strings, colors, color state lists, dimens, bools, integers, styles,
 * themes, layout includes, fonts, raster drawables and Android drawable XML
 * (shape, selector, layer-list, inset, ripple, bitmap, vector, adaptive icon and
 * color drawables) without compiling the project.</p>
 */
public class FileProjectResourceResolver implements ProjectResourceResolver {

    private static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";
    private static final Pattern DIMEN_PATTERN =
            Pattern.compile("^(-?\\d+(?:\\.\\d+)?)\\s*(dp|dip|sp|px|pt|in|mm)?$");

    private final Context context;
    private final File resDir;

    private final Map<String, String> strings = new HashMap<>();
    private final Map<String, String> rawColors = new HashMap<>();
    private final Map<String, Integer> resolvedColors = new HashMap<>();
    private final Map<String, String> rawDimens = new HashMap<>();
    private final Map<String, Integer> resolvedDimens = new HashMap<>();
    private final Map<String, String> rawBools = new HashMap<>();
    private final Map<String, String> rawIntegers = new HashMap<>();
    private final Map<String, Map<String, String>> styles = new HashMap<>();
    private final Map<String, String> styleParents = new HashMap<>();
    private final Map<String, List<String>> arrays = new HashMap<>();
    private final Map<String, Typeface> fonts = new HashMap<>();
    private final Map<String, ColorStateList> colorStateLists = new HashMap<>();

    public FileProjectResourceResolver(Context context, File resDir) {
        this.context = context.getApplicationContext();
        this.resDir = resDir;
        reload();
    }

    public void reload() {
        strings.clear();
        rawColors.clear();
        resolvedColors.clear();
        rawDimens.clear();
        resolvedDimens.clear();
        rawBools.clear();
        rawIntegers.clear();
        styles.clear();
        styleParents.clear();
        arrays.clear();
        colorStateLists.clear();

        if (resDir == null || !resDir.isDirectory()) {
            return;
        }

        File[] dirs = resDir.listFiles();
        if (dirs == null) return;
        List<File> valueDirs = new ArrayList<>();
        for (File dir : dirs) {
            if (dir.isDirectory() && isDefaultValueDir(dir.getName())) {
                valueDirs.add(dir);
            }
        }
        Collections.sort(valueDirs, (a, b) -> Integer.compare(valueDirRank(a.getName()), valueDirRank(b.getName())));

        boolean night = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        for (File valuesDir : valueDirs) {
            String n = valuesDir.getName();
            if ("values-night".equals(n) && !night) continue;
            if (n.startsWith("values-v")) {
                int api = parseTrailingInt(n.substring("values-v".length()), Integer.MAX_VALUE);
                if (api > Build.VERSION.SDK_INT) continue;
            }
            File[] files = valuesDir.listFiles();
            if (files == null) continue;
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".xml")) {
                    parseValuesXml(file);
                }
            }
        }
    }

    private boolean isDefaultValueDir(String name) {
        if ("values".equals(name) || "values-night".equals(name)) return true;
        return name.startsWith("values-v") && name.substring("values-v".length()).matches("\\d+");
    }

    private int valueDirRank(String name) {
        if ("values".equals(name)) return 0;
        if ("values-night".equals(name)) return 1;
        if (name.startsWith("values-v")) {
            return 100 + parseTrailingInt(name.substring("values-v".length()), 0);
        }
        return 50;
    }

    private static int parseTrailingInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    // ---------------------------------------------------------------------
    // Values and styles
    // ---------------------------------------------------------------------

    private void parseValuesXml(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(reader);

            String currentStyle = null;
            String currentArray = null;
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    String name = parser.getAttributeValue(null, "name");
                    if (!parser.getNamespace().isEmpty()) {
                        name = parser.getAttributeValue(ANDROID_NS, "name");
                    }
                    if ("string".equals(tag)) {
                        String value = safeNextText(parser);
                        if (name != null) strings.put(name, value);
                    } else if ("color".equals(tag)) {
                        String value = safeNextText(parser);
                        if (name != null) rawColors.put(name, value);
                    } else if ("dimen".equals(tag)) {
                        String value = safeNextText(parser);
                        if (name != null) rawDimens.put(name, value);
                    } else if ("bool".equals(tag)) {
                        String value = safeNextText(parser);
                        if (name != null) rawBools.put(name, value);
                    } else if ("integer".equals(tag)) {
                        String value = safeNextText(parser);
                        if (name != null) rawIntegers.put(name, value);
                    } else if ("style".equals(tag)) {
                        currentStyle = name;
                        if (currentStyle != null) {
                            styles.computeIfAbsent(currentStyle, k -> new LinkedHashMap<>());
                            if (parser.getAttributeValue(null, "parent") != null) {
                                styleParents.put(currentStyle, parser.getAttributeValue(null, "parent"));
                            }
                        }
                    } else if ("item".equals(tag) && currentStyle != null) {
                        String itemName = parser.getAttributeValue(null, "name");
                        String value = safeNextText(parser);
                        if (itemName != null) {
                            Map<String, String> styleMap = styles.get(currentStyle);
                            if (styleMap != null) styleMap.put(itemName, value);
                        }
                    } else if ("string-array".equals(tag) || "integer-array".equals(tag)
                            || "array".equals(tag)) {
                        currentArray = name;
                        if (currentArray != null) arrays.computeIfAbsent(currentArray, k -> new ArrayList<>());
                    } else if ("item".equals(tag) && currentArray != null) {
                        String value = safeNextText(parser);
                        List<String> list = arrays.get(currentArray);
                        if (list != null) list.add(value);
                    } else if ("item".equals(tag) && name != null) {
                        // <item name="foo" type="color|dimen|bool|integer">...</item>
                        String type = parser.getAttributeValue(null, "type");
                        String value = safeNextText(parser);
                        if ("color".equals(type)) rawColors.put(name, value);
                        else if ("dimen".equals(type)) rawDimens.put(name, value);
                        else if ("bool".equals(type)) rawBools.put(name, value);
                        else if ("integer".equals(type)) rawIntegers.put(name, value);
                        else if ("string".equals(type)) strings.put(name, value);
                    }
                } else if (event == XmlPullParser.END_TAG) {
                    String tag = parser.getName();
                    if ("style".equals(tag)) currentStyle = null;
                    else if ("string-array".equals(tag) || "integer-array".equals(tag)
                            || "array".equals(tag)) currentArray = null;
                }
                event = parser.next();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public String resolveString(String name) {
        return resolveString(name, new HashSet<>());
    }

    private String resolveString(String name, Set<String> visiting) {
        if (name == null || !visiting.add(name)) return null;
        String value = strings.get(name);
        if (value == null) {
            visiting.remove(name);
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("@string/")) {
            String ref = trimmed.substring("@string/".length());
            String resolved = resolveString(ref, visiting);
            visiting.remove(name);
            return resolved != null ? resolved : value;
        }
        visiting.remove(name);
        return unescapeAndroidString(value);
    }

    private String unescapeAndroidString(String value) {
        if (value == null) return null;
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '\\' || i + 1 >= value.length()) {
                out.append(c);
                continue;
            }
            char next = value.charAt(++i);
            switch (next) {
                case 'n': out.append('\n'); break;
                case 't': out.append('\t'); break;
                case 'r': out.append('\r'); break;
                case '\'': out.append('\''); break;
                case '"': out.append('"'); break;
                case '\\': out.append('\\'); break;
                case '@': out.append('@'); break;
                case '?': out.append('?'); break;
                case 'u':
                    if (i + 4 < value.length()) {
                        try {
                            out.append((char) Integer.parseInt(value.substring(i + 1, i + 5), 16));
                            i += 4;
                        } catch (NumberFormatException e) {
                            out.append("\\u");
                        }
                    } else {
                        out.append("\\u");
                    }
                    break;
                default:
                    out.append(next);
                    break;
            }
        }
        return out.toString();
    }

    @Override
    public Integer resolveColor(String name) {
        return resolveColor(name, new HashSet<>());
    }

    private Integer resolveColor(String name, Set<String> visiting) {
        if (name == null || !visiting.add(name)) return null;
        Integer cached = resolvedColors.get(name);
        if (cached != null) {
            visiting.remove(name);
            return cached;
        }
        String raw = rawColors.get(name);
        Integer resolved = resolveColorReference(raw, visiting);
        visiting.remove(name);
        if (resolved != null) resolvedColors.put(name, resolved);
        return resolved;
    }

    private Integer resolveColorReference(String raw, Set<String> visiting) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.isEmpty() || "@null".equals(value)) return null;
        if (value.startsWith("@color/")) {
            return resolveColor(value.substring("@color/".length()), visiting);
        }
        if (value.startsWith("@android:color/")) {
            return resolveAndroidColor(value.substring("@android:color/".length()));
        }
        if (value.startsWith("?attr/") || value.startsWith("?android:attr/")
                || (value.startsWith("?") && !value.startsWith("?android:"))) {
            return resolveThemeColor(value);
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

    private Integer resolveAndroidColor(String name) {
        if (name == null) return null;
        try {
            int id = context.getResources().getIdentifier(name, "color", "android");
            if (id != 0) return context.getColor(id);
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Override
    public ColorStateList resolveColorStateList(String name) {
        if (name == null || name.isEmpty()) return null;
        ColorStateList cached = colorStateLists.get(name);
        if (cached != null) return cached;

        File colorFile = findBestResourceFile(name, "color", false);
        if (colorFile != null && colorFile.getName().endsWith(".xml")) {
            try {
                Document doc = parseXml(colorFile);
                Element root = doc.getDocumentElement();
                if (root != null && "selector".equals(root.getTagName())) {
                    List<int[]> stateList = new ArrayList<>();
                    List<Integer> colors = new ArrayList<>();
                    NodeList children = root.getChildNodes();
                    for (int i = 0; i < children.getLength(); i++) {
                        Node node = children.item(i);
                        if (node.getNodeType() != Node.ELEMENT_NODE) continue;
                        Element item = (Element) node;
                        String colorRaw = attr(item, "color");
                        if (colorRaw == null) {
                            String drawableRaw = attr(item, "drawable");
                            if (drawableRaw != null && drawableRaw.startsWith("@color/")) {
                                colorRaw = drawableRaw;
                            }
                        }
                        Integer color = resolveColorReference(colorRaw, new HashSet<>());
                        if (color == null) continue;
                        int[] stateSet = parseStates(item);
                        // StateListDrawable/ColorStateList matching is first-match; Android
                        // expects default (empty states) last, which is already typical.
                        stateList.add(stateSet);
                        colors.add(color);
                    }
                    //noinspection ToArrayCallWithZeroLengthArrayArgument
                    int[][] stateArrays = stateList.toArray(new int[0][]);
                    int[] colorArray = new int[colors.size()];
                    for (int i = 0; i < colors.size(); i++) colorArray[i] = colors.get(i);
                    if (colorArray.length > 0) {
                        ColorStateList csl = new ColorStateList(stateArrays, colorArray);
                        colorStateLists.put(name, csl);
                        return csl;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        Integer color = resolveColor(name);
        if (color != null) {
            ColorStateList csl = ColorStateList.valueOf(color);
            colorStateLists.put(name, csl);
            return csl;
        }
        return null;
    }

    @Override
    public Integer resolveDimenPx(String name) {
        return resolveDimenPx(name, new HashSet<>());
    }

    private Integer resolveDimenPx(String name, Set<String> visiting) {
        if (name == null || !visiting.add(name)) return null;
        Integer cached = resolvedDimens.get(name);
        if (cached != null) {
            visiting.remove(name);
            return cached;
        }
        String raw = rawDimens.get(name);
        Integer resolved = resolveDimenReference(raw, visiting);
        visiting.remove(name);
        if (resolved != null) resolvedDimens.put(name, resolved);
        return resolved;
    }

    private Integer resolveDimenReference(String raw, Set<String> visiting) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("@dimen/")) {
            return resolveDimenPx(trimmed.substring("@dimen/".length()), visiting);
        }
        if (trimmed.startsWith("@android:dimen/")) {
            try {
                int id = context.getResources().getIdentifier(
                        trimmed.substring("@android:dimen/".length()), "dimen", "android");
                if (id != 0) return context.getResources().getDimensionPixelSize(id);
            } catch (Throwable ignored) {
            }
            return null;
        }
        if (trimmed.startsWith("?")) return null;
        Matcher matcher = DIMEN_PATTERN.matcher(trimmed);
        if (!matcher.matches()) return null;
        float value;
        try {
            value = Float.parseFloat(matcher.group(1));
        } catch (NumberFormatException e) {
            return null;
        }
        String unitStr = matcher.group(2);
        int unit = TypedValue.COMPLEX_UNIT_DIP;
        if ("sp".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_SP;
        else if ("px".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_PX;
        else if ("pt".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_PT;
        else if ("in".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_IN;
        else if ("mm".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_MM;
        return Math.round(TypedValue.applyDimension(
                unit, value, context.getResources().getDisplayMetrics()));
    }

    @Override
    public Boolean resolveBoolean(String name) {
        if (name == null) return null;
        String raw = rawBools.get(name);
        if (raw == null) return null;
        raw = raw.trim();
        if (raw.startsWith("@bool/")) return resolveBoolean(raw.substring("@bool/".length()));
        if ("true".equalsIgnoreCase(raw)) return true;
        if ("false".equalsIgnoreCase(raw)) return false;
        return null;
    }

    @Override
    public Integer resolveInteger(String name) {
        if (name == null) return null;
        String raw = rawIntegers.get(name);
        if (raw == null) return null;
        raw = raw.trim();
        if (raw.startsWith("@integer/")) return resolveInteger(raw.substring("@integer/".length()));
        try {
            return Integer.decode(raw);
        } catch (Exception e) {
            return null;
        }
    }

    public List<String> resolveArray(String name) {
        List<String> value = arrays.get(name);
        return value != null ? new ArrayList<>(value) : Collections.emptyList();
    }

    @Override
    public Map<String, String> resolveStyleAttributes(String styleName) {
        return resolveStyleAttributes(normalizeStyleName(styleName), new HashSet<>());
    }

    private String normalizeStyleName(String styleName) {
        if (styleName == null) return null;
        String name = styleName.trim();
        if (name.startsWith("@style/")) name = name.substring("@style/".length());
        if (name.startsWith("?style/")) name = name.substring("?style/".length());
        if (name.startsWith("style/")) name = name.substring("style/".length());
        return name;
    }

    private Map<String, String> resolveStyleAttributes(String styleName, Set<String> visiting) {
        if (styleName == null || styleName.isEmpty() || !visiting.add(styleName)) {
            return Collections.emptyMap();
        }
        Map<String, String> own = styles.get(styleName);
        String parent = styleParents.get(styleName);
        if (parent == null && styleName.contains(".")) {
            // Android implicit parent: Theme.MyApp inherits from Theme.
            parent = styleName.substring(0, styleName.lastIndexOf('.'));
        }
        if (own == null && (parent == null || !styles.containsKey(normalizeStyleName(parent)))) {
            visiting.remove(styleName);
            return Collections.emptyMap();
        }

        Map<String, String> merged = new LinkedHashMap<>();
        if (parent != null && !parent.trim().isEmpty()) {
            merged.putAll(resolveStyleAttributes(normalizeStyleName(parent), visiting));
        }
        if (own != null) merged.putAll(own);
        visiting.remove(styleName);
        return merged;
    }

    @Override
    public Integer resolveThemeColor(String attrName) {
        String normalized = normalizeAttrName(attrName);
        if (normalized.isEmpty()) return null;

        boolean night = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        List<String> themeCandidates = new ArrayList<>();
        for (String styleName : styles.keySet()) {
            String parent = styleParents.get(styleName);
            boolean looksLikeTheme = styleName.startsWith("Theme")
                    || styleName.contains("Theme")
                    || (parent != null && parent.contains("Theme"));
            if (!looksLikeTheme) continue;
            String lower = styleName.toLowerCase(Locale.ROOT);
            if (night && lower.contains("light")) continue;
            if (!night && lower.contains("night") && !lower.contains("daynight")) continue;
            themeCandidates.add(styleName);
        }
        themeCandidates.sort((a, b) -> {
            int scoreA = themeScore(a, night);
            int scoreB = themeScore(b, night);
            return Integer.compare(scoreB, scoreA);
        });

        for (String themeName : themeCandidates) {
            Map<String, String> attrs = resolveStyleAttributes(themeName);
            Integer resolved = resolveThemeAttrFromMap(attrs, normalized);
            if (resolved != null) return resolved;
        }
        return null;
    }

    private int themeScore(String name, boolean night) {
        int score = 0;
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("apptheme")) score += 100;
        if (lower.contains("night") || lower.contains("dark")) score += night ? 60 : -40;
        if (lower.contains("light")) score += night ? -40 : 30;
        return score;
    }

    private Integer resolveThemeAttrFromMap(Map<String, String> attrs, String attrName) {
        String[] keys = {
                attrName,
                "android:" + attrName,
                "android:attr/" + attrName,
                "attr/" + attrName,
                "app:" + attrName
        };
        for (String key : keys) {
            String value = attrs.get(key);
            if (value != null) {
                Integer color = resolveColorReference(value, new HashSet<>());
                if (color == null) {
                    Integer ref = resolveColor(value.trim().replaceFirst("^@color/", ""), new HashSet<>());
                    if (ref != null) return ref;
                } else {
                    return color;
                }
            }
        }
        return null;
    }

    private String normalizeAttrName(String raw) {
        if (raw == null) return "";
        String name = raw.trim();
        if (name.startsWith("?")) name = name.substring(1);
        if (name.startsWith("attr/")) name = name.substring("attr/".length());
        if (name.startsWith("android:attr/")) name = name.substring("android:attr/".length());
        return name;
    }

    // ---------------------------------------------------------------------
    // Layouts and fonts
    // ---------------------------------------------------------------------

    @Override
    public String resolveLayoutXml(String name) {
        String layoutName = name;
        if (layoutName == null) return null;
        layoutName = layoutName.trim();
        if (layoutName.startsWith("@layout/")) layoutName = layoutName.substring("@layout/".length());
        if (layoutName.endsWith(".xml")) layoutName = layoutName.substring(0, layoutName.length() - 4);
        if (layoutName.isEmpty()) return null;

        File file = findBestResourceFile(layoutName, "layout", true);
        return file != null ? readFileAsUtf8(file) : null;
    }

    @Override
    public Typeface resolveFont(String name) {
        if (name == null) return null;
        String fontName = name.trim();
        if (fontName.startsWith("@font/")) fontName = fontName.substring("@font/".length());
        if (fontName.isEmpty()) return null;
        Typeface cached = fonts.get(fontName);
        if (cached != null) return cached;
        if (resDir == null) return null;

        String[] exts = {".ttf", ".otf", ".ttc"};
        // Project resources: files/resource/font(-*)/<name>.ttf
        if (resDir.listFiles() != null) {
            for (File dir : resDir.listFiles()) {
                if (!dir.isDirectory() || !dir.getName().startsWith("font")) continue;
                for (String ext : exts) {
                    File fontFile = new File(dir, fontName + ext);
                    if (fontFile.isFile()) {
                        Typeface tf = loadFontFile(fontFile, fontName);
                        if (tf != null) return tf;
                    }
                }
            }
        }
        // Project assets fallback: files/assets/fonts/<name>.ttf and files/fonts.
        File filesDir = resDir.getParentFile();
        File[] assetDirs = {
                new File(new File(filesDir, "assets"), "fonts"),
                new File(filesDir, "fonts"),
                new File(filesDir, "asset/fonts")
        };
        for (File dir : assetDirs) {
            if (dir == null || !dir.isDirectory()) continue;
            for (String ext : exts) {
                File fontFile = new File(dir, fontName + ext);
                if (fontFile.isFile()) {
                    Typeface tf = loadFontFile(fontFile, fontName);
                    if (tf != null) return tf;
                }
            }
        }
        return null;
    }

    private Typeface loadFontFile(File file, String cacheKey) {
        try {
            Typeface tf = Typeface.createFromFile(file);
            if (tf != null) fonts.put(cacheKey, tf);
            return tf;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---------------------------------------------------------------------
    // Drawables
    // ---------------------------------------------------------------------

    @Override
    public Drawable resolveDrawable(String name) {
        return resolveDrawable(name, new HashSet<>());
    }

    private Drawable resolveDrawable(String name, Set<String> visiting) {
        if (name == null) return null;
        String resName = name.trim();
        if (resName.startsWith("@drawable/")) resName = resName.substring("@drawable/".length());
        else if (resName.startsWith("@mipmap/")) resName = resName.substring("@mipmap/".length());
        else if (resName.startsWith("@android:drawable/")) {
            return resolveAndroidDrawable(resName.substring("@android:drawable/".length()));
        }
        if (resName.isEmpty()) return null;

        if (!visiting.add(resName)) return null;
        try {
            File file = findBestResourceFile(resName, "drawable", true);
            if (file == null) file = findBestResourceFile(resName, "mipmap", true);
            if (file == null) return null;
            return loadDrawableFile(file, visiting);
        } finally {
            visiting.remove(resName);
        }
    }

    private Drawable resolveAndroidDrawable(String name) {
        try {
            int id = context.getResources().getIdentifier(name, "drawable", "android");
            if (id != 0) return context.getDrawable(id);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private Drawable resolveDrawableReference(String raw, Set<String> visiting) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.isEmpty() || "@null".equals(value)) return null;
        if (value.startsWith("@drawable/")) {
            return resolveDrawable(value.substring("@drawable/".length()), visiting);
        }
        if (value.startsWith("@mipmap/")) {
            return resolveDrawable(value.substring("@mipmap/".length()), visiting);
        }
        if (value.startsWith("@android:drawable/")) {
            return resolveAndroidDrawable(value.substring("@android:drawable/".length()));
        }
        if (value.startsWith("@color/") || value.startsWith("#")
                || value.startsWith("?attr/") || value.startsWith("?android:attr/")) {
            Integer color = resolveColorReference(value, new HashSet<>());
            return color != null ? new ColorDrawable(color) : null;
        }
        if (value.startsWith("@")) return null;
        return resolveDrawable(value, visiting);
    }

    private Drawable loadDrawableFile(File file, Set<String> visiting) {
        if (file == null || !file.isFile()) return null;
        String lower = file.getName().toLowerCase(Locale.ROOT);
        if (!lower.endsWith(".xml")) {
            try {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bitmap != null) {
                    return new BitmapDrawable(context.getResources(), bitmap);
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
        try {
            Document doc = parseXml(file);
            Element root = doc.getDocumentElement();
            return buildDrawableElement(root, visiting, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Drawable buildDrawableElement(Element el, Set<String> visiting, int depth) {
        if (el == null || depth > 8) return null;
        String tag = el.getTagName();
        if (tag == null) return null;
        String localTag = tag.contains(":") ? tag.substring(tag.indexOf(':') + 1) : tag;
        switch (localTag) {
            case "shape":
                return buildShapeDrawable(el);
            case "selector":
            case "animated-selector":
                return buildStateListDrawable(el, visiting, depth);
            case "layer-list":
                return buildLayerDrawable(el, visiting, depth);
            case "ripple":
                return buildRippleDrawable(el, visiting, depth);
            case "inset":
                return buildInsetDrawable(el, visiting, depth);
            case "vector":
                return buildVectorDrawable(el);
            case "bitmap":
                return buildBitmapDrawable(el, visiting, depth);
            case "adaptive-icon": {
                Drawable bg = resolveDrawableReference(attr(el, "background"), visiting);
                Drawable fg = resolveDrawableReference(attr(el, "foreground"), visiting);
                if (bg != null && fg != null) {
                    LayerDrawable ld = new LayerDrawable(new Drawable[]{bg, fg});
                    return ld;
                }
                return fg != null ? fg : bg;
            }
            case "animated-vector":
            case "scale":
            case "rotate":
            case "clip":
            case "level-list": {
                Drawable d = resolveDrawableReference(attr(el, "drawable"), visiting);
                if (d != null) return d;
                return firstChildDrawable(el, visiting, depth + 1);
            }
            default:
                if (hasElementChildren(el)) {
                    return firstChildDrawable(el, visiting, depth + 1);
                }
                return null;
        }
    }

    private Drawable firstChildDrawable(Element parent, Set<String> visiting, int depth) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) continue;
            Element child = (Element) node;
            Drawable fromAttr = resolveDrawableReference(attr(child, "drawable"), visiting);
            if (fromAttr != null) return fromAttr;
            Drawable nested = buildDrawableElement(child, visiting, depth);
            if (nested != null) return nested;
        }
        return null;
    }

    private boolean hasElementChildren(Element parent) {
        for (int i = 0; i < parent.getChildNodes().getLength(); i++) {
            if (parent.getChildNodes().item(i).getNodeType() == Node.ELEMENT_NODE) return true;
        }
        return false;
    }

    private Drawable buildShapeDrawable(Element shapeEl) {
        GradientDrawable gd = new GradientDrawable();
        String shape = attr(shapeEl, "shape");
        if ("oval".equals(shape)) gd.setShape(GradientDrawable.OVAL);
        else if ("line".equals(shape)) gd.setShape(GradientDrawable.LINE);
        else if ("ring".equals(shape)) gd.setShape(GradientDrawable.RING);
        else gd.setShape(GradientDrawable.RECTANGLE);

        NodeList children = shapeEl.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) continue;
            Element child = (Element) node;
            String tag = child.getTagName();
            if ("solid".equals(tag)) {
                Integer color = resolveColorReference(attr(child, "color"), new HashSet<>());
                if (color != null) gd.setColor(color);
            } else if ("gradient".equals(tag)) {
                applyGradient(gd, child);
            } else if ("corners".equals(tag)) {
                String radius = attr(child, "radius");
                if (radius != null) {
                    Integer px = resolveDimenRaw(radius, new HashSet<>());
                    if (px != null) gd.setCornerRadius(px);
                }
                String tl = attr(child, "topLeftRadius");
                String tr = attr(child, "topRightRadius");
                String br = attr(child, "bottomRightRadius");
                String bl = attr(child, "bottomLeftRadius");
                if (tl != null || tr != null || br != null || bl != null) {
                    float[] radii = {
                            dimenPxOrZero(tl), dimenPxOrZero(tl),
                            dimenPxOrZero(tr), dimenPxOrZero(tr),
                            dimenPxOrZero(br), dimenPxOrZero(br),
                            dimenPxOrZero(bl), dimenPxOrZero(bl)
                    };
                    gd.setCornerRadii(radii);
                }
            } else if ("stroke".equals(tag)) {
                int width = dimenPxOrZero(attr(child, "width"));
                Integer color = resolveColorReference(attr(child, "color"), new HashSet<>());
                Integer dashWidth = resolveDimenRaw(attr(child, "dashWidth"), new HashSet<>());
                Integer dashGap = resolveDimenRaw(attr(child, "dashGap"), new HashSet<>());
                if (width > 0 && color != null) {
                    if (dashWidth != null && dashWidth > 0 && dashGap != null) {
                        gd.setStroke(width, color, dashWidth, dashGap);
                    } else {
                        gd.setStroke(width, color);
                    }
                }
            }
        }
        return gd;
    }

    private void applyGradient(GradientDrawable gd, Element gradient) {
        String type = attr(gradient, "type");
        Integer start = resolveColorReference(attr(gradient, "startColor"), new HashSet<>());
        Integer center = resolveColorReference(attr(gradient, "centerColor"), new HashSet<>());
        Integer end = resolveColorReference(attr(gradient, "endColor"), new HashSet<>());
        int[] colors;
        if (start != null && center != null && end != null) {
            colors = new int[]{start, center, end};
        } else if (start != null && end != null) {
            colors = new int[]{start, end};
        } else if (start != null) {
            colors = new int[]{start, start};
        } else if (end != null) {
            colors = new int[]{end, end};
        } else {
            return;
        }

        GradientDrawable.Orientation orientation = gradientOrientation(attr(gradient, "angle"));
        if ("radial".equals(type)) {
            gd.setGradientType(GradientDrawable.RADIAL_GRADIENT);
            gd.setColors(colors);
            Integer radius = resolveDimenRaw(attr(gradient, "gradientRadius"), new HashSet<>());
            if (radius != null && radius > 0) gd.setGradientRadius(radius);
            String cx = attr(gradient, "centerX");
            String cy = attr(gradient, "centerY");
            if (cx != null || cy != null) {
                float fcx = cx != null && cx.contains(".") ? parseFloat(cx) : 0.5f;
                float fcy = cy != null && cy.contains(".") ? parseFloat(cy) : 0.5f;
                if (cx != null && cx.endsWith("%")) fcx = parseFloat(cx.replace("%", "")) / 100f;
                if (cy != null && cy.endsWith("%")) fcy = parseFloat(cy.replace("%", "")) / 100f;
                gd.setGradientCenter(fcx, fcy);
            }
        } else if ("sweep".equals(type)) {
            gd.setGradientType(GradientDrawable.SWEEP_GRADIENT);
            gd.setColors(colors);
        } else {
            gd.setGradientType(GradientDrawable.LINEAR_GRADIENT);
            gd.setOrientation(orientation);
            gd.setColors(colors);
        }
    }

    private float parseFloat(String raw) {
        try {
            return Float.parseFloat(raw.trim());
        } catch (Exception e) {
            return 0.5f;
        }
    }

    private GradientDrawable.Orientation gradientOrientation(String angleRaw) {
        int angle = 0;
        if (angleRaw != null) {
            try {
                angle = ((int) Float.parseFloat(angleRaw.trim()) % 360 + 360) % 360;
            } catch (Exception ignored) {
            }
        }
        if (angle < 45 || angle >= 315) return GradientDrawable.Orientation.LEFT_RIGHT;
        if (angle < 135) return GradientDrawable.Orientation.BOTTOM_TOP;
        if (angle < 225) return GradientDrawable.Orientation.RIGHT_LEFT;
        return GradientDrawable.Orientation.TOP_BOTTOM;
    }

    private Drawable buildStateListDrawable(Element selector, Set<String> visiting, int depth) {
        StateListDrawable states = new StateListDrawable();
        NodeList children = selector.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) continue;
            Element item = (Element) node;
            Drawable d = resolveItemDrawable(item, visiting, depth + 1);
            if (d == null) continue;
            int[] stateSet = parseStates(item);
            states.addState(stateSet, d);
        }
        return states;
    }

    private Drawable resolveItemDrawable(Element item, Set<String> visiting, int depth) {
        String drawableRaw = attr(item, "drawable");
        if (drawableRaw != null) {
            Drawable d = resolveDrawableReference(drawableRaw, visiting);
            if (d != null) return d;
        }
        String colorRaw = attr(item, "color");
        if (colorRaw != null) {
            Integer color = resolveColorReference(colorRaw, new HashSet<>());
            if (color != null) return new ColorDrawable(color);
        }
        if (hasElementChildren(item)) {
            return firstChildDrawable(item, visiting, depth);
        }
        return null;
    }

    private int[] parseStates(Element item) {
        List<Integer> states = new ArrayList<>();
        addState(states, item, "state_pressed", android.R.attr.state_pressed);
        addState(states, item, "state_selected", android.R.attr.state_selected);
        addState(states, item, "state_focused", android.R.attr.state_focused);
        addState(states, item, "state_enabled", android.R.attr.state_enabled);
        addState(states, item, "state_checked", android.R.attr.state_checked);
        addState(states, item, "state_activated", android.R.attr.state_activated);
        addState(states, item, "state_hovered", android.R.attr.state_hovered);
        addState(states, item, "state_window_focused", android.R.attr.state_window_focused);
        addState(states, item, "state_drag_can_accept", android.R.attr.state_drag_can_accept);
        addState(states, item, "state_first", android.R.attr.state_first);
        addState(states, item, "state_middle", android.R.attr.state_middle);
        addState(states, item, "state_last", android.R.attr.state_last);
        addState(states, item, "state_single", android.R.attr.state_single);
        int[] result = new int[states.size()];
        for (int i = 0; i < states.size(); i++) result[i] = states.get(i);
        return result;
    }

    private void addState(List<Integer> states, Element item, String attrName, int stateId) {
        String value = attr(item, attrName);
        if (value == null) return;
        states.add("true".equalsIgnoreCase(value.trim()) ? stateId : -stateId);
    }

    private Drawable buildLayerDrawable(Element layerList, Set<String> visiting, int depth) {
        List<Drawable> layers = new ArrayList<>();
        List<Element> items = new ArrayList<>();
        NodeList children = layerList.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) continue;
            Element item = (Element) node;
            Drawable d = resolveItemDrawable(item, visiting, depth + 1);
            if (d == null) d = new ColorDrawable(Color.TRANSPARENT);
            layers.add(d);
            items.add(item);
        }
        if (layers.isEmpty()) return null;
        LayerDrawable ld = new LayerDrawable(layers.toArray(new Drawable[0]));
        for (int i = 0; i < items.size(); i++) {
            Element item = items.get(i);
            int left = dimenPxOrZero(attr(item, "left"));
            int top = dimenPxOrZero(attr(item, "top"));
            int right = dimenPxOrZero(attr(item, "right"));
            int bottom = dimenPxOrZero(attr(item, "bottom"));
            if (left != 0 || top != 0 || right != 0 || bottom != 0) {
                ld.setLayerInset(i, left, top, right, bottom);
            }
        }
        return ld;
    }

    private Drawable buildRippleDrawable(Element ripple, Set<String> visiting, int depth) {
        Drawable content = resolveDrawableReference(attr(ripple, "drawable"), visiting);
        if (content == null) content = firstChildDrawable(ripple, visiting, depth + 1);
        if (content == null) {
            Integer color = resolveColorReference(attr(ripple, "color"), new HashSet<>());
            if (color != null) content = new ColorDrawable(color);
        }
        return content != null ? content : new ColorDrawable(Color.TRANSPARENT);
    }

    private Drawable buildInsetDrawable(Element inset, Set<String> visiting, int depth) {
        Drawable d = resolveDrawableReference(attr(inset, "drawable"), visiting);
        if (d == null) d = firstChildDrawable(inset, visiting, depth + 1);
        if (d == null) return null;
        int left = dimenPxOrZero(attr(inset, "insetLeft"));
        int top = dimenPxOrZero(attr(inset, "insetTop"));
        int right = dimenPxOrZero(attr(inset, "insetRight"));
        int bottom = dimenPxOrZero(attr(inset, "insetBottom"));
        if (left == 0 && top == 0 && right == 0 && bottom == 0) {
            Integer all = resolveDimenRaw(attr(inset, "inset"), new HashSet<>());
            if (all != null) left = top = right = bottom = all;
        }
        return new InsetDrawable(d, left, top, right, bottom);
    }

    private Drawable buildBitmapDrawable(Element bitmap, Set<String> visiting, int depth) {
        Drawable d = resolveDrawableReference(attr(bitmap, "src"), visiting);
        if (d != null) return d;
        String src = attr(bitmap, "src");
        if (src != null && !src.startsWith("@") && !src.startsWith("#")) {
            File f = new File(resDir, src);
            if (f.isFile()) {
                try {
                    Bitmap b = BitmapFactory.decodeFile(f.getAbsolutePath());
                    if (b != null) return new BitmapDrawable(context.getResources(), b);
                } catch (Throwable ignored) {
                }
            }
        }
        return firstChildDrawable(bitmap, visiting, depth + 1);
    }

    private Drawable buildVectorDrawable(Element vector) {
        try {
            int widthPx = Math.max(1, dimenPxOrZero(attr(vector, "width")));
            int heightPx = Math.max(1, dimenPxOrZero(attr(vector, "height")));
            String viewportW = attr(vector, "viewportWidth");
            String viewportH = attr(vector, "viewportHeight");
            if (viewportW == null || viewportW.isEmpty()) viewportW = "24";
            if (viewportH == null || viewportH.isEmpty()) viewportH = "24";
            Integer tint = resolveColorReference(attr(vector, "tint"), new HashSet<>());

            StringBuilder svg = new StringBuilder();
            svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"")
                    .append(widthPx).append("px\" height=\"").append(heightPx)
                    .append("px\" viewBox=\"0 0 ").append(viewportW).append(' ')
                    .append(viewportH).append("\">\n");
            appendVectorChildren(vector, svg, tint, "");
            svg.append("</svg>");

            SVG parsed = SVG.getFromString(svg.toString());
            Picture picture = parsed.renderToPicture();
            if (picture == null) return null;
            return new PictureDrawable(picture);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void appendVectorChildren(Element parent, StringBuilder svg, Integer tint, String parentTransform) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) continue;
            Element el = (Element) node;
            String tag = el.getTagName();
            if ("group".equals(tag)) {
                String transform = groupTransform(el);
                String combined = parentTransform.isEmpty() ? transform
                        : (parentTransform + " " + transform).trim();
                appendVectorChildren(el, svg, tint, combined);
            } else if ("path".equals(tag)) {
                String pathData = attr(el, "pathData");
                if (pathData == null || pathData.isEmpty()) continue;
                svg.append("<path d=\"").append(escapeXml(pathData)).append("\" ");

                String fill = attr(el, "fillColor");
                Integer fillColor = tint != null ? tint : resolveVectorColor(fill);
                if (fillColor != null) {
                    svg.append("fill=\"").append(rgbHex(fillColor)).append("\" ");
                    float alpha = colorAlpha(fillColor);
                    String fillAlpha = attr(el, "fillAlpha");
                    if (fillAlpha != null) {
                        try { alpha *= Float.parseFloat(fillAlpha); } catch (Exception ignored) {
                        }
                    }
                    if (alpha < 0.999f) svg.append("fill-opacity=\"").append(alpha).append("\" ");
                } else {
                    svg.append("fill=\"none\" ");
                }

                Integer stroke = resolveVectorColor(attr(el, "strokeColor"));
                if (tint != null && stroke != null) stroke = tint;
                if (stroke != null) {
                    svg.append("stroke=\"").append(rgbHex(stroke)).append("\" ");
                    float alpha = colorAlpha(stroke);
                    String strokeAlpha = attr(el, "strokeAlpha");
                    if (strokeAlpha != null) {
                        try { alpha *= Float.parseFloat(strokeAlpha); } catch (Exception ignored) {
                        }
                    }
                    if (alpha < 0.999f) svg.append("stroke-opacity=\"").append(alpha).append("\" ");
                }
                String strokeWidth = attr(el, "strokeWidth");
                if (strokeWidth != null && !strokeWidth.isEmpty()) {
                    svg.append("stroke-width=\"").append(numericOnly(strokeWidth)).append("\" ");
                }
                String lineCap = attr(el, "strokeLineCap");
                if (lineCap != null) svg.append("stroke-linecap=\"").append(lineCap.toLowerCase(Locale.ROOT)).append("\" ");
                String lineJoin = attr(el, "strokeLineJoin");
                if (lineJoin != null) svg.append("stroke-linejoin=\"").append(lineJoin.toLowerCase(Locale.ROOT)).append("\" ");
                if (!parentTransform.isEmpty()) {
                    svg.append("transform=\"").append(escapeXml(parentTransform)).append("\" ");
                }
                svg.append("/>\n");
            }
        }
    }

    private String groupTransform(Element group) {
        StringBuilder t = new StringBuilder();
        float tx = parseDpFloat(attr(group, "translateX"));
        float ty = parseDpFloat(attr(group, "translateY"));
        if (tx != 0 || ty != 0) t.append("translate(").append(tx).append(' ').append(ty).append(") ");
        float sx = parseUnitFloat(attr(group, "scaleX"), 1f);
        float sy = parseUnitFloat(attr(group, "scaleY"), 1f);
        if (sx != 1f || sy != 1f) t.append("scale(").append(sx).append(' ').append(sy).append(") ");
        float rotation = parseUnitFloat(attr(group, "rotation"), 0f);
        if (rotation != 0f) {
            float px = parseDpFloat(attr(group, "pivotX"));
            float py = parseDpFloat(attr(group, "pivotY"));
            t.append("rotate(").append(rotation).append(' ').append(px).append(' ').append(py).append(") ");
        }
        return t.toString().trim();
    }

    private float parseDpFloat(String raw) {
        if (raw == null || raw.isEmpty()) return 0f;
        return dimenPxOrZero(raw);
    }

    private float parseUnitFloat(String raw, float fallback) {
        if (raw == null || raw.isEmpty()) return fallback;
        try {
            return Float.parseFloat(raw.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private Integer resolveVectorColor(String raw) {
        if (raw == null || raw.isEmpty() || "none".equals(raw)) return null;
        return resolveColorReference(raw, new HashSet<>());
    }

    private String rgbHex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private float colorAlpha(int color) {
        return Color.alpha(color) / 255f;
    }

    private String numericOnly(String value) {
        return value.replaceAll("[^0-9.\\-]", "");
    }

    private String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private Integer resolveDimenRaw(String raw, Set<String> visiting) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.isEmpty()) return null;
        if (value.startsWith("@dimen/")) {
            return resolveDimenPx(value.substring("@dimen/".length()), visiting);
        }
        return resolveDimenReference(value, visiting);
    }

    private int dimenPxOrZero(String raw) {
        Integer px = resolveDimenRaw(raw, new HashSet<>());
        return px != null ? px : 0;
    }

    private String attr(Element el, String name) {
        if (el == null) return null;
        if (el.hasAttributeNS(ANDROID_NS, name)) {
            return el.getAttributeNS(ANDROID_NS, name);
        }
        if (el.hasAttribute("android:" + name)) {
            return el.getAttribute("android:" + name);
        }
        if (el.hasAttribute(name)) {
            return el.getAttribute(name);
        }
        return null;
    }

    private Document parseXml(File file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        } catch (Throwable ignored) {
        }
        return factory.newDocumentBuilder().parse(file);
    }

    private File findBestResourceFile(String name, String type, boolean allowDensityVariant) {
        if (resDir == null || name == null || name.isEmpty()) return null;
        File[] dirs = resDir.listFiles();
        if (dirs == null) return null;

        String[] extensions;
        if ("drawable".equals(type) || "mipmap".equals(type) || "color".equals(type)) {
            extensions = new String[]{".xml", ".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp", ".9.png"};
        } else if ("layout".equals(type)) {
            extensions = new String[]{".xml"};
        } else {
            extensions = new String[]{".xml", ""};
        }

        List<File> candidates = new ArrayList<>();
        String typePrefix = type + "-";
        float deviceDensity = context.getResources().getDisplayMetrics().densityDpi;
        for (File dir : dirs) {
            if (!dir.isDirectory()) continue;
            String dirName = dir.getName();
            if (!dirName.equals(type) && !dirName.startsWith(typePrefix)) continue;
            if (dirName.startsWith("layout") && !dirName.equals("layout") && !"layout".equals(type)) continue;
            for (String ext : extensions) {
                File file = new File(dir, name + ext);
                if (file.isFile()) {
                    candidates.add(file);
                    break;
                }
            }
        }
        if (candidates.isEmpty()) return null;

        candidates.sort((a, b) -> {
            int sa = resourceDirScore(a.getParentFile().getName(), type, deviceDensity);
            int sb = resourceDirScore(b.getParentFile().getName(), type, deviceDensity);
            if (sa != sb) return Integer.compare(sa, sb);
            // Prefer XML over raster for drawables if same score, except mipmap bitmaps.
            boolean axml = a.getName().endsWith(".xml");
            boolean bxml = b.getName().endsWith(".xml");
            if (axml != bxml) return axml ? -1 : 1;
            return a.getName().compareTo(b.getName());
        });
        return candidates.get(0);
    }

    private int resourceDirScore(String dirName, String type, float deviceDensity) {
        if (dirName.equals(type)) return 10000;
        int best = 20000;
        String[] parts = dirName.substring(type.length()).split("-");
        for (String part : parts) {
            int density = densityOf(part);
            if (density < 0) continue;
            int score;
            if (density == 0) {
                score = 5000; // anydpi/nodpi
            } else {
                score = Math.abs((int) (density - deviceDensity));
            }
            best = Math.min(best, score);
        }
        return best;
    }

    private int densityOf(String qualifier) {
        switch (qualifier.toLowerCase(Locale.ROOT)) {
            case "ldpi": return 120;
            case "mdpi": return 160;
            case "tvdpi": return 213;
            case "hdpi": return 240;
            case "xhdpi": return 320;
            case "xxhdpi": return 480;
            case "xxxhdpi": return 640;
            case "nodpi":
            case "anydpi": return 0;
            default: return -1;
        }
    }

    private String safeNextText(XmlPullParser parser) {
        try {
            return parser.nextText();
        } catch (Throwable t) {
            return "";
        }
    }

    private String readFileAsUtf8(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = fis.read(buf)) != -1) out.write(buf, 0, len);
            return out.toString(StandardCharsets.UTF_8.name());
        } catch (Throwable t) {
            return null;
        }
    }
}
