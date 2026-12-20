package pro.androidx.utility;

import java.io.File;

/**
 * Resolves and reads/writes layout XML files under {@code files/resource/layout/}.
 * Layout XML files are optional and are never created automatically.
 */
public final class ProjectLayoutSync {

    private ProjectLayoutSync() {
    }

    public static File getLayoutDir(String scId) {
        return new File(new FilePathUtil().getPathResource(scId), "layout");
    }

    public static File getLayoutFile(String scId, String xmlName) {
        return new File(getLayoutDir(scId), xmlName);
    }

    /**
     * Accepts either a bare layout name or a name with the {@code .xml} suffix.
     */
    public static String normalizeLayoutFileName(String layoutName) {
        if (layoutName == null) {
            return null;
        }
        String name = layoutName.trim();
        if (name.isEmpty()) {
            return null;
        }
        if (name.startsWith("R.layout.")) {
            name = name.substring("R.layout.".length());
        }
        if (name.endsWith(".xml")) {
            name = name.substring(0, name.length() - ".xml".length());
        }
        if (name.isEmpty() || name.contains("/") || name.contains("\\") || name.contains("..")) {
            return null;
        }
        return name + ".xml";
    }

    public static boolean layoutExists(String scId, String xmlName) {
        if (scId == null || scId.isEmpty()) {
            return false;
        }
        String fileName = normalizeLayoutFileName(xmlName);
        if (fileName == null) {
            return false;
        }
        File file = getLayoutFile(scId, fileName);
        return file.isFile();
    }

    public static String readLayoutIfExists(String scId, String xmlName) {
        if (!layoutExists(scId, xmlName)) {
            return null;
        }
        String content = FileUtil.readFile(getLayoutFile(scId, normalizeLayoutFileName(xmlName)).getAbsolutePath());
        if (content != null && !content.isEmpty()) {
            return content;
        }
        return null;
    }

    public static void writeLayout(String scId, String xmlName, String content) {
        if (scId == null || scId.isEmpty() || content == null) {
            return;
        }
        String fileName = normalizeLayoutFileName(xmlName);
        if (fileName == null) {
            return;
        }
        try {
            File layoutDir = getLayoutDir(scId);
            if (!layoutDir.exists()) {
                layoutDir.mkdirs();
            }
            FileUtil.writeFile(new File(layoutDir, fileName).getAbsolutePath(), content);
        } catch (Exception ignored) {
        }
    }
}
