package pro.androidx.core;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import pro.androidx.AndroidXApplication;

public class wq {
    private static final Object LEGACY_MIGRATION_LOCK = new Object();

    public static final String A = "androidx" + File.separator + "localization" + File.separator + "strings_provided.xml";
    public static final String B = "androidx" + File.separator + "signed_apk";
    public static final String C = "androidx" + File.separator + "keystore";
    public static final String D = "androidx" + File.separator + "keystore" + File.separator + "release_key.jks";
    public static final String a = ".projects" + File.separator + "libs";
    public static final String b = ".projects" + File.separator + "mysc";
    public static final String c = ".projects" + File.separator + "mysc" + File.separator + "list";
    public static final String d = ".projects" + File.separator + "data";
    public static final String e = ".projects" + File.separator + "bak";
    public static final String f = ".projects" + File.separator + "temp" + File.separator + "images";
    public static final String g = ".projects" + File.separator + "temp" + File.separator + "sounds";
    public static final String h = ".projects" + File.separator + "temp" + File.separator + "fonts";
    public static final String i = ".projects" + File.separator + "temp" + File.separator + "proj";
    public static final String j = ".projects" + File.separator + "temp" + File.separator + "data";
    public static final String l = ".projects" + File.separator + "resources";
    public static final String m = ".projects" + File.separator + "resources" + File.separator + "icons";
    public static final String n = ".projects" + File.separator + "resources" + File.separator + "images";
    public static final String o = ".projects" + File.separator + "resources" + File.separator + "sounds";
    public static final String p = ".projects" + File.separator + "resources" + File.separator + "fonts";
    public static final String x = ".projects" + File.separator + "collection";
    public static final String y = "androidx" + File.separator + "localization";
    public static final String z = "androidx" + File.separator + "localization" + File.separator + "strings.xml";

    public static final String EXTRA_SYSTEM_DATA = ".projects" + File.separator + "data" + File.separator + "system";
    public static final String CUSTOM_COMPONENT_FILE = EXTRA_SYSTEM_DATA + File.separator + "component.json";
    public static final String CUSTOM_COLORS_FILE = EXTRA_SYSTEM_DATA + File.separator + "custom_colors.json";
    public static final String EXTRA_DATA_EXPORT = EXTRA_SYSTEM_DATA + File.separator + "export";

    public static String getAbsolutePathOf(String path) {
        return new File(Environment.getExternalStorageDirectory(), path).getAbsolutePath();
    }

    /**
     * Moves data from the previous storage directory names to the .projects directory.
     * Existing files take precedence over legacy copies so current projects are not overwritten.
     */
    public static void migrateLegacyStorage() {
        synchronized (LEGACY_MIGRATION_LOCK) {
            try {
                File root = Environment.getExternalStorageDirectory();
                if (root == null) {
                    return;
                }
                File currentHidden = new File(root, ".projects");
                File androidXHidden = new File(root, ".androidx");
                File sketchwareHidden = new File(root, ".sketchware");
                File legacyPublic = new File(root, "sketchware");
                File targetPublic = new File(root, "androidx");

                // Migrate the newer .androidx directory first, then fill in anything
                // still missing from the original .sketchware directory.
                boolean migratedHidden = migrateDirectory(androidXHidden, currentHidden);
                migratedHidden |= migrateDirectory(sketchwareHidden, currentHidden);
                migrateDirectory(legacyPublic, targetPublic);
                if (migratedHidden) {
                    rewriteLegacySettings(currentHidden);
                }
            } catch (Throwable throwable) {
                Log.w("StorageMigration", "Could not migrate legacy storage", throwable);
            }
        }
    }

    private static boolean migrateDirectory(File source, File destination) {
        if (!source.exists()) {
            return false;
        }
        boolean success = mergeInto(source, destination);
        if (success) {
            removeEmptyDirectories(source);
        }
        return success;
    }

    private static boolean mergeInto(File source, File destination) {
        if (!source.exists()) {
            return true;
        }
        if (!destination.exists()) {
            if (source.renameTo(destination)) {
                return true;
            }
            if (!copyRecursively(source, destination)) {
                return false;
            }
            deleteRecursively(source);
            return true;
        }
        if (source.isDirectory() && destination.isDirectory()) {
            File[] children = source.listFiles();
            if (children == null) {
                return false;
            }
            boolean success = true;
            for (File child : children) {
                if (!mergeInto(child, new File(destination, child.getName()))) {
                    success = false;
                }
            }
            return success;
        }
        // The destination already contains current data (or a conflicting entry).
        // Keep it and drop the legacy copy so future starts do not retry forever.
        deleteRecursively(source);
        return true;
    }

