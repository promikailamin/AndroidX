package pro.androidx.utility;

import com.besome.sketch.beans.ProjectFileBean;

import java.io.File;
import java.util.ArrayList;

import pro.androidx.core.Ox;
import pro.androidx.core.eC;
import pro.androidx.core.hC;
import pro.androidx.core.jC;
import pro.androidx.core.jq;

/**
 * Keeps project activity and custom-view XML layouts materialized under
 * {@code files/resource/layout/} so they are universally accessible and editable
 * in both the Resource Manager and {@code DesignActivity}.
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
     * Generates missing physical XML files in {@code files/resource/layout/} for
     * every activity and custom view in the project without overwriting existing files.
     */
    public static void syncActivityLayouts(String scId) {
        if (scId == null || scId.isEmpty()) {
            return;
        }
        try {
            File layoutDir = getLayoutDir(scId);
            if (!layoutDir.exists()) {
                layoutDir.mkdirs();
            }
            hC fileManager = jC.b(scId);
            eC projectDataManager = jC.a(scId);
            if (fileManager == null || projectDataManager == null) {
                return;
            }

            ArrayList<ProjectFileBean> allLayouts = new ArrayList<>();
            ArrayList<ProjectFileBean> activities = fileManager.b();
            if (activities != null) {
                allLayouts.addAll(activities);
            }
            ArrayList<ProjectFileBean> customViews = fileManager.c();
            if (customViews != null) {
                allLayouts.addAll(customViews);
            }

            jq buildConfig = new jq();
            buildConfig.sc_id = scId;

            for (ProjectFileBean bean : allLayouts) {
                if (bean == null) {
                    continue;
                }
                String xmlName = bean.getXmlName();
                if (xmlName == null || xmlName.isEmpty()) {
                    continue;
                }
                File target = new File(layoutDir, xmlName);
                if (!target.exists()) {
                    Ox generator = new Ox(buildConfig, bean);
                    generator.setExcludeAppCompat(true);
                    generator.a(eC.a(projectDataManager.d(xmlName)), projectDataManager.h(xmlName));
                    String xml = generator.b();
                    if (xml != null && !xml.isEmpty()) {
                        FileUtil.writeFile(target.getAbsolutePath(), xml);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static String readLayoutIfExists(String scId, String xmlName) {
        if (scId == null || scId.isEmpty() || xmlName == null || xmlName.isEmpty()) {
            return null;
        }
        File file = getLayoutFile(scId, xmlName);
        if (file.exists() && file.isFile()) {
            String content = FileUtil.readFile(file.getAbsolutePath());
            if (content != null && !content.isEmpty()) {
                return content;
            }
        }
        return null;
    }

    public static void writeLayout(String scId, String xmlName, String content) {
        if (scId == null || scId.isEmpty() || xmlName == null || xmlName.isEmpty() || content == null) {
            return;
        }
        try {
            File layoutDir = getLayoutDir(scId);
            if (!layoutDir.exists()) {
                layoutDir.mkdirs();
            }
            File target = new File(layoutDir, xmlName);
            FileUtil.writeFile(target.getAbsolutePath(), content);
        } catch (Exception ignored) {
        }
    }
}
