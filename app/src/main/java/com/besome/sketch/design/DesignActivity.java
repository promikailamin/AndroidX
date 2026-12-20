package com.besome.sketch.design;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.util.Pair;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.GravityCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.besome.sketch.adapters.JavaFileAdapter;
import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.common.SrcViewerActivity;
import com.besome.sketch.editor.manage.ManageCollectionActivity;
import com.besome.sketch.editor.manage.ViewSelectorActivity;
import com.besome.sketch.editor.manage.font.ManageFontActivity;
import com.besome.sketch.editor.manage.image.ManageImageActivity;
import com.besome.sketch.editor.manage.library.ManageLibraryActivity;
import com.besome.sketch.editor.manage.sound.ManageSoundActivity;
import com.besome.sketch.editor.manage.view.ManageViewActivity;
import com.besome.sketch.help.StorageConstants;
import com.besome.sketch.lib.base.BaseAppCompatActivity;
import com.besome.sketch.lib.ui.CustomViewPager;
import com.besome.sketch.tools.CompileLogActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import pro.androidx.utility.AnalyticsHelper;
import com.topjohnwu.superuser.Shell;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import pro.androidx.core.DB;
import pro.androidx.core.Jx;
import pro.androidx.core.DeviceUtils;
import pro.androidx.core.ProjectBuilder;
import pro.androidx.core.bB;
import pro.androidx.core.bC;
import pro.androidx.core.br;
import pro.androidx.core.cC;
import pro.androidx.core.eC;
import pro.androidx.core.jC;
import pro.androidx.core.kC;
import pro.androidx.core.lC;
import pro.androidx.core.UiUtils;
import pro.androidx.core.rs;
import pro.androidx.core.wq;
import pro.androidx.core.MapUtils;
import pro.androidx.core.yq;
import pro.androidx.core.zy;
import dev.chrisbanes.insetter.Insetter;
import pro.androidx.editor.manage.permission.ManagePermissionActivity;
import pro.androidx.editor.manage.resource.ManageResourceActivity;
import pro.androidx.FloatingProgressWindow;
import pro.androidx.activity.managers.assets.ManageAssetsActivity;
import pro.androidx.activity.managers.java.ManageJavaActivity;
import pro.androidx.compiler.kotlin.KotlinCompilerBridge;
import pro.androidx.project.custom_blocks.CustomBlocksDialog;
import pro.androidx.activities.settings.CodeShrinkingActivity;
import pro.androidx.project.proguard.ProguardHandler;
import pro.androidx.project.stringfog.StringfogHandler;
import pro.androidx.util.Helper;
import pro.androidx.util.SystemLogPrinter;
import pro.androidx.code.SrcCodeEditor;
import pro.androidx.activities.tools.ConfigActivity;
import pro.androidx.build.BuildProgressReceiver;
import pro.androidx.build.BuiltInLibraries;
import pro.androidx.diagnostic.CompileErrorSaver;
import pro.androidx.diagnostic.MissingFileException;
import pro.androidx.util.LogUtil;
import pro.androidx.logcat.LogReaderActivity;
import pro.androidx.R;
import pro.androidx.activities.debug.RemoteDebugActivity;
import pro.androidx.core.debug.RemoteDebugManager;
import pro.androidx.core.debug.RemoteDebugSettings;
import pro.androidx.core.debug.RemoteDeviceTarget;
import pro.androidx.activities.appcompat.ManageAppCompatActivity;
import pro.androidx.activities.editor.command.ManageXMLCommandActivity;
import pro.androidx.activities.editor.view.CodeViewerActivity;
import pro.androidx.activities.editor.view.XmlEditorFragment;
import pro.androidx.activities.resourceseditor.ResourcesEditorActivity;
import pro.androidx.databinding.DesignBinding;
import pro.androidx.databinding.FileSelectorPopupSelectJavaBinding;
import pro.androidx.dialogs.BuildSettingsBottomSheet;
import pro.androidx.utility.FileUtil;
import pro.androidx.utility.ProjectLayoutSync;
import pro.androidx.utility.ProjectManifest;
import pro.androidx.utility.AndroidXUtil;
import pro.androidx.utility.ThemeUtils;
import pro.androidx.utility.apk.ApkSignatures;

