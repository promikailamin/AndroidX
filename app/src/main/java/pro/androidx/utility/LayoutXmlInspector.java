package pro.androidx.utility;

import com.besome.sketch.beans.ViewBean;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import pro.androidx.beans.ViewBeans;

/**
 * Lightweight, context-free parser for layout XML files. It is used to keep generated Java code
 * in sync with the physical layout selected by a {@code setContentView} block, including views
 * such as Toolbar/AppBarLayout/CoordinatorLayout whose ids may differ from the defaults.
 */
public final class LayoutXmlInspector {

    private static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";
    private static final String APP_NS = "http://schemas.android.com/apk/res-auto";
    private static final String TOOLS_NS = "http://schemas.android.com/tools";

    private LayoutXmlInspector() {
    }

    public static final class Element {
        public final String tag;
        public final String simpleName;
        public final String id;
        public final boolean hasId;
        public final boolean isRoot;
        public final String parentId;
        public final Map<String, String> attributes;

        Element(String tag, String id, boolean hasId, boolean isRoot, String parentId,
                Map<String, String> attributes) {
            this.tag = tag;
            this.simpleName = getSimpleName(tag);
            this.id = id;
            this.hasId = hasId;
            this.isRoot = isRoot;
            this.parentId = parentId;
            this.attributes = attributes;
        }

        public String getAttribute(String rawName) {
            return attributes.get(rawName);
        }
    }

    public static final class Result {
        public final ArrayList<Element> elements;

        Result(ArrayList<Element> elements) {
            this.elements = elements;
        }

        /**
         * Finds the first element whose tag simple name matches one of the supplied names,
         * regardless of whether it has an id.
         */
        public Element findFirstBySimpleName(String... simpleNames) {
            for (Element element : elements) {
                for (String simpleName : simpleNames) {
                    if (simpleName.equals(element.simpleName)) {
                        return element;
                    }
                }
            }
            return null;
        }

        public Element findFirstWithIdBySimpleName(String... simpleNames) {
            for (Element element : elements) {
                if (!element.hasId || element.id == null || element.id.isEmpty()) {
                    continue;
                }
                for (String simpleName : simpleNames) {
                    if (simpleName.equals(element.simpleName)) {
                        return element;
                    }
                }
            }
            return null;
        }

        public Element findFirstById(String id) {
            if (id == null) {
                return null;
            }
            for (Element element : elements) {
                if (element.hasId && id.equals(element.id)) {
                    return element;
                }
            }
            return null;
        }

        /**
         * Finds an element with the given default id, or otherwise the first element with an
         * explicit id whose tag simple name matches one of the supplied names.
         */
        public Element findSpecial(String defaultId, String... simpleNames) {
            Element byId = findFirstById(defaultId);
            if (byId != null) {
                return byId;
            }
            return findFirstWithIdBySimpleName(simpleNames);
        }

        public ArrayList<ViewBean> toViewBeans() {
            ArrayList<ViewBean> beans = new ArrayList<>();
            Set<String> usedIds = new HashSet<>();
            for (Element element : elements) {
                if (element.hasId && element.id != null) {
                    usedIds.add(element.id);
                }
            }
            int index = 0;
            for (Element element : elements) {
                boolean explicitId = element.hasId && element.id != null && !element.id.isEmpty();
                // The root is only represented as a view when it explicitly carries an id.
                // This keeps generated fields in sync with launcher container ids such as
                // _coordinator/_drawer without adding fields for ordinary root containers.
                if (element.isRoot && !explicitId) {
                    continue;
                }
                boolean isInclude = "include".equals(element.simpleName);
                int type = getViewTypeByTag(element.simpleName);
                String beanId;
                if (isInclude) {
                    String layout = element.getAttribute("layout");
                    String layoutName = normalizeLayoutReference(layout);
                    if (layoutName != null && !layoutName.isEmpty()) {
                        beanId = layoutName;
                    } else if (explicitId) {
                        beanId = element.id;
                    } else {
                        beanId = generateInternalId(type, element.simpleName, usedIds);
                        usedIds.add(beanId);
                    }
                } else if (explicitId) {
                    beanId = element.id;
                } else {
                    beanId = generateInternalId(type, element.simpleName, usedIds);
                    usedIds.add(beanId);
                }

                ViewBean bean = new ViewBean(beanId, type);
                bean.convert = element.simpleName;
                if (!element.tag.equals(element.simpleName)) {
                    bean.convert = element.tag;
                }
                // Includes are never emitted as Java fields/initializers by the code generator.
                bean.hasId = explicitId && !isInclude;
                bean.parent = element.parentId != null && !element.parentId.isEmpty()
                        ? element.parentId : "root";
                bean.index = index++;

                String listItem = element.getAttribute("tools:listitem");
                if (listItem != null) {
                    String layoutName = normalizeLayoutReference(listItem);
                    if (layoutName != null && !layoutName.isEmpty()) {
                        bean.customView = layoutName;
                    }
                }
                bean.inject = toInjectAttributes(element.attributes);
                beans.add(bean);
            }
            return beans;
        }
    }

