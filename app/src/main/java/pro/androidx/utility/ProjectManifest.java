package pro.androidx.utility;

import com.besome.sketch.beans.ProjectFileBean;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.StringReader;

/**
 * Manages the project's plain-text {@code AndroidManifest.xml} source file stored under
 * {@code files/AndroidManifest.xml}.
 */
public final class ProjectManifest {
    public static final String FILE_NAME = "AndroidManifest.xml";
    public static final String DEFAULT_LAUNCHER_ACTIVITY = "MainActivity";
    private static final String ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android";

    private ProjectManifest() {
    }

    public static File getManifestFile(String scId) {
        if (scId == null || scId.isEmpty()) {
            return null;
        }
        return new File(new FilePathUtil().getPathAndroidManifest(scId));
    }

    public static boolean exists(String scId) {
        File file = getManifestFile(scId);
        return file != null && file.isFile();
    }

    /**
     * Returns the stored manifest XML, or {@code null} when the file is missing or empty.
     * Unlike {@link FileUtil#readFile(String)} this never creates an empty file.
     */
    public static String readIfExists(String scId) {
        File file = getManifestFile(scId);
        if (file == null || !file.isFile() || file.length() == 0) {
            return null;
        }
        String content = FileUtil.readFile(file.getAbsolutePath());
        return content == null || content.trim().isEmpty() ? null : content;
    }

    public static void write(String scId, String content) {
        if (scId == null || scId.isEmpty() || content == null) {
            return;
        }
        File file = getManifestFile(scId);
        if (file == null) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        FileUtil.writeFile(file.getAbsolutePath(), content);
    }

    /**
     * @return The launcher activity class name declared in the stored manifest
     * (e.g. {@code "MainActivity"}), or an empty string when none is declared.
     */
    public static String getLauncherActivity(String scId) {
        String manifest = readIfExists(scId);
        if (manifest == null) {
            return "";
        }
        return findLauncherActivity(manifest);
    }

    /**
     * Same as {@link #getLauncherActivity(String)}, except projects that don't have a stored
     * manifest yet fall back to the default launcher activity ({@link #DEFAULT_LAUNCHER_ACTIVITY}).
     */
    public static String getLauncherActivityOrDefault(String scId) {
        if (!exists(scId)) {
            return DEFAULT_LAUNCHER_ACTIVITY;
        }
        return getLauncherActivity(scId);
    }

    public static boolean hasLauncherActivity(String scId) {
        return !getLauncherActivityOrDefault(scId).isEmpty();
    }

    /**
     * Resolves a launcher value to the activity class name (e.g. "MainActivity").
     * Accepts activity names, leading-dot/full class names and the legacy lower-case
     * file-name form (e.g. "main" -> "MainActivity").
     */
    public static String normalizeLauncherActivity(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            return "";
        }
        if (normalized.contains(" ")) {
            return DEFAULT_LAUNCHER_ACTIVITY;
        }
        if (normalized.startsWith(".")) {
            normalized = normalized.substring(1);
        }
        if (normalized.contains(".")) {
            normalized = normalized.substring(normalized.lastIndexOf('.') + 1);
        }
        if (normalized.isEmpty()) {
            return DEFAULT_LAUNCHER_ACTIVITY;
        }
        if (!normalized.endsWith("Activity")) {
            normalized = ProjectFileBean.getActivityName(normalized);
        }
        return normalized;
    }

    public static String findLauncherActivity(String manifest) {
        if (manifest == null || manifest.trim().isEmpty()) {
            return "";
        }
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(false);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader(manifest));

            String componentName = null;
            boolean inIntentFilter = false;
            boolean hasMainAction = false;
            boolean hasLauncherCategory = false;

            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    if (("activity".equals(tag) || "activity-alias".equals(tag))
                            && !inIntentFilter) {
                        componentName = getAndroidName(parser);
                        hasMainAction = false;
                        hasLauncherCategory = false;
                    } else if ("intent-filter".equals(tag)) {
                        inIntentFilter = true;
                        hasMainAction = false;
                        hasLauncherCategory = false;
                    } else if (inIntentFilter && "action".equals(tag)) {
                        if ("android.intent.action.MAIN".equals(getAndroidName(parser))) {
                            hasMainAction = true;
                        }
                    } else if (inIntentFilter && "category".equals(tag)) {
                        if ("android.intent.category.LAUNCHER".equals(getAndroidName(parser))) {
                            hasLauncherCategory = true;
                        }
                    }
                } else if (event == XmlPullParser.END_TAG) {
                    String tag = parser.getName();
                    if ("intent-filter".equals(tag)) {
                        if (inIntentFilter && hasMainAction && hasLauncherCategory
                                && componentName != null) {
                            String normalized = normalizeLauncherActivity(componentName);
                            if (!normalized.isEmpty()) {
                                return normalized;
                            }
                        }
                        inIntentFilter = false;
                        hasMainAction = false;
                        hasLauncherCategory = false;
                    } else if ("activity".equals(tag) || "activity-alias".equals(tag)) {
                        componentName = null;
                        inIntentFilter = false;
                        hasMainAction = false;
                        hasLauncherCategory = false;
                    }
                }
                event = parser.next();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private static String getAndroidName(XmlPullParser parser) {
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            String name = parser.getAttributeName(i);
            if ("name".equals(name) || "android:name".equals(name)
                    || ANDROID_NAMESPACE.equals(parser.getAttributeNamespace(i))) {
                return parser.getAttributeValue(i);
            }
        }
        return null;
    }
}