public class DesignActivity extends BaseAppCompatActivity implements View.OnClickListener {
    public static String sc_id;
    public DesignBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
    private ImageView xmlLayoutOrientation;
    private boolean B;
    private int currentTabNumber;
    private boolean showXmlTab;
    private ViewPagerAdapter viewPagerAdapter;
    private CustomViewPager viewPager;
    private CoordinatorLayout coordinatorLayout;
    private DrawerLayout drawer;
    private yq q;
    private DB r;
    private DB t;
    private Menu bottomMenu;
    private PopupMenu bottomPopupMenu;
    private MaterialButton btnRun;
    private MaterialButton btnOptions;
    private ProjectFileBean projectFile;
    private TextView fileName;
    private String currentJavaFileName;
    private XmlEditorFragment viewTabAdapter;
    private FloatingProgressWindow fProgress;
    private boolean buildCancelReceiverRegistered;
    private final ActivityResultLauncher<Intent> openCollectionManager = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK) {
            refresh();
        }
    });
    private final ActivityResultLauncher<Intent> openResourcesManager = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK) {
            refreshAfterResourceChange();
        }
    });
    private rs eventTabAdapter;
    private br componentTabAdapter;
    private final ActivityResultLauncher<Intent> openImageManager = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK) {
            refresh();
        }
    });
    public final ActivityResultLauncher<Intent> changeOpenFile = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == Activity.RESULT_OK) {
            assert result.getData() != null;
            projectFile = result.getData().getParcelableExtra("project_file");
            refresh();
        }
    });
    private final ActivityResultLauncher<Intent> openLibraryManager = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK) {
            refresh();
        }
    });
    private final ActivityResultLauncher<Intent> openViewManager = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK) {
            refresh();
        }
    });
    private BuildTask currentBuildTask;
    private final BroadcastReceiver buildCancelReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (BuildTask.ACTION_CANCEL_BUILD.equals(intent.getAction())) {
                if (currentBuildTask != null) {
                    currentBuildTask.cancelBuild();
                }
            }
        }
    };

    /**
     * Saves the app's version information to the currently opened AndroidX project file.
     */
    private void saveVersionCodeInformationToProject() {
        HashMap<String, Object> projectMetadata = lC.b(sc_id);
        if (projectMetadata != null) {
            projectMetadata.put("androidx_ver", DeviceUtils.d(getApplicationContext()));
            lC.b(sc_id, projectMetadata);
        }
    }

    private void loadProject(boolean haveSavedState) {
        projectFile = getDefaultProjectFile();
        jC.a(sc_id, haveSavedState);
        jC.b(sc_id, haveSavedState);
        kC var2 = jC.d(sc_id, haveSavedState);
        jC.c(sc_id, haveSavedState);
        cC.c(sc_id);
        bC.d(sc_id);
        if (!haveSavedState) {
            var2.f();
            var2.g();
            var2.e();
        }
    }

    private ProjectFileBean getDefaultProjectFile() {
        return jC.b(sc_id).b(ProjectFileBean.DEFAULT_XML_NAME);
    }

    private boolean shouldShowXmlTab() {
        if (projectFile == null) return false;
        return Jx.hasSetContentView(sc_id, projectFile);
    }

    private boolean isXmlTab(int position) {
        return showXmlTab && position == 0;
    }

    private int getEventTabIndex() {
        return showXmlTab ? 1 : 0;
    }

    private int getComponentTabIndex() {
        return showXmlTab ? 2 : 1;
    }

    private boolean isEventTab(int position) {
        return position == getEventTabIndex();
    }

    private boolean isComponentTab(int position) {
        return position == getComponentTabIndex();
    }

    private boolean syncTabsWithSetContentView() {
        if (viewPager == null || viewPagerAdapter == null) {
            return false;
        }
        boolean needed = shouldShowXmlTab();
        if (needed == showXmlTab) {
            return false;
        }
        boolean wasEvent = isEventTab(currentTabNumber);
        boolean wasComponent = isComponentTab(currentTabNumber);

        showXmlTab = needed;
        if (!showXmlTab) {
            viewTabAdapter = null;
        }
        viewPagerAdapter.notifyDataSetChanged();
        binding.tabLayout.setupWithViewPager(viewPager);

        int newPosition;
        if (wasComponent) {
            newPosition = getComponentTabIndex();
        } else if (wasEvent) {
            newPosition = getEventTabIndex();
        } else {
            newPosition = 0;
        }
        currentTabNumber = newPosition;
        viewPager.setCurrentItem(newPosition, false);
        updateXmlToolsMenu(newPosition);
        invalidateOptionsMenu();
        return true;
    }

    private void refreshAfterResourceChange() {
        syncTabsWithSetContentView();
        refresh();
        if (viewTabAdapter != null && isXmlTab(viewPager.getCurrentItem())) {
            viewTabAdapter.reload();
            refreshViewTabAdapter();
        }
    }

    private void refreshFileSelector() {
        if (projectFile == null) {
            projectFile = getDefaultProjectFile();
        }

        String javaFileName = projectFile.getJavaName();

        if (!javaFileName.isEmpty()) {
            currentJavaFileName = javaFileName;
        }

        if (isXmlTab(viewPager.getCurrentItem())) {
            String xmlFileName = Jx.getEffectiveXmlName(sc_id, projectFile);
            boolean setContentViewTarget = Jx.hasSetContentView(sc_id, projectFile);
            if (!setContentViewTarget
                    && !ProjectFileBean.DEFAULT_XML_NAME.equals(xmlFileName)
                    && jC.b(sc_id).b(xmlFileName) == null) {
                projectFile = getDefaultProjectFile();
                xmlFileName = Jx.getEffectiveXmlName(sc_id, projectFile);
            }
            fileName.setText(xmlFileName);
        } else {
            if (!ProjectFileBean.DEFAULT_JAVA_NAME.equals(currentJavaFileName) && jC.b(sc_id).a(currentJavaFileName) == null) {
                projectFile = getDefaultProjectFile();
                currentJavaFileName = ProjectFileBean.DEFAULT_JAVA_NAME;
            }
            fileName.setText(currentJavaFileName);
        }
    }

    private void refreshViewTabAdapter() {
        if (viewTabAdapter != null && projectFile != null) {
            int orientation = projectFile.orientation;
            if (orientation == ProjectFileBean.ORIENTATION_PORTRAIT) {
                xmlLayoutOrientation.setImageResource(R.drawable.ic_screen_portrait_grey600_24dp);
            } else if (orientation == ProjectFileBean.ORIENTATION_LANDSCAPE) {
                xmlLayoutOrientation.setImageResource(R.drawable.ic_screen_landscape_grey600_24dp);
            } else {
                xmlLayoutOrientation.setImageResource(R.drawable.ic_screen_rotation_grey600_24dp);
            }
            viewTabAdapter.initialize(projectFile);
        }
    }

    private void refreshEventTabAdapter() {
        if (eventTabAdapter != null && projectFile != null) {
            eventTabAdapter.setCurrentActivity(projectFile);
            eventTabAdapter.refreshEvents();
        }
    }

    private void refreshComponentTabAdapter() {
        if (componentTabAdapter != null && projectFile != null) {
            componentTabAdapter.setProjectFile(projectFile);
            componentTabAdapter.refreshData();
        }
    }

    private void refresh() {
        if (projectFile == null) {
            projectFile = getDefaultProjectFile();
        }
        syncTabsWithSetContentView();
        refreshFileSelector();
        if (isXmlTab(viewPager.getCurrentItem())) {
            refreshViewTabAdapter();
        } else {
            refreshEventTabAdapter();
            refreshComponentTabAdapter();
        }
    }

    public void setTouchEventEnabled(boolean touchEventEnabled) {
        if (touchEventEnabled) {
            viewPager.enableTouchEvent();
        } else {
            viewPager.disableTouchEvent();
        }
    }

    /**
     * Shows a Snackbar indicating that a problem occurred while compiling. The user can click on "SHOW" to get to {@link CompileLogActivity}.
     *
     * @param error The error, to be later displayed as text in {@link CompileLogActivity}
     */
    private void saveCompileLog(String error) {
        new CompileErrorSaver(sc_id).writeLogsToFile(error);
    }

    private void showCompileErrorSnackbar() {
        Snackbar snackbar = Snackbar.make(coordinatorLayout, R.string.design_show_compile_log, Snackbar.LENGTH_INDEFINITE);
        snackbar.setAction(Helper.getResString(R.string.common_word_show), v -> {
            if (!UiUtils.a()) {
                snackbar.dismiss();
                Intent intent = new Intent(getApplicationContext(), CompileLogActivity.class);
                intent.putExtra("sc_id", sc_id);
                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }
        });
        snackbar.show();
    }

    @Override
    public void finish() {
        jC.a();
        cC.a();
        bC.a();
        setResult(RESULT_CANCELED, getIntent());
        super.finish();
    }

    private void checkForUnsavedProjectData() {
        if (jC.c(sc_id).g() || jC.b(sc_id).g() || jC.d(sc_id).q() || jC.a(sc_id).d() || jC.a(sc_id).c()) {
            askIfToRestoreOldUnsavedProjectData();
        }
    }

    /**
     * Opens the debug APK to install.
     */
    private void installBuiltApk() {
        RemoteDebugSettings settings = new RemoteDebugSettings(this);
        if (settings.isRemote(sc_id)) {
            try {
                installBuiltApk(settings.getTarget());
            } catch (IllegalArgumentException missingDevice) {
                AndroidXUtil.toast(getString(R.string.remote_debug_configure));
                toRemoteDebug();
            }
        } else installBuiltApk(null);
    }

    private void installBuiltApk(RemoteDeviceTarget runTarget) {
        if (runTarget != null) {
            if (!RemoteDebugManager.get(this).deploy(runTarget, new File(q.finalToInstallApkPath), q.packageName)) {
                AndroidXUtil.toast(getString(R.string.remote_debug_busy));
            }
            toRemoteDebug();
            return;
        }
        if (!ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_ROOT_AUTO_INSTALL_PROJECTS)) {
            requestPackageInstallerInstall();
        } else {
            File apkUri = new File(q.finalToInstallApkPath);
            long length = apkUri.length();
            Shell.getShell(shell -> {
                if (shell.isRoot()) {
                    List<String> stdout = new LinkedList<>();
                    List<String> stderr = new LinkedList<>();

                    Shell.cmd("cat " + apkUri + " | pm install -S " + length).to(stdout, stderr).submit(result -> {
                        if (result.isSuccess()) {
                            AndroidXUtil.toast(Helper.getResString(R.string.design_package_installed));
                            // Projects without a launcher activity still install, but must not be auto-launched
                            if (ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_ROOT_AUTO_OPEN_AFTER_INSTALLING)
                                    && hasLaunchableActivity()) {
                                Intent launcher = getPackageManager().getLaunchIntentForPackage(q.packageName);
                                if (launcher != null) {
                                    startActivity(launcher);
                                } else {
                                    AndroidXUtil.toastError(Helper.getResString(R.string.design_couldnt_launch_project));
                                }
                            }
                        } else {
                            String sharedErrorMessage = "Failed to install package, result code: " + result.getCode() + ". ";
                            String toastMessage = Helper.getResString(R.string.design_install_failed_result_code, result.getCode());
                            if (new ProguardHandler(sc_id).isDebugModeEnabled()) {
                                String debugLogsHint = "Logs: /Internal storage/.projects/debug.txt";
                                sharedErrorMessage += debugLogsHint;
                                toastMessage += " " + debugLogsHint;
                            }
                            AndroidXUtil.toastError(toastMessage, Toast.LENGTH_LONG);
                            LogUtil.e("DesignActivity", sharedErrorMessage + "stdout: " + stdout + ", stderr: " + stderr);
                        }
                    });
                } else {
                    AndroidXUtil.toastError(Helper.getResString(R.string.design_no_root_access));
                    requestPackageInstallerInstall();
                }
            });
        }
    }

    /**
     * @return true only if the project has a configured launcher activity that actually
     * exists in the project's activity files (so it can be launched from the manifest).
     */
    private boolean hasLaunchableActivity() {
        String launcher = ProjectManifest.getLauncherActivityOrDefault(sc_id);
        if (launcher == null || launcher.isEmpty()) {
            return false;
        }
        List<ProjectFileBean> projectFiles = jC.b(sc_id).b();
        if (projectFiles == null) {
            return true;
        }
        for (ProjectFileBean file : projectFiles) {
            if (file.fileType == ProjectFileBean.PROJECT_FILE_TYPE_ACTIVITY
                    && !file.fileName.contains("_fragment")
                    && launcher.equals(file.getActivityName())) {
                return true;
            }
        }
        return false;
    }

    private void requestPackageInstallerInstall() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri apkUri = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", new File(q.finalToInstallApkPath));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");

        startActivity(intent);

        Snackbar.make(coordinatorLayout, R.string.design_install_prompt_launched, Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.design_open_app, v -> {
                    Intent launchIntent = getPackageManager().getLaunchIntentForPackage(q.packageName);
                    if (launchIntent != null) {
                        startActivity(launchIntent);
                    } else {
                        AndroidXUtil.toast(Helper.getResString(R.string.design_app_not_installed_or_no_launcher));
                    }
                })
                .show();
    }

    private boolean saveXmlEditorChanges() {
        return viewTabAdapter == null || viewTabAdapter.saveNow(true);
    }

    private void saveChangesAndCloseProject() {
        if (!saveXmlEditorChanges()) return;
        k();
        SaveChangesProjectCloser saveChangesProjectCloser = new SaveChangesProjectCloser(this);
        saveChangesProjectCloser.execute();
    }

    private void saveProject() {
        if (!saveXmlEditorChanges()) return;
        k();
        ProjectSaver projectSaver = new ProjectSaver(this);
        projectSaver.execute();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);
        binding = DesignBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (!isStoragePermissionGranted()) {
            finish();
            return;
        }

        if (savedInstanceState == null) {
            sc_id = getIntent().getStringExtra("sc_id");
        } else {
            sc_id = savedInstanceState.getString("sc_id");
        }

        r = new DB(getApplicationContext(), "P1");
        t = new DB(getApplicationContext(), "P12");

        Toolbar toolbar = binding.toolbar;
        toolbar.setSubtitle(sc_id);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.END)) {
                    drawer.closeDrawer(GravityCompat.END);
                } else if (currentTabNumber > 0) {
                    currentTabNumber--;
                    viewPager.setCurrentItem(currentTabNumber);
                } else if (t.c("P12I2")) {
                    saveChangesAndCloseProject();
                } else {
                    showSaveBeforeQuittingDialog();
                }
            }
        });

        drawer = binding.drawerLayout;
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

        Insetter.builder().margin(WindowInsetsCompat.Type.navigationBars()).applyToView(binding.container);

        coordinatorLayout = binding.layoutCoordinator;
        fileName = binding.fileName;

        binding.fileNameContainer.setOnClickListener(this);

        btnRun = binding.btnRun;
        btnRun.setOnClickListener(v -> {
            if (currentBuildTask != null && !currentBuildTask.canceled && !currentBuildTask.isBuildFinished) {
                currentBuildTask.cancelBuild();
                return;
            }

            if (!saveXmlEditorChanges()) return;

            RemoteDeviceTarget runTarget = null;
            RemoteDebugSettings settings = new RemoteDebugSettings(this);
            if (settings.isRemote(sc_id)) {
                if (RemoteDebugManager.get(this).isBusy()) {
                    AndroidXUtil.toast(getString(R.string.remote_debug_busy));
                    return;
                }
                try {
                    runTarget = settings.getTarget();
                } catch (IllegalArgumentException missingDevice) {
                    AndroidXUtil.toast(getString(R.string.remote_debug_configure));
                    toRemoteDebug();
                    return;
                }
            }
            BuildTask buildTask = new BuildTask(this, runTarget);
            currentBuildTask = buildTask;
            buildTask.execute();
        });

        btnOptions = binding.btnOptions;
        btnOptions.setOnClickListener(v -> {
            updateXmlToolsMenu(currentTabNumber);
            bottomPopupMenu.show();
        });

        bottomPopupMenu = new PopupMenu(this, btnOptions);
        bottomMenu = bottomPopupMenu.getMenu();
        bottomMenu.add(Menu.NONE, 9, Menu.NONE, getString(R.string.remote_debug_title)).setOnMenuItemClickListener(item -> {
            toRemoteDebug();
            return true;
        });
        bottomMenu.add(Menu.NONE, 1, Menu.NONE, R.string.common_word_build_settings).setOnMenuItemClickListener(item -> {
            BuildSettingsBottomSheet sheet = BuildSettingsBottomSheet.newInstance(sc_id);
            sheet.show(getSupportFragmentManager(), BuildSettingsBottomSheet.TAG);
            return true;
        });
        bottomMenu.add(Menu.NONE, 10, Menu.NONE, R.string.common_word_layout_preview).setOnMenuItemClickListener(item -> {
            if (isXmlTab(currentTabNumber) && viewTabAdapter != null) {
                viewTabAdapter.showLayoutPreview();
            }
            return true;
        });
        bottomMenu.add(Menu.NONE, 11, Menu.NONE, R.string.xml_fixer_fix_xml).setOnMenuItemClickListener(item -> {
            if (isXmlTab(currentTabNumber) && viewTabAdapter != null) {
                viewTabAdapter.fixXml();
            }
            return true;
        });
        bottomMenu.add(Menu.NONE, 2, Menu.NONE, R.string.design_clean_temp_files).setVisible(false).setOnMenuItemClickListener(item -> {
            new Thread(() -> {
                FileUtil.deleteFile(q.projectMyscPath);
                updateBottomMenu();
                runOnUiThread(() -> AndroidXUtil.toast(Helper.getResString(R.string.design_done_cleaning_temp_files)));
            }).start();
            return true;
        });
        bottomMenu.add(Menu.NONE, 3, Menu.NONE, R.string.design_show_last_compile_error).setOnMenuItemClickListener(item -> {
            new CompileErrorSaver(sc_id).showLastErrors(this);
            return true;
        });
        bottomMenu.add(Menu.NONE, 5, Menu.NONE, R.string.design_show_source_code).setOnMenuItemClickListener(item -> {
            showCurrentActivitySrcCode();
            return true;
        });
        bottomMenu.add(Menu.NONE, 4, Menu.NONE, R.string.design_install_last_built_apk).setVisible(false).setOnMenuItemClickListener(item -> {
            if (FileUtil.isExistFile(q.finalToInstallApkPath)) {
                installBuiltApk();
            } else AndroidXUtil.toast(Helper.getResString(R.string.design_apk_doesnt_exist));
            return true;
        });
        bottomMenu.add(Menu.NONE, 6, Menu.NONE, R.string.design_show_apk_signatures).setVisible(false).setOnMenuItemClickListener(item -> {
            ApkSignatures apkSignatures = new ApkSignatures(this, q.finalToInstallApkPath);
            apkSignatures.showSignaturesDialog();
            return true;
        });
        bottomPopupMenu.setOnDismissListener(menu -> btnOptions.setChecked(false));

        xmlLayoutOrientation = binding.imgOrientation;
        showXmlTab = shouldShowXmlTab();
        viewPager = binding.viewpager;
        viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager());
        viewPager.setAdapter(viewPagerAdapter);
        viewPager.setOffscreenPageLimit(3);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {

            @Override
            public void onPageScrollStateChanged(int state) {
            }

            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                if (isEventTab(currentTabNumber)) {
                    if (eventTabAdapter != null) {
                        eventTabAdapter.c();
                    }
                } else if (isComponentTab(currentTabNumber) && componentTabAdapter != null) {
                    componentTabAdapter.unselectAll();
                }
                if (isXmlTab(position)) {
                    if (xmlLayoutOrientation != null) {
                        xmlLayoutOrientation.setImageResource(R.drawable.ic_mtrl_screen);
                    }
                } else if (isEventTab(position)) {
                    xmlLayoutOrientation.setImageResource(R.drawable.ic_mtrl_code);
                    if (eventTabAdapter != null) {
                        eventTabAdapter.refreshEvents();
                    }
                } else {
                    xmlLayoutOrientation.setImageResource(R.drawable.ic_mtrl_code);
                    if (componentTabAdapter != null) {
                        componentTabAdapter.refreshData();
                    }
                }
                currentTabNumber = position;
                refresh();
                updateXmlToolsMenu(currentTabNumber);
                if (!isEventTab(currentTabNumber) && eventTabAdapter != null) {
                    eventTabAdapter.hideSearchKeyboard();
                }
                invalidateOptionsMenu();
            }
        });
        viewPagerAdapter.notifyDataSetChanged();
        binding.tabLayout.setupWithViewPager(viewPager);

        IntentFilter filter = new IntentFilter(BuildTask.ACTION_CANCEL_BUILD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(buildCancelReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(buildCancelReceiver, filter);
        }
        buildCancelReceiverRegistered = true;

        fProgress = new FloatingProgressWindow();
    }

    private boolean isDebugApkExists() {
        if (q != null) {
            return FileUtil.isExistFile(q.finalToInstallApkPath);
        }
        return false;
    }

    private void updateBottomMenu() {
        if (bottomMenu != null) {
            handler.post(() -> {
                bottomMenu.findItem(2).setVisible(q != null && FileUtil.isExistFile(q.projectMyscPath));
                var isDebugApkExists = isDebugApkExists();
                bottomMenu.findItem(4).setVisible(isDebugApkExists);
                bottomMenu.findItem(6).setVisible(isDebugApkExists);
                updateXmlToolsMenu(currentTabNumber);
            });
        }
    }

    private void updateXmlToolsMenu(int position) {
        if (bottomMenu == null) return;
        MenuItem previewItem = bottomMenu.findItem(10);
        MenuItem fixItem = bottomMenu.findItem(11);
        boolean visible = isXmlTab(position);
        if (previewItem != null) previewItem.setVisible(visible);
        if (fixItem != null) fixItem.setVisible(visible);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (buildCancelReceiverRegistered) {
            unregisterReceiver(buildCancelReceiver);
            buildCancelReceiverRegistered = false;
        }
        if (fProgress != null) {
            fProgress.exit();
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        maybeShowFloatingBuildProgress();
    }

    private void maybeShowFloatingBuildProgress() {
        if (currentBuildTask != null
                && !currentBuildTask.canceled
                && !currentBuildTask.isBuildFinished
                && ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_BACKGROUND_BUILDING)
                && Settings.canDrawOverlays(getApplicationContext())) {
            fProgress.start(getApplicationContext());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.design_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.design_option_menu_search);
        if (searchItem != null) {
            searchItem.setVisible(isEventTab(currentTabNumber));
        }
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem searchItem = menu.findItem(R.id.design_option_menu_search);
        if (searchItem != null) {
            searchItem.setVisible(isEventTab(currentTabNumber));
            updateSearchMenuItem(searchItem);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    private void updateSearchMenuItem(MenuItem item) {
        boolean expanded = eventTabAdapter != null && eventTabAdapter.isSearchBarVisible();
        item.setIcon(expanded ? R.drawable.ic_mtrl_close : R.drawable.ic_mtrl_search);
        item.setTitle(expanded ? R.string.common_word_close : R.string.logic_search_events);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.design_actionbar_titleopen_drawer) {
            if (!drawer.isDrawerOpen(GravityCompat.END)) {
                drawer.openDrawer(GravityCompat.END);
            }
        } else if (itemId == R.id.design_option_menu_title_save_project) {
            saveProject();
        } else if (itemId == R.id.design_option_menu_search) {
            if (eventTabAdapter != null) {
                eventTabAdapter.toggleSearchBar();
                updateSearchMenuItem(item);
                invalidateOptionsMenu();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        k();

        HashMap<String, Object> projectInfo = lC.b(sc_id);
        getSupportActionBar().setTitle(MapUtils.c(projectInfo, "my_ws_name"));
        q = new yq(getApplicationContext(), wq.d(sc_id), projectInfo);

        try {
            ProjectLoader projectLoader = new ProjectLoader(this, savedInstanceState);
            projectLoader.execute();
        } catch (Exception e) {
            crashlytics.log("ProjectLoader failed");
            crashlytics.recordException(e);
        } finally {
            SystemLogPrinter.stop();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isStoragePermissionGranted()) {
            finish();
            return;
        }

        long freeMegabytes = DeviceUtils.c();
        if (freeMegabytes < 100L && freeMegabytes > 0L) {
            warnAboutInsufficientStorageSpace();
        }

        if (fProgress != null) {
            fProgress.stop();
        }

        if (viewPager != null && projectFile != null) {
            if (syncTabsWithSetContentView()) {
                refresh();
            }
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", sc_id);
        super.onSaveInstanceState(outState);
        if (!isStoragePermissionGranted()) {
            finish();
            return;
        }

        if (!B) {
            if (viewTabAdapter != null) {
                viewTabAdapter.saveNow(false);
            }
            UnsavedChangesSaver unsavedChangesSaver = new UnsavedChangesSaver(this);
            unsavedChangesSaver.execute();
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.file_name_container) {
            if (isXmlTab(viewPager.getCurrentItem())) {
                showAvailableViews();
            } else {
                showAvailableJavaFiles();
            }
        }
    }

    /**
     * Show a dialog asking about saving the project before quitting.
     */
    private void showSaveBeforeQuittingDialog() {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this);
        dialog.setTitle(R.string.design_quit_title_exit_projet);
        dialog.setIcon(R.drawable.ic_mtrl_exit);
        dialog.setMessage(R.string.design_quit_message_confirm_save);
        dialog.setPositiveButton(R.string.design_quit_button_save_and_exit, (v, which) -> {
            if (!UiUtils.a()) {
                v.dismiss();
                try {
                    saveChangesAndCloseProject();
                } catch (Exception e) {
                    crashlytics.recordException(e);
                    h();
                }
            }
        });
        dialog.setNegativeButton(R.string.common_word_exit, (v, which) -> {
            if (!UiUtils.a()) {
                v.dismiss();
                try {
                    k();
                    DiscardChangesProjectCloser discardChangesProjectCloser = new DiscardChangesProjectCloser(this);
                    discardChangesProjectCloser.execute();
                } catch (Exception e) {
                    crashlytics.recordException(e);
                    h();
                }
            }
        });
        dialog.setNeutralButton(R.string.common_word_cancel, null);
        dialog.show();
    }

    /**
     * Show a dialog warning the user about low free space.
     */
    private void warnAboutInsufficientStorageSpace() {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this);
        dialog.setTitle(R.string.common_word_warning);
        dialog.setIcon(R.drawable.break_warning_96_red);
        dialog.setMessage(R.string.common_message_insufficient_storage_space);
        dialog.setPositiveButton(R.string.common_word_ok, null);
        dialog.show();
    }

    private void askIfToRestoreOldUnsavedProjectData() {
        B = true;
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this);
        dialog.setIcon(R.drawable.ic_mtrl_history);
        dialog.setTitle(R.string.design_restore_data_title);
        dialog.setMessage(R.string.design_restore_data_message_confirm);
        dialog.setPositiveButton(R.string.common_word_restore, (v, which) -> {
            if (!UiUtils.a()) {
                boolean g = jC.c(sc_id).g();
                boolean g2 = jC.b(sc_id).g();
                boolean q = jC.d(sc_id).q();
                boolean d = jC.a(sc_id).d();
                boolean c = jC.a(sc_id).c();
                if (g) {
                    jC.c(sc_id).h();
                }
                if (g2) {
                    jC.b(sc_id).h();
                }
                if (q) {
                    jC.d(sc_id).r();
                }
                if (d) {
                    jC.a(sc_id).h();
                }
                if (c) {
                    jC.a(sc_id).f();
                }
                if (g) {
                    jC.b(sc_id).a(jC.c(sc_id));
                    jC.a(sc_id).a(jC.c(sc_id).d());
                }
                if (g2 || g) {
                    jC.a(sc_id).a(jC.b(sc_id));
                }
                if (q) {
                    jC.a(sc_id).c(jC.d(sc_id));
                    jC.a(sc_id).a(jC.d(sc_id));
                }
                refresh();
                B = false;
                v.dismiss();
            }
        });
        dialog.setNegativeButton(R.string.common_word_no, (v, which) -> {
            B = false;
            v.dismiss();
        });
        dialog.setCancelable(false);
        dialog.show();
    }

    private void showCurrentActivitySrcCode() {
        if (projectFile == null) return;
        k();
        new Thread(() -> {
            var filename = Helper.getText(fileName);
            var code = new yq(getApplicationContext(), sc_id).getFileSrc(filename, jC.b(sc_id), jC.a(sc_id), jC.c(sc_id));
            runOnUiThread(() -> {
                if (isFinishing()) return;
                h();
                if (code.isEmpty()) {
                    AndroidXUtil.toast(Helper.getResString(R.string.design_failed_to_generate_source));
                    return;
                }
                var scheme = filename.endsWith(".xml") ? CodeViewerActivity.SCHEME_XML
                        : (filename.endsWith(".kt") || filename.endsWith(".kts"))
                        ? CodeViewerActivity.SCHEME_KOTLIN : CodeViewerActivity.SCHEME_JAVA;
                launchActivity(CodeViewerActivity.class, null, new Pair<>("code", code), new Pair<>("sc_id", sc_id), new Pair<>("scheme", scheme));
            });
        }).start();
    }

    private void showAvailableJavaFiles() {
        var dialog = new MaterialAlertDialogBuilder(this).create();
        dialog.setTitle(R.string.design_file_selector_title_java);
        dialog.setIcon(R.drawable.ic_mtrl_java);
        FileSelectorPopupSelectJavaBinding popupBinding = FileSelectorPopupSelectJavaBinding.inflate(getLayoutInflater());
        RecyclerView recyclerView = popupBinding.fileList;
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext(), RecyclerView.VERTICAL, false));
        var adapter = new JavaFileAdapter(sc_id);
        adapter.setOnItemClickListener(projectFileBean -> {
            projectFile = projectFileBean;
            syncTabsWithSetContentView();
            refreshFileSelector();
            if (isXmlTab(viewPager.getCurrentItem())) {
                refreshViewTabAdapter();
            }
            refreshEventTabAdapter();
            refreshComponentTabAdapter();
            dialog.dismiss();
        });
        recyclerView.setAdapter(adapter);
        dialog.setView(popupBinding.getRoot());
        dialog.show();
    }

    private void showAvailableViews() {
        Intent intent = new Intent(getApplicationContext(), ViewSelectorActivity.class);
        intent.putExtra("sc_id", sc_id);
        String currentXml = Jx.getEffectiveXmlName(sc_id, projectFile);
        if (currentXml == null || currentXml.isEmpty()) {
            currentXml = projectFile.getXmlName();
        }
        intent.putExtra("current_xml", currentXml);
        intent.putExtra("is_custom_view", projectFile.fileType == 1 || projectFile.fileType == 2);
        changeOpenFile.launch(intent);
    }

    /**
     * Opens {@link LogReaderActivity}.
     */
    void toLogReader() {
        Intent intent = new Intent(getApplicationContext(), LogReaderActivity.class);
        intent.putExtra(LogReaderActivity.EXTRA_REMOTE, new RemoteDebugSettings(this).isRemote(sc_id));
        intent.putExtra("package_name", q.packageName);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("sc_id", sc_id);
        startActivity(intent);
    }

    private void toRemoteDebug() {
        Intent intent = new Intent(this, RemoteDebugActivity.class);
        intent.putExtra("sc_id", sc_id);
        intent.putExtra("package_name", q.packageName);
        startActivity(intent);
    }

    /**
     * Opens {@link ManageCollectionActivity}.
     */
    void toCollectionManager() {
        launchActivity(ManageCollectionActivity.class, openCollectionManager);
    }

    /**
     * Opens the plain-text {@code AndroidManifest.xml} in the code editor.
     */
    void toAndroidManifestManager() {
        if (projectFile == null) return;
        k();
        new Thread(() -> {
            Exception error = null;
            try {
                new yq(getApplicationContext(), sc_id).ensureProjectManifest();
            } catch (Exception e) {
                error = e;
            }
            Exception finalError = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                h();
                if (finalError != null) {
                    LogUtil.e("DesignActivity", "Failed to prepare AndroidManifest.xml", finalError);
                    AndroidXUtil.toastError(Helper.getResString(R.string.design_failed_to_generate_source));
                    return;
                }
                Intent intent = new Intent(getApplicationContext(), SrcCodeEditor.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                intent.putExtra("sc_id", sc_id);
                intent.putExtra("content", ProjectManifest.getManifestFile(sc_id).getAbsolutePath());
                intent.putExtra("title", ProjectManifest.FILE_NAME);
                intent.putExtra("xml", "");
                startActivity(intent);
            });
        }).start();
    }

    /**
     * Opens {@link ManageAppCompatActivity}.
     */
    void toAppCompatInjectionManager() {
        if (projectFile == null) return;
        launchActivity(ManageAppCompatActivity.class, null, new Pair<>("file_name", projectFile.getXmlName()));
    }

    /**
     * Opens {@link ManageAssetsActivity}.
     */
    void toAssetManager() {
        launchActivity(ManageAssetsActivity.class, null);
    }

    /**
     * Shows a {@link CustomBlocksDialog}.
     */
    void toCustomBlocksViewer() {
        new CustomBlocksDialog().show(this, sc_id);
    }

    /**
     * Opens {@link ManageJavaActivity}.
     */
    void toJavaManager() {
        launchActivity(ManageJavaActivity.class, null, new Pair<>("pkgName", q.packageName));
    }

    /**
     * Opens {@link ManagePermissionActivity}.
     */
    void toPermissionManager() {
        launchActivity(ManagePermissionActivity.class, null);
    }

    /**
     * Opens the unified code shrinking and obfuscation screen.
     */
    void toCodeShrinkingManager() {
        launchActivity(CodeShrinkingActivity.class, null);
    }

    /**
     * Opens {@link ManageResourceActivity}.
     */
    void toResourceManager() {
        launchActivity(ManageResourceActivity.class, openResourcesManager);
    }

    /**
     * Opens {@link ResourcesEditorActivity}.
     */
    void toResourceEditor() {
        launchActivity(ResourcesEditorActivity.class, openResourcesManager);
    }

    /**
     * Opens {@link ManageFontActivity}.
     */
    void toFontManager() {
        launchActivity(ManageFontActivity.class, null);
    }

    /**
     * Opens {@link ManageImageActivity}.
     */
    void toImageManager() {
        launchActivity(ManageImageActivity.class, openImageManager);
    }

    /**
     * Opens {@link ManageLibraryActivity}.
     */
    void toLibraryManager() {
        launchActivity(ManageLibraryActivity.class, openLibraryManager);
    }

    /**
     * Opens {@link ManageViewActivity}.
     */
    void toViewManager() {
        launchActivity(ManageViewActivity.class, openViewManager);
    }

    /**
     * Opens {@link ManageSoundActivity}.
     */
    void toSoundManager() {
        launchActivity(ManageSoundActivity.class, null);
    }

    /**
     * Opens {@link SrcViewerActivity}.
     */
    void toSourceCodeViewer() {
        launchActivity(SrcViewerActivity.class, null, new Pair<>("current", Helper.getText(fileName)));
    }

    /**
     * Opens {@link ManageXMLCommandActivity}.
     */
    void toXMLCommandManager() {
        launchActivity(ManageXMLCommandActivity.class, null);
    }

    @SafeVarargs
    private void launchActivity(Class<? extends Activity> toLaunch, ActivityResultLauncher<Intent> optionalLauncher, Pair<String, String>... extras) {
        Intent intent = new Intent(getApplicationContext(), toLaunch);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("sc_id", sc_id);
        for (Pair<String, String> extra : extras) {
            intent.putExtra(extra.first, extra.second);
        }

        if (optionalLauncher == null) {
            startActivity(intent);
        } else {
            optionalLauncher.launch(intent);
        }
    }

    private abstract static class BaseTask {
        protected final WeakReference<DesignActivity> activityRef;

        protected BaseTask(DesignActivity activity) {
            activityRef = new WeakReference<>(activity);
        }

        protected DesignActivity getActivity() {
            return activityRef.get();
        }
    }

    private static class BuildTask extends BaseTask implements BuildProgressReceiver {
        private final RemoteDeviceTarget runTarget;
        public static final String ACTION_CANCEL_BUILD = "com.besome.sketch.design.ACTION_CANCEL_BUILD";
        private static final String CHANNEL_ID = "build_notification_channel";
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();
        private final NotificationManager notificationManager;
        private final int notificationId = 1;
        private final MaterialButton btnRun;
        private final MaterialButton btnOptions;
        private final LinearLayout progressContainer;
        private final TextView progressText;
        private final LinearProgressIndicator progressBar;
        public volatile boolean canceled;
        private volatile boolean isBuildFinished;
        private boolean isShowingNotification = false;
        private FloatingProgressWindow fProgress;
    private boolean buildCancelReceiverRegistered;

        public BuildTask(DesignActivity activity, RemoteDeviceTarget runTarget) {
            super(activity);
            this.runTarget = runTarget;
            notificationManager = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
            btnRun = activity.btnRun;
            btnOptions = activity.btnOptions;
            progressContainer = activity.binding.progressContainer;
            progressText = activity.binding.progressText;
            progressBar = activity.binding.progress;
            fProgress = activity.fProgress;
        }

        public void execute() {
            onPreExecute();
            executorService.execute(this::doInBackground);
        }

        private void onPreExecute() {
            DesignActivity activity = getActivity();
            if (activity == null) return;

            activity.runOnUiThread(() -> {
                updateRunButton(true);
                activity.r.a("P1I10", true);
                activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

                maybeShowNotification();
            });
        }

        private void doInBackground() {
            DesignActivity activity = getActivity();
            if (activity == null) return;
            FileUtil.buildInFlight = true;

            try {
                var q = activity.q;
                var sc_id = DesignActivity.sc_id;
                onProgress(Helper.getResString(R.string.design_progress_deleting_temp_files), 1);
                FileUtil.deleteFile(q.projectMyscPath);

                q.c(activity.getApplicationContext());
                q.a();
                q.a(activity.getApplicationContext(), wq.e("600"));
                if (MapUtils.a(lC.b(sc_id), "custom_icon")) {
                    q.aa(wq.e() + File.separator + sc_id + File.separator + "mipmaps");
                    if (MapUtils.a(lC.b(sc_id), "isIconAdaptive", false)) {
                        q.createLauncherIconXml("""
                                <?xml version="1.0" encoding="utf-8"?>
                                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android" >
                                <background android:drawable="@mipmap/ic_launcher_background"/>
                                <foreground android:drawable="@mipmap/ic_launcher_foreground"/>
                                <monochrome android:drawable="@mipmap/ic_launcher_monochrome"/>
                                </adaptive-icon>""");
                    } else {
                        q.a(wq.e() + File.separator + sc_id + File.separator + "icon.png");
                    }
                }

                onProgress(Helper.getResString(R.string.design_progress_generating_source), 2);
                kC kC = jC.d(sc_id);
                kC.b(q.resDirectoryPath + File.separator + "drawable-xhdpi");
                kC = jC.d(sc_id);
                kC.c(q.resDirectoryPath + File.separator + "raw");
                kC = jC.d(sc_id);
                kC.a(q.assetsPath + File.separator + "fonts");

                ProjectBuilder builder = new ProjectBuilder(this, activity.getApplicationContext(), q);

                var fileManager = jC.b(sc_id);
                var dataManager = jC.a(sc_id);
                var libraryManager = jC.c(sc_id);
                q.a(libraryManager, fileManager, dataManager);
                builder.buildBuiltInLibraryInformation();
                q.b(fileManager, dataManager, libraryManager, builder.getBuiltInLibraryManager());
                q.f();
                q.e();

                builder.maybeExtractAapt2();
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_extracting_builtin_libs), 3);
                BuiltInLibraries.extractCompileAssets(this);
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_aapt2_running), 8);
                builder.compileResources();
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_generating_view_binding), 11);
                builder.generateViewBinding();
                if (canceled) {
                    return;
                }

                KotlinCompilerBridge.compileKotlinCodeIfPossible(this, builder);
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_java_compiling), 13);
                builder.compileJavaCode();
                if (canceled) {
                    return;
                }

                StringfogHandler stringfogHandler = new StringfogHandler(sc_id);
                stringfogHandler.start(this, builder);
                if (canceled) {
                    return;
                }

                ProguardHandler proguardHandler = new ProguardHandler(sc_id);
                proguardHandler.start(this, builder);
                if (canceled) {
                    return;
                }

                onProgress(builder.getDxRunningText(), 17);
                builder.createDexFilesFromClasses();
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_merging_dex), 18);
                builder.getDexFilesReady();
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_building_apk), 19);
                builder.buildApk();
                if (canceled) {
                    return;
                }

                onProgress(Helper.getResString(R.string.design_progress_signing_apk), 20);
                builder.signDebugApk();
                if (canceled) {
                    return;
                }

                activity.runOnUiThread(() -> AnalyticsHelper.logExportProject(activity, "debug_apk", activity.sc_id, true));
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) activity.installBuiltApk(runTarget);
                });
                DB storagePrefs = new DB(activity.getApplicationContext(), StorageConstants.NAME);
                if (storagePrefs.c(StorageConstants.AUTO_DELETE_ENABLED)
                        && storagePrefs.d(StorageConstants.AUTO_DELETE_AFTER_DAYS) == StorageConstants.BUILD_SUCCESS) {
                    FileUtil.cleanMyScKeepApk(sc_id, activity.q.finalToInstallApkPath);
                    FileUtil.deleteAllCacheFiles(activity.getCacheDir());
                }
                isBuildFinished = true;
            } catch (MissingFileException e) {
                activity.runOnUiThread(() -> AnalyticsHelper.logExportProject(activity, "debug_apk", activity.sc_id, false));
                isBuildFinished = true;
                activity.runOnUiThread(() -> {
                    boolean isMissingDirectory = e.isMissingDirectory();

                    MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(activity);
                    if (isMissingDirectory) {
                        dialog.setTitle(R.string.title_missing_directory_detected);
                        dialog.setMessage(Helper.getResString(R.string.design_missing_directory_message, e.getMissingFile().getAbsolutePath()));
                        dialog.setNeutralButton(R.string.common_word_create, (v, which) -> {
                            v.dismiss();
                            if (!e.getMissingFile().mkdirs()) {
                                AndroidXUtil.toastError(Helper.getResString(R.string.design_failed_to_create_directories));
                            }
                        });
                    } else {
                        dialog.setTitle(R.string.title_missing_file_detected);
                        dialog.setMessage(Helper.getResString(R.string.design_missing_file_message, e.getMissingFile().getAbsolutePath()));
                    }
                    dialog.setPositiveButton(R.string.common_word_dismiss, null);
                    if (!activity.isFinishing() && !activity.isDestroyed()) dialog.show();
                });
            } catch (zy zy) {
                activity.runOnUiThread(() -> AnalyticsHelper.logExportProject(activity, "debug_apk", activity.sc_id, false));
                isBuildFinished = true;
                activity.saveCompileLog(zy.getMessage());
                activity.runOnUiThread(activity::showCompileErrorSnackbar);
            } catch (Throwable tr) {
                activity.runOnUiThread(() -> AnalyticsHelper.logExportProject(activity, "debug_apk", activity.sc_id, false));
                isBuildFinished = true;
                LogUtil.e("DesignActivity$BuildTask", "Failed to build project", tr);
                activity.saveCompileLog(Log.getStackTraceString(tr));
                activity.runOnUiThread(activity::showCompileErrorSnackbar);
            } finally {
                activity.runOnUiThread(this::onPostExecute);
            }
        }

        @Override
        public void onProgress(String progress, int step) {
            int totalSteps = 20;

            DesignActivity activity = getActivity();
            if (activity == null) return;

            activity.runOnUiThread(() -> {
                progressBar.setIndeterminate(step == -1);
                if (!canceled) {
                    updateNotification(progress + " (" + step + " / " + totalSteps + ")");
                }
                progressText.setText(progress);
                var progressInt = (step * 100) / totalSteps;
                progressBar.setProgress(progressInt, true);
                Log.d("DesignActivity$BuildTask", step + " / " + totalSteps);
            });

            fProgress.updateProgress(step);
        }

        private void onPostExecute() {
            FileUtil.buildInFlight = false;
            DesignActivity activity = getActivity();
            if (activity == null) return;
            fProgress.stop();
            activity.runOnUiThread(() -> {
                if (!activity.isDestroyed()) {
                    if (isShowingNotification) {
                        notificationManager.cancel(notificationId);
                        isShowingNotification = false;
                    }
                    updateRunButton(false);
                    activity.updateBottomMenu();
                    activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }

        public void cancelBuild() {
            canceled = true;
            onProgress(Helper.getResString(R.string.design_progress_canceling_build), -1);
            if (isShowingNotification) {
                notificationManager.cancel(notificationId);
                isShowingNotification = false;
            }
            DesignActivity activity = getActivity();
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    btnRun.setEnabled(false);
                });
            }
            fProgress.stop();
        }

        private void maybeShowNotification() {
            DesignActivity activity = getActivity();
            if (activity == null) return;

            if (!isShowingNotification) {
                createNotificationChannelIfNeeded();

                NotificationCompat.Builder builder = new NotificationCompat.Builder(activity, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_mtrl_code)
                        .setContentTitle(Helper.getResString(R.string.design_building_project))
                        .setContentText(Helper.getResString(R.string.design_starting_build))
                        .setOngoing(true)
                        .setProgress(0, 0, true)
                        .addAction(R.drawable.ic_cancel_white_96dp, Helper.getResString(R.string.design_cancel_build), getCancelPendingIntent());

                notificationManager.notify(notificationId, builder.build());
                isShowingNotification = true;
            }
        }

        private void updateNotification(String progress) {
            DesignActivity activity = getActivity();
            if (activity == null) return;

            NotificationCompat.Builder builder = new NotificationCompat.Builder(activity, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_mtrl_code)
                    .setContentTitle(Helper.getResString(R.string.design_building_project))
                    .setContentText(progress)
                    .setOngoing(true)
                    .setProgress(0, 0, true)
                    .addAction(R.drawable.ic_cancel_white_96dp, Helper.getResString(R.string.design_cancel_build), getCancelPendingIntent());

            notificationManager.notify(notificationId, builder.build());
        }

        private PendingIntent getCancelPendingIntent() {
            DesignActivity activity = getActivity();
            if (activity == null) return null;

            Intent cancelIntent = new Intent(BuildTask.ACTION_CANCEL_BUILD);
            return PendingIntent.getBroadcast(activity, 0, cancelIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }

        private void createNotificationChannelIfNeeded() {
            DesignActivity activity = getActivity();
            if (activity == null) return;

            CharSequence name = Helper.getResString(R.string.design_build_notifications);
            String description = Helper.getResString(R.string.design_build_notifications_description);
            int importance = NotificationManager.IMPORTANCE_LOW;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            notificationManager.createNotificationChannel(channel);
        }

        private void updateRunButton(boolean isRunning) {
            var context = getActivity();
            btnRun.setEnabled(true);
            btnRun.setBackgroundTintList(ColorStateList.valueOf(ThemeUtils.getColor(context, isRunning ? R.attr.colorErrorContainer : R.attr.colorPrimary)));
            btnRun.setIcon(ContextCompat.getDrawable(context, isRunning ? R.drawable.ic_mtrl_stop : R.drawable.ic_mtrl_run));
            btnRun.setIconTint(ColorStateList.valueOf(ThemeUtils.getColor(context, isRunning ? R.attr.colorOnErrorContainer : R.attr.colorSurfaceContainerLowest)));
            btnRun.setTextColor(ColorStateList.valueOf(ThemeUtils.getColor(context, isRunning ? R.attr.colorOnErrorContainer : R.attr.colorSurfaceContainerLowest)));
            btnRun.setText(isRunning ? R.string.design_stop : R.string.common_word_run);
            btnOptions.setEnabled(!isRunning);
            progressContainer.setVisibility(isRunning ? View.VISIBLE : View.GONE);
        }
    }

    private static class ProjectLoader extends BaseTask {
        private final Bundle savedInstanceState;
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();

        public ProjectLoader(DesignActivity activity, Bundle savedInstanceState) {
            super(activity);
            this.savedInstanceState = savedInstanceState;
        }

        public void execute() {
            getActivity().k();
            executorService.execute(this::doInBackground);
        }

        private void doInBackground() {
            DesignActivity activity = getActivity();
            if (activity != null) {
                activity.loadProject(savedInstanceState != null);
                activity.runOnUiThread(() -> {
                    activity.updateBottomMenu();
                    activity.refresh();
                    activity.h();
                    if (savedInstanceState == null) {
                        activity.checkForUnsavedProjectData();
                    }
                });
            }
        }
    }

    private static class DiscardChangesProjectCloser extends BaseTask {
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();

        public DiscardChangesProjectCloser(DesignActivity activity) {
            super(activity);
        }

        public void execute() {
            getActivity().k();
            executorService.execute(this::doInBackground);
        }

        private void doInBackground() {
            DesignActivity activity = getActivity();
            if (activity != null) {
                var sc_id = DesignActivity.sc_id;
                jC.d(sc_id).v();
                jC.d(sc_id).w();
                jC.d(sc_id).u();
                activity.runOnUiThread(() -> {
                    activity.h();
                    activity.finish();
                });
            }
        }
    }

    private static class ProjectSaver extends BaseTask {
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();

        public ProjectSaver(DesignActivity activity) {
            super(activity);
        }

        public void execute() {
            getActivity().k();
            executorService.execute(this::doInBackground);
        }

        private void doInBackground() {
            DesignActivity activity = getActivity();
            if (activity != null) {
                var sc_id = DesignActivity.sc_id;
                jC.d(sc_id).a();
                jC.b(sc_id).m();
                jC.a(sc_id).j();
                jC.d(sc_id).x();
                activity.saveVersionCodeInformationToProject();
                jC.d(sc_id).f();
                jC.d(sc_id).g();
                jC.d(sc_id).e();
                activity.runOnUiThread(() -> {
                    bB.a(activity.getApplicationContext(), Helper.getResString(R.string.common_message_complete_save), bB.TOAST_NORMAL).show();
                    activity.h();
                });
            }
        }
    }

    private static class SaveChangesProjectCloser extends BaseTask {
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();

        public SaveChangesProjectCloser(DesignActivity activity) {
            super(activity);
        }

        public void execute() {
            getActivity().k();
            executorService.execute(this::doInBackground);
        }

        private void doInBackground() {
            DesignActivity activity = getActivity();
            if (activity != null) {
                var sc_id = DesignActivity.sc_id;
                jC.d(sc_id).a();
                jC.b(sc_id).m();
                jC.a(sc_id).j();
                jC.d(sc_id).x();
                jC.c(sc_id).l();
                jC.d(sc_id).h();
                activity.saveVersionCodeInformationToProject();
                activity.runOnUiThread(() -> {
                    bB.a(activity.getApplicationContext(), Helper.getResString(R.string.common_message_complete_save), bB.TOAST_NORMAL).show();
                    activity.h();
                    activity.finish();
                });
            }
        }
    }

    private static class UnsavedChangesSaver extends BaseTask {
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();

        public UnsavedChangesSaver(DesignActivity activity) {
            super(activity);
        }

        public void execute() {
            executorService.execute(this::doInBackground);
        }

        private void doInBackground() {
            DesignActivity activity = getActivity();
            if (activity != null) {
                eC ecInstance = jC.a(sc_id);
                synchronized (ecInstance) {
                    ecInstance.k();
                }
            }
        }
    }

    private class ViewPagerAdapter extends FragmentStatePagerAdapter {
        private final String xmlLabel;
        private final String eventLabel;
        private final String componentLabel;

        public ViewPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
            xmlLabel = Helper.getResString(R.string.common_word_xml);
            eventLabel = Helper.getResString(R.string.property_group_event);
            componentLabel = Helper.getResString(R.string.common_word_component);
        }

        @Override
        public int getCount() {
            return showXmlTab ? 3 : 2;
        }

        @Override
        public int getItemPosition(@NonNull Object object) {
            return POSITION_NONE;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            if (isXmlTab(position)) {
                return xmlLabel;
            }
            return isEventTab(position) ? eventLabel : componentLabel;
        }

        @Override
        @NonNull
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            Fragment fragment = (Fragment) super.instantiateItem(container, position);
            if (isXmlTab(position)) {
                viewTabAdapter = (XmlEditorFragment) fragment;
            } else if (isEventTab(position)) {
                eventTabAdapter = (rs) fragment;
            } else {
                componentTabAdapter = (br) fragment;
            }

            return fragment;
        }

        @Override
        @NonNull
        public Fragment getItem(int position) {
            if (isXmlTab(position)) {
                return new XmlEditorFragment();
            }
            return isEventTab(position) ? new rs() : new br();
        }
    }
}