    public static Result parse(String xml) throws Exception {
        if (xml == null || xml.trim().isEmpty()) {
            return new Result(new ArrayList<>());
        }
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        XmlPullParser parser = factory.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
        parser.setInput(new StringReader(xml));

        ArrayList<Element> elements = new ArrayList<>();
        Stack<Element> stack = new Stack<>();
        boolean rootSeen = false;

        int eventType = parser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                String tag = parser.getName();
                Map<String, String> attributes = new LinkedHashMap<>();
                String idValue = null;
                for (int i = 0; i < parser.getAttributeCount(); i++) {
                    String attrName = parser.getAttributeName(i);
                    String attrNamespace = parser.getAttributeNamespace(i);
                    String attrValue = parser.getAttributeValue(i);
                    if (attrName == null || attrName.startsWith("xmlns")) {
                        continue;
                    }
                    String key = qualifyAttributeName(attrName, attrNamespace);
                    attributes.put(key, attrValue);
                    if ("android:id".equals(key) || "id".equals(key)) {
                        idValue = normalizeId(attrValue);
                    }
                }

                if ("view".equals(tag)) {
                    String customClass = attributes.get("class");
                    if (customClass != null && !customClass.trim().isEmpty()) {
                        tag = customClass.trim();
                    }
                }

                boolean isRoot = !rootSeen;
                rootSeen = true;
                Element parent = stack.isEmpty() ? null : stack.peek();
                String parentId = parent != null ? parent.id : null;
                Element element = new Element(tag, idValue, idValue != null && !idValue.isEmpty(),
                        isRoot, parentId, attributes);
                elements.add(element);
                stack.push(element);
            } else if (eventType == XmlPullParser.END_TAG) {
                if (!stack.isEmpty()) {
                    stack.pop();
                }
            }
            eventType = parser.next();
        }
        return new Result(elements);
    }

    /**
     * Parses the physical layout file for the project. Returns {@code null} when the layout
     * file does not exist or cannot be parsed, so callers can fall back to the project model.
     */
    public static Result parseLayout(String scId, String xmlName) {
        String xml = ProjectLayoutSync.readLayoutIfExists(scId, xmlName);
        if (xml == null) {
            return null;
        }
        try {
            return parse(xml);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String qualifyAttributeName(String attrName, String namespace) {
        if (namespace == null || namespace.isEmpty()) {
            return attrName;
        }
        if (ANDROID_NS.equals(namespace)) {
            return "android:" + attrName;
        }
        if (APP_NS.equals(namespace)) {
            return "app:" + attrName;
        }
        if (TOOLS_NS.equals(namespace)) {
            return "tools:" + attrName;
        }
        return attrName;
    }

    public static String normalizeId(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }
        int slash = value.lastIndexOf('/');
        if (slash >= 0) {
            value = value.substring(slash + 1);
        } else if (value.startsWith("@") || value.startsWith("?")) {
            return null;
        }
        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    public static String normalizeLayoutReference(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }
        if (value.startsWith("@layout/")) {
            value = value.substring("@layout/".length());
        } else if (value.startsWith("@")) {
            return null;
        }
        if (value.endsWith(".xml")) {
            value = value.substring(0, value.length() - ".xml".length());
        }
        return value.trim();
    }

    public static String getSimpleName(String tag) {
        if (tag == null) {
            return "";
        }
        int dot = tag.lastIndexOf('.');
        int colon = tag.lastIndexOf(':');
        int index = Math.max(dot, colon);
        if (index >= 0 && index + 1 < tag.length()) {
            return tag.substring(index + 1);
        }
        return tag;
    }

    private static String generateInternalId(int type, String simpleName, Set<String> usedIds) {
        String base;
        try {
            base = ViewBean.getViewTypeName(type);
        } catch (Exception ignored) {
            base = null;
        }
        if (base == null || base.isEmpty()) {
            base = simpleName;
        }
        base = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "");
        if (base.isEmpty()) {
            base = "view";
        }
        int count = 1;
        String id = base + count;
        while (usedIds.contains(id)) {
            count++;
            id = base + count;
        }
        return id;
    }

    private static String toInjectAttributes(Map<String, String> attributes) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : attributes.entrySet()) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(entry.getKey())
                    .append("=\"")
                    .append(escapeAttributeValue(entry.getValue()))
                    .append('"');
        }
        return builder.toString();
    }

    private static String escapeAttributeValue(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static int getViewTypeByTag(String simpleName) {
        if (simpleName == null) {
            return ViewBean.VIEW_TYPE_LAYOUT_LINEAR;
        }
        switch (simpleName) {
            case "HorizontalScrollView":
                return ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW;
            case "MaterialCardView":
            case "CardView":
                return ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW;
            case "TextInputEditText":
                return ViewBean.VIEW_TYPE_WIDGET_EDITTEXT;
            case "NestedScrollView":
                return ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW;
            case "ImageButton":
                return ViewBean.VIEW_TYPE_WIDGET_IMAGEVIEW;
            case "MaterialSwitch":
                return ViewBean.VIEW_TYPE_WIDGET_SWITCH;
            case "FloatingActionButton":
            case "ExtendedFloatingActionButton":
                return ViewBean.VIEW_TYPE_WIDGET_FAB;
            case "MaterialButton":
                return ViewBeans.VIEW_TYPE_WIDGET_MATERIALBUTTON;
            default:
                return ViewBean.getViewTypeByTypeName(simpleName);
        }
    }
}
