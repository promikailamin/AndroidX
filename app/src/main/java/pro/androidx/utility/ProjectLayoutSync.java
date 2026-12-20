package pro.androidx.utility;

import com.besome.sketch.beans.ViewBean;

import java.io.File;
import java.util.ArrayList;

import pro.androidx.core.eC;
import pro.androidx.core.jC;
import pro.androidx.managers.inject.InjectRootLayoutManager;
import pro.androidx.tools.ViewBeanParser;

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

    /**
     * Synchronizes the project data model (view beans and root layout) with the given layout XML
     * content. This does not write the layout file and does not create missing files.
     */
    public static boolean syncModelFromLayout(String scId, String xmlName, String content) {
        try {
            String fileName = normalizeLayoutFileName(xmlName);
            if (fileName == null || content == null) {
                return false;
            }
            ViewBeanParser parser = new ViewBeanParser(content);
            parser.setSkipRoot(true);
            ArrayList<ViewBean> parsedLayout = parser.parse();
            var root = parser.getRootAttributes();
            if (root == null) {
                return false;
            }
            new InjectRootLayoutManager(scId).set(fileName, InjectRootLayoutManager.toRoot(root));
            eC dataManager = jC.a(scId);
            if (dataManager != null) {
                dataManager.c.put(fileName, parsedLayout);
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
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
            File target = new File(layoutDir, fileName);
            // Layout files are optional and must never be auto-created.
            if (!target.isFile()) {
                return;
            }
            FileUtil.writeFile(target.getAbsolutePath(), content);
        } catch (Exception ignored) {
        }
    }
}