    private static boolean copyRecursively(File source, File destination) {
        if (source.isDirectory()) {
            if (!destination.exists() && !destination.mkdirs()) {
                return false;
            }
            File[] children = source.listFiles();
            if (children == null) {
                return false;
            }
            for (File child : children) {
                if (!copyRecursively(child, new File(destination, child.getName()))) {
                    return false;
                }
            }
            return true;
        }
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return false;
        }
        try (FileInputStream input = new FileInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        } catch (IOException exception) {
            return false;
        }
        destination.setLastModified(source.lastModified());
        return true;
    }

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }

    private static void removeEmptyDirectories(File directory) {
        if (directory == null || !directory.isDirectory()) {
            return;
        }
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                removeEmptyDirectories(child);
            }
        }
        File[] remaining = directory.listFiles();
        if (remaining != null && remaining.length == 0) {
            directory.delete();
        }
    }

    private static void rewriteLegacySettings(File targetRoot) {
        File settingsFile = new File(targetRoot, "data" + File.separator + "settings.json");
        if (!settingsFile.isFile()) {
            return;
        }
        try {
            oB fileUtil = new oB();
            String content = fileUtil.g(settingsFile.getAbsolutePath());
            String updated = content
                    .replace(".sketchware/", ".projects/")
                    .replace("/.sketchware", "/.projects")
                    .replace(".androidx/", ".projects/")
                    .replace("/.androidx", "/.projects")
                    .replace("/sketchware", "/androidx");
            if (!updated.equals(content)) {
                fileUtil.b(settingsFile.getAbsolutePath(), updated);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String a() {
        return getAbsolutePathOf(x);
    }

    public static String a(String sc_id) {
        return getAbsolutePathOf(e + File.separator + sc_id);
    }

    public static void a(Context context, String preferenceName) {
        DB dataP17 = new DB(context, "P17_" + preferenceName);
        DB dataP18 = new DB(context, "P18_" + preferenceName);
        DB dataP13 = new DB(context, "P13_" + preferenceName);
        DB dataP14 = new DB(context, "P14_" + preferenceName);
        dataP17.a();
        dataP18.a();
        dataP13.a();
        dataP14.a();
        DB dataD03 = new DB(context, "D03_" + preferenceName);
        DB dataD04 = new DB(context, "D04_" + preferenceName);
        DB dataD01 = new DB(context, "D01_" + preferenceName);
        DB dataD02 = new DB(context, "D02_" + preferenceName);
        dataD03.a();
        dataD04.a();
        dataD01.a();
        dataD02.a();
    }

    public static String b(int type) {
        return switch (type) {
            case 0 -> "linear";
            case 1 -> "relativelayout";
            case 2 -> "hscroll";
            case 3 -> "button";
            case 4 -> "textview";
            case 5 -> "edittext";
            case 6 -> "imageview";
            case 7 -> "webview";
            case 8 -> "progressbar";
            case 9 -> "listview";
            case 10 -> "spinner";
            case 11 -> "checkbox";
            case 12 -> "vscroll";
            case 13 -> "switch";
            case 14 -> "seekbar";
            case 15 -> "calendarview";
            case 16 -> "fab";
            case 17 -> "adview";
            case 18 -> "mapview";
            case 19 -> "radiobutton";
            case 20 -> "ratingbar";
            case 21 -> "videoview";
            case 22 -> "searchview";
            case 23 -> "autocomplete";
            case 24 -> "multiautocomplete";
            case 25 -> "gridview";
            case 26 -> "analogclock";
            case 27 -> "datepicker";
            case 28 -> "timepicker";
            case 29 -> "digitalclock";
            case 30 -> "tablayout";
            case 31 -> "viewpager";
            case 32 -> "bottomnavigation";
            case 33 -> "badgeview";
            case 34 -> "patternlockview";
            case 35 -> "wavesidebar";
            case 36 -> "cardview";
            case 37 -> "collapsingtoolbar";
            case 38 -> "textinputlayout";
            case 39 -> "swiperefreshlayout";
            case 40 -> "radiogroup";
            case 41 -> "materialbutton";
            case 42 -> "signinbutton";
            case 43 -> "circleimageview";
            case 44 -> "lottie";
            case 45 -> "youtube";
            case 46 -> "otpview";
            case 47 -> "codeview";
            case 48 -> "recyclerview";
            default -> "widget";
        };
    }

    public static String b(String sc_id) {
        return getAbsolutePathOf(d + File.separator + sc_id);
    }

    public static String c() {
        return getAbsolutePathOf(".projects" + File.separator + "download");
    }

    public static String c(String sc_id) {
        return getAbsolutePathOf(c + File.separator + sc_id);
    }

    public static String d() {
        return getAbsolutePathOf(p);
    }

    public static String d(String sc_id) {
        return getAbsolutePathOf(b + File.separator + sc_id);
    }

    public static String e() {
        return getAbsolutePathOf(m);
    }

    public static String e(String sc_id) {
        return "resource" + File.separator + sc_id + File.separator + "res.zip";
    }

    public static String getExtractedIconPackStoreLocation() {
        return new File(AndroidXApplication.getContext().getFilesDir(), "iconpack").getAbsolutePath();
    }

    public static String g() {
        return getAbsolutePathOf(n);
    }

    @Deprecated
    public static String i() {
        return getAbsolutePathOf(C);
    }

    public static String j() {
        return getAbsolutePathOf(D);
    }

    public static String k() {
        return getAbsolutePathOf(y);
    }

    public static String l() {
        return getAbsolutePathOf(z);
    }

    public static String m() {
        return getAbsolutePathOf(A);
    }

    public static String n() {
        return getAbsolutePathOf(c);
    }

    public static String o() {
        return getAbsolutePathOf(B);
    }

    public static String q() {
        return getAbsolutePathOf(".projects" + File.separator);
    }

    public static String r() {
        return getAbsolutePathOf(a);
    }

    public static String s() {
        return getAbsolutePathOf("androidx");
    }

    public static String t() {
        return getAbsolutePathOf(o);
    }

    public static String u() {
        return getAbsolutePathOf(h);
    }

    public static String v() {
        return getAbsolutePathOf(f);
    }

    public static String w() {
        return getAbsolutePathOf(g);
    }

    public static String getCustomComponent() {
        return getAbsolutePathOf(CUSTOM_COMPONENT_FILE);
    }

    public static String getCustomColors() {
        return getAbsolutePathOf(CUSTOM_COLORS_FILE);
    }

    public static String getExtraDataExport() {
        return getAbsolutePathOf(EXTRA_DATA_EXPORT);
    }


}
