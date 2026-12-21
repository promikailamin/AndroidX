package pro.androidx.build.compiler.dex;

import com.android.tools.r8.CompilationFailedException;
import com.android.tools.r8.CompilationMode;
import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.OutputMode;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.LinkedList;

import pro.androidx.build.BuildSettings;
import pro.androidx.core.ProjectBuilder;
import pro.androidx.project.ProjectSettings;
import pro.androidx.utility.FileUtil;
import pro.androidx.util.LogUtil;

public class DexCompiler {
    private static final String TAG = "DexCompiler";

    public static void compileDexFiles(ProjectBuilder builder) throws CompilationFailedException {
        int minApiLevel;

        try {
            minApiLevel = Integer.parseInt(builder.settings.getValue(
                    ProjectSettings.SETTING_MINIMUM_SDK_VERSION, "21"));
        } catch (NumberFormatException e) {
            throw new CompilationFailedException("Invalid minSdkVersion specified in Project Settings" + e.getMessage());
        }

        Collection<Path> programFiles = new LinkedList<>();
        if (builder.proguard.isShrinkingEnabled() && !builder.shrinkerSkipped) {
            programFiles.add(Paths.get(builder.yq.proguardClassesPath));
        } else {
            for (File file : FileUtil.listFilesRecursively(new File(builder.yq.compiledClassesPath), ".class")) {
                programFiles.add(file.toPath());
            }
        }

        Collection<Path> libraryFiles = new LinkedList<>();
        for (String jarPath : builder.getClasspath().split(":")) {
            libraryFiles.add(Paths.get(jarPath));
        }

        String dexer = builder.build_settings.getValue(BuildSettings.SETTING_DEXER, BuildSettings.SETTING_DEXER_D8);

        if (BuildSettings.SETTING_DEXER_DX.equals(dexer)) {
            boolean dxUsed = tryDxCompile(builder, minApiLevel, programFiles, libraryFiles);
            if (!dxUsed) {
                LogUtil.w(TAG, "Dx dexer requested but com.android.dx is not available; falling back to D8");
                runD8(builder, minApiLevel, programFiles, libraryFiles);
            }
        } else {
            runD8(builder, minApiLevel, programFiles, libraryFiles);
        }
    }

    private static void runD8(ProjectBuilder builder, int minApiLevel,
                              Collection<Path> programFiles, Collection<Path> libraryFiles)
            throws CompilationFailedException {
        D8.run(D8Command.builder()
                .setMode(CompilationMode.RELEASE)
                .setIntermediate(true)
                .setMinApiLevel(minApiLevel)
                .addLibraryFiles(libraryFiles)
                .setOutput(new File(builder.yq.binDirectoryPath, "dex").toPath(), OutputMode.DexIndexed)
                .addProgramFiles(programFiles)
                .build());
    }

    /**
     * Attempts to compile DEX using the legacy {@code com.android.dx.command.dexer.Main}
     * via reflection. Returns {@code true} if Dx was available and compilation was attempted.
     */
    private static boolean tryDxCompile(ProjectBuilder builder, int minApiLevel,
                                        Collection<Path> programFiles, Collection<Path> libraryFiles) {
        try {
            Class<?> dxMainClass = Class.forName("com.android.dx.command.dexer.Main");
            Method mainMethod = dxMainClass.getDeclaredMethod("main", String[].class);

            String outputDir = new File(builder.yq.binDirectoryPath, "dex").getAbsolutePath();
            String minApi = String.valueOf(minApiLevel);

            // Build argument list for Dx
            java.util.List<String> args = new java.util.ArrayList<>();
            args.add("--dex");
            args.add("--output=" + outputDir);
            args.add("--min-sdk-version=" + minApi);

            for (Path lib : libraryFiles) {
                args.add("--library");
                args.add(lib.toString());
            }

            for (Path prog : programFiles) {
                args.add(prog.toString());
            }

            String[] argArray = args.toArray(new String[0]);
            mainMethod.invoke(null, (Object) argArray);
            return true;
        } catch (ClassNotFoundException e) {
            LogUtil.d(TAG, "com.android.dx.command.dexer.Main not found on classpath", e);
            return false;
        } catch (Exception e) {
            LogUtil.e(TAG, "Dx compilation failed", e);
            return false;
        }
    }
}
