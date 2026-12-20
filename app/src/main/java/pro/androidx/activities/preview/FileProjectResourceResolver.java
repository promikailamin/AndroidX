package pro.androidx.activities.preview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Disk-based ProjectResourceResolver that parses a project's res/ directory:
 * - values/strings.xml, colors.xml, dimens.xml, styles.xml
 * - layout/*.xml
 * - drawable/*.xml (shape drawables), *.png, *.jpg, *.webp
 */
public class FileProjectResourceResolver implements ProjectResourceResolver {

    private static final Pattern DIMEN_PATTERN =
            Pattern.compile("^(-?\\d+(?:\\.\\d+)?)\\s*(dp|dip|sp|px|pt|in|mm)?$");

    private final Context context;
    private final File resDir;

    private final Map<String, String> strings = new HashMap<>();
    private final Map<String, Integer> colors = new HashMap<>();
    private final Map<String, Integer> dimensPx = new HashMap<>();
    private final Map<String, Map<String, String>> styles = new HashMap<>();
    private final Map<String, String> styleParents = new HashMap<>();

    public FileProjectResourceResolver(Context context, File resDir) {
        this.context = context.getApplicationContext();
        this.resDir = resDir;
        reload();
    }

    public void reload() {
        strings.clear();
        colors.clear();
        dimensPx.clear();
        styles.clear();
        styleParents.clear();

        if (resDir == null || !resDir.exists() || !resDir.isDirectory()) {
            return;
        }

        File valuesDir = new File(resDir, "values");
        if (valuesDir.exists() && valuesDir.isDirectory()) {
            File[] files = valuesDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile() && f.getName().endsWith(".xml")) {
                        parseValuesXml(f);
                    }
                }
            }
        }
    }

    @Override
    public String resolveString(String name) {
        return strings.get(name);
    }

    @Override
    public Integer resolveColor(String name) {
        return colors.get(name);
    }

    @Override
    public Integer resolveDimenPx(String name) {
        return dimensPx.get(name);
    }

    @Override
    public Map<String, String> resolveStyleAttributes(String styleName) {
        Map<String, String> resolved = collectStyleAttributes(
                styleName, new java.util.HashSet<>());
        return resolved.isEmpty() ? Collections.emptyMap() : resolved;
    }

    private Map<String, String> collectStyleAttributes(String styleName,
                                                       java.util.Set<String> visiting) {
        if (styleName == null) return Collections.emptyMap();
        Map<String, String> own = styles.get(styleName);
        String parent = styleParents.get(styleName);
        if (own == null && parent == null) return Collections.emptyMap();
        if (!visiting.add(styleName)) return Collections.emptyMap();

        Map<String, String> merged = new LinkedHashMap<>();
        if (parent != null && !parent.isEmpty()) {
            // Style parents such as "Theme.Material3.Dark" are external, ignore missing ones.
            merged.putAll(collectStyleAttributes(parent, visiting));
        }
        if (own != null) merged.putAll(own);
        visiting.remove(styleName);
        return merged;
    }

    @Override
    public String resolveLayoutXml(String name) {
        String layoutXml = findLayoutXml(new File(resDir, "layout"), name);
        if (layoutXml != null) return layoutXml;
        File[] dirs = resDir.listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                if (dir.isDirectory() && dir.getName().startsWith("layout-")) {
                    layoutXml = findLayoutXml(dir, name);
                    if (layoutXml != null) return layoutXml;
                }
            }
        }
        return null;
    }

    private String findLayoutXml(File layoutDir, String name) {
        if (layoutDir == null || !layoutDir.isDirectory()) return null;
        File layoutFile = new File(layoutDir, name + ".xml");
        if (!layoutFile.exists() || !layoutFile.isFile()) return null;
        return readFileAsUtf8(layoutFile);
    }

    @Override
    public Drawable resolveDrawable(String name) {
        Drawable drawable = findDrawable(new File(resDir, "drawable"), name);
        if (drawable != null) return drawable;
        drawable = findDrawable(new File(resDir, "mipmap"), name);
        if (drawable != null) return drawable;
        File[] dirs = resDir.listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                if (dir.isDirectory()
                        && (dir.getName().startsWith("drawable-")
                        || dir.getName().startsWith("mipmap-"))) {
                    drawable = findDrawable(dir, name);
                    if (drawable != null) return drawable;
                }
            }
        }
        return null;
    }

    private Drawable findDrawable(File drawableDir, String name) {
        if (drawableDir == null || !drawableDir.isDirectory()) return null;

        String[] exts = {".png", ".jpg", ".jpeg", ".webp"};
        for (String ext : exts) {
            File img = new File(drawableDir, name + ext);
            if (img.exists() && img.isFile()) {
                Bitmap bitmap = BitmapFactory.decodeFile(img.getAbsolutePath());
                if (bitmap != null) {
                    return new BitmapDrawable(context.getResources(), bitmap);
                }
            }
        }

        File xmlDrawable = new File(drawableDir, name + ".xml");
        if (xmlDrawable.exists() && xmlDrawable.isFile()) {
            return parseShapeDrawable(xmlDrawable);
        }

        return null;
    }

    private void parseValuesXml(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(reader);

            String currentStyle = null;
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    if ("string".equals(tag)) {
                        String name = parser.getAttributeValue(null, "name");
                        String value = safeNextText(parser);
                        if (name != null) strings.put(name, value);
                    } else if ("color".equals(tag)) {
                        String name = parser.getAttributeValue(null, "name");
                        String value = safeNextText(parser);
                        Integer parsed = parseColor(value);
                        if (name != null && parsed != null) colors.put(name, parsed);
                    } else if ("dimen".equals(tag)) {
                        String name = parser.getAttributeValue(null, "name");
                        String value = safeNextText(parser);
                        if (name != null) dimensPx.put(name, parseDimenPx(value));
                    } else if ("style".equals(tag)) {
                        currentStyle = parser.getAttributeValue(null, "name");
                        if (currentStyle != null) {
                            if (!styles.containsKey(currentStyle)) {
                                styles.put(currentStyle, new LinkedHashMap<>());
                            }
                            String parent = parser.getAttributeValue(null, "parent");
                            if (parent != null && !parent.trim().isEmpty()) {
                                styleParents.put(currentStyle, parent.trim());
                            }
                        }
                    } else if ("item".equals(tag) && currentStyle != null) {
                        String itemName = parser.getAttributeValue(null, "name");
                        String value = safeNextText(parser);
                        if (itemName != null) {
                            Map<String, String> styleMap = styles.get(currentStyle);
                            if (styleMap != null) styleMap.put(itemName, value);
                        }
                    }
                } else if (event == XmlPullParser.END_TAG && "style".equals(parser.getName())) {
                    currentStyle = null;
                }
                event = parser.next();
            }
        } catch (Throwable ignored) {
        }
    }

    private Drawable parseShapeDrawable(File xmlFile) {
        try (FileInputStream fis = new FileInputStream(xmlFile);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(reader);

            GradientDrawable gd = new GradientDrawable();
            boolean isShape = false;
            int strokeWidth = 0;
            int strokeColor = Color.TRANSPARENT;

            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    if ("shape".equals(tag)) {
                        isShape = true;
                        String shape = attr(parser, "shape");
                        if ("oval".equals(shape)) gd.setShape(GradientDrawable.OVAL);
                        else if ("line".equals(shape)) gd.setShape(GradientDrawable.LINE);
                        else if ("ring".equals(shape)) gd.setShape(GradientDrawable.RING);
                        else gd.setShape(GradientDrawable.RECTANGLE);
                    } else if ("solid".equals(tag)) {
                        Integer c = parseColor(attr(parser, "color"));
                        if (c != null) gd.setColor(c);
                    } else if ("corners".equals(tag)) {
                        String r = attr(parser, "radius");
                        if (r != null) gd.setCornerRadius(parseDimenPx(r));
                    } else if ("stroke".equals(tag)) {
                        String w = attr(parser, "width");
                        if (w != null) strokeWidth = parseDimenPx(w);
                        Integer c = parseColor(attr(parser, "color"));
                        if (c != null) strokeColor = c;
                    }
                }
                event = parser.next();
            }

            if (isShape) {
                if (strokeWidth > 0) gd.setStroke(strokeWidth, strokeColor);
                return gd;
            }
            return new ColorDrawable(Color.TRANSPARENT);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private String attr(XmlPullParser parser, String name) {
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            if (name.equals(parser.getAttributeName(i))) return parser.getAttributeValue(i);
        }
        return null;
    }

    private String safeNextText(XmlPullParser parser) {
        try {
            return parser.nextText();
        } catch (Throwable t) {
            return "";
        }
    }

    private Integer parseColor(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.startsWith("@color/")) return colors.get(value.substring("@color/".length()));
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

    private int parseDimenPx(String raw) {
        if (raw == null) return 0;
        String trimmed = raw.trim();
        if (trimmed.startsWith("@dimen/")) {
            Integer v = dimensPx.get(trimmed.substring("@dimen/".length()));
            return v != null ? v : 0;
        }
        Matcher matcher = DIMEN_PATTERN.matcher(trimmed);
        if (!matcher.find()) return 0;
        float value;
        try {
            value = Float.parseFloat(matcher.group(1));
        } catch (NumberFormatException e) {
            return 0;
        }
        String unitStr = matcher.group(2);
        int unit = TypedValue.COMPLEX_UNIT_DIP;
        if ("sp".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_SP;
        else if ("px".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_PX;
        else if ("pt".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_PT;
        else if ("in".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_IN;
        else if ("mm".equals(unitStr)) unit = TypedValue.COMPLEX_UNIT_MM;
        return Math.round(TypedValue.applyDimension(unit, value, context.getResources().getDisplayMetrics()));
    }

    private String readFileAsUtf8(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = fis.read(buf)) != -1) out.write(buf, 0, len);
            return out.toString(StandardCharsets.UTF_8.name());
        } catch (Throwable t) {
            return null;
        }
    }
}
