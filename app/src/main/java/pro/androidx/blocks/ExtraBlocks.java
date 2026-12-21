package pro.androidx.blocks;

import android.util.Pair;

import com.besome.sketch.editor.LogicEditorActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pro.androidx.core.eC;
import pro.androidx.core.jC;
import pro.androidx.activities.tools.ConfigActivity;

public class ExtraBlocks {

    private final String eventName;
    private final String javaName;
    private final LogicEditorActivity logicEditor;
    private final eC projectDataManager;

    public ExtraBlocks(LogicEditorActivity logicEditor) {
        eventName = logicEditor.eventName;
        this.logicEditor = logicEditor;
        javaName = logicEditor.M.getJavaName();
        projectDataManager = jC.a(logicEditor.scId);
    }

    public static void extraBlocks(ArrayList<HashMap<String, Object>> arrayList) {
        arrayList.add(addBlock("caseStrAnd", " ", "", "case %s:", "#e1a92a", "case %s and"));
        arrayList.add(addBlock("caseNumAnd", " ", "", "case ((int)%s):", "#e1a92a", "case %d and"));
        arrayList.add(addBlock("continue", "f", "", "continue;", "#e1a92a", "continue"));
        arrayList.add(addBlock("isEmpty", "b", "", "%s.isEmpty()", "#e1a92a", "%s isEmpty"));
        arrayList.add(addBlock("fileutilcopydir", " ", "", "FileUtil.copyDir(%1$s, %2$s);", "#a1887f", "copy dir path %s to path %s"));
        arrayList.add(addBlock("instanceOfOperator", "b", "", "%1$s instanceof %2$s", "#e1a92a", "%s instanceOf %s"));
        arrayList.add(addBlock("checkViewVisibility", "b", "", "%s.getVisibility() == View.%s", "#4a6cd4", "visibility of %m.view equals %m.visible"));
        arrayList.add(addBlock("intentHasExtra", "b", "", "getIntent().hasExtra(%s)", "#2ca5e2", "Activity hasExtra key %s"));
        arrayList.add(addBlock("intentSetType", " ", "", "%s.setType(%s);", "#2ca5e2", "%m.intent setType %s"));
        arrayList.add(addBlock("intentRemoveExtra", " ", "", "%s.removeExtra(%s);", "#2ca5e2", "%m.intent removeExtra key %s"));
        arrayList.add(addBlock("fileContainsData", "b", "", "%1$s.contains(%2$s)", "#2ca5e2", "%m.file contains %s"));
        arrayList.add(addBlock("viewGetChildAt", "v", "View", "%1$s.getChildAt(%2$s)", "#4a6cd4", "%m.view getChildAt %d"));
        arrayList.add(addBlock("strParseInteger", "d", "", "Integer.parseInt(%s)", "#5cb722", "parse int %s"));
        arrayList.add(addBlock("stringSubSingle", "s", "", "%1$s.substring(%2$s)", "#5cb722", "%s subString %d"));
        arrayList.add(addBlock("webviewGetProgress", "d", "", "%1$s.getProgress()", "#4a6cd4", "%m.webview getProgress"));
        arrayList.add(addBlock("menuItemSetVisible", " ", "", "%1$s.setVisible(%2$s);", "#4a6cd4", "%m.MenuItem setVisible %b"));
        arrayList.add(addBlock("menuItemSetEnabled", " ", "", "%1$s.setEnabled(%2$s);", "#4a6cd4", "%m.MenuItem setEnabled %b"));
        arrayList.add(addBlock("menuFindItem", "v", "MenuItem", "menu.findItem(%s)", "#4a6cd4", "MenuItem findItem %s.inputOnly"));
        arrayList.add(addBlock("listAddAll", " ", "", "%1$s.addAll(%2$s);", "#cc5b22", "%m.listStr addAll from %m.list"));
        // File Blocks
        arrayList.add(addBlock("fileCanExecute", "b", "", "%s.canExecute()", "#a1887f", "%m.File canExecute"));
        arrayList.add(addBlock("fileCanRead", "b", "", "%s.canRead()", "#a1887f", "%m.File canRead"));
        arrayList.add(addBlock("fileCanWrite", "b", "", "%s.canWrite()", "#a1887f", "%m.File canWrite"));
        arrayList.add(addBlock("fileGetName", "s", "", "%s.getName()", "#a1887f", "%m.File getName"));
        arrayList.add(addBlock("fileGetParent", "s", "", "%s.getParent()", "#a1887f", "%m.File getParent"));
        arrayList.add(addBlock("fileGetPath", "s", "", "%s.getPath()", "#a1887f", "%m.File getPath"));
        arrayList.add(addBlock("fileIsHidden", "b", "", "%s.isHidden()", "#a1887f", "%m.File isHidden"));
        // Basically Command Block
        arrayList.add(addBlock("addPermission", " ", "", "", "#493F5A", "Permission Command Block: add %m.Permission"));
        arrayList.add(addBlock("removePermission", " ", "", "", "#493F5A", "Permission Command Block: remove %m.Permission"));
        arrayList.add(addBlock("addCustomVariable", " ", "", "", "#493F5A", "Custom Variable Block: add variable %s"));
        arrayList.add(addBlock("addInitializer", " ", "", "", "#493F5A", "Initializer Block: add initializer %s"));
        arrayList.add(addBlock("setContentView", " ", "", "", "#4a6cd4", "setContentView %m.layout"));
        //OtpView Blocks
        arrayList.add(addBlock("otpViewSetFieldCount", " ", "", "%1$s.setFieldCount(%2$s);", "#4a6cd4", "%m.otpview setFieldCount %d"));
        arrayList.add(addBlock("otpViewSetOTPText", " ", "", "%1$s.setOTPText(%2$s);", "#4a6cd4", "%m.otpview setOTPText %s"));
        arrayList.add(addBlock("otpViewGetOTPText", "s", "", "%1$s.getOTPText()", "#4a6cd4", "%m.otpview getOTPText"));
        arrayList.add(addBlock("otpViewSetOTPListener", "c", "", "%1$s.setOTPListener(new OTPListener() {\r\npublic void onOTPEntered(String _otp) {\r\n%2$s\r\n}\r\n});", "#4a6cd4", "%m.otpview onOTPEntered -> _otp"));
        //SignInButton Blocks
        arrayList.add(addBlock("signInButtonSetColorScheme", " ", "", "%1$s.setColorScheme(SignInButton.%2$s);", "#4a6cd4", "%m.signinbutton setColorScheme %m.SignButtonColor"));
        arrayList.add(addBlock("signInButtonSetSize", " ", "", "%1$s.setSize(SignInButton.%2$s);", "#4a6cd4", "%m.signinbutton setSize %m.SignButtonSize"));
        //Admob's AdView Blocks
        arrayList.add(addBlock("bannerAdViewLoadAd", " ", "", "{\r\nAdRequest adRequest = new AdRequest.Builder().build();\r\n%1$s.loadAd(adRequest);\r\n}", "#4a6cd4", "%m.adview load"));
        //RewardedVideoAd
        arrayList.add(addBlock("rewardedVideoAdLoad", " ", "", "RewardedAd.load(%2$s.this, _reward_ad_unit_id, new AdRequest.Builder().build(), _%1$s_rewarded_ad_load_callback);", "#2ca5e2", "%m.videoad load in %m.activity"));
        arrayList.add(addBlock("rewardedVideoAdShow", " ", "", "%1s.show(%2$s.this, _%1$s_on_user_earned_reward_listener);", "#2ca5e2", "%m.videoad show in %m.activity"));

        // ==================== PERMISSIONS ====================
        arrayList.add(addBlock("permissionCheckSelf", "b", "", "androidx.core.content.ContextCompat.checkSelfPermission(%s.this, %s) == android.content.pm.PackageManager.PERMISSION_GRANTED", "#493F5A", "%m.activity hasPermission %s"));
        arrayList.add(addBlock("permissionRequest", " ", "", "androidx.core.app.ActivityCompat.requestPermissions(%s.this, new String[]{ %s }, %d);", "#493F5A", "%m.activity requestPermission %s requestCode %d"));
        arrayList.add(addBlock("permissionShouldShow", "b", "", "androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(%s.this, %s)", "#493F5A", "%m.activity shouldShowRequestPermissionRationale %s"));

        // ==================== NOTIFICATIONS ====================
        arrayList.add(addBlock("notifyCreateChannel", " ", "", "{\r\nandroid.app.NotificationChannel channel = new android.app.NotificationChannel(%s, %s, android.app.NotificationManager.IMPORTANCE_DEFAULT);\r\nchannel.setDescription(%s);\r\nandroid.app.NotificationManager manager = getSystemService(android.app.NotificationManager.class);\r\nmanager.createNotificationChannel(channel);\r\n}", "#2ca5e2", "createNotificationChannel id %s name %s description %s"));
        arrayList.add(addBlock("notifyShow", " ", "", "{\r\nandroid.app.NotificationCompat.Builder builder = new android.app.NotificationCompat.Builder(%s.this, %s)\r\n        .setContentTitle(%s)\r\n        .setContentText(%s)\r\n        .setSmallIcon(android.R.drawable.ic_dialog_info)\r\n        .setAutoCancel(true);\r\nandroid.app.NotificationManagerCompat.from(%s.this).notify(%d, builder.build());\r\n}", "#2ca5e2", "%m.activity showNotification channel %s title %s text %s id %d"));
        arrayList.add(addBlock("notifyCancel", " ", "", "android.app.NotificationManagerCompat.from(%s.this).cancel(%d);", "#2ca5e2", "%m.activity cancelNotification id %d"));
        arrayList.add(addBlock("notifyCancelAll", " ", "", "android.app.NotificationManagerCompat.from(%s.this).cancelAll();", "#2ca5e2", "%m.activity cancelAllNotifications"));

        // ==================== INTENT / ACTIVITY ====================
        arrayList.add(addBlock("intentPutString", " ", "", "%s.putExtra(%s, %s);", "#2ca5e2", "%m.intent putExtra key %s value %s"));
        arrayList.add(addBlock("intentPutInt", " ", "", "%s.putExtra(%s, (int)%s);", "#2ca5e2", "%m.intent putExtra key %s value %d"));
        arrayList.add(addBlock("intentPutBoolean", " ", "", "%s.putExtra(%s, %s);", "#2ca5e2", "%m.intent putExtra key %s value %b"));
        arrayList.add(addBlock("intentGetString", "s", "", "getIntent().getStringExtra(%s)", "#2ca5e2", "getIntent getStringExtra key %s"));
        arrayList.add(addBlock("intentGetInt", "d", "", "getIntent().getIntExtra(%s, 0)", "#2ca5e2", "getIntent getIntExtra key %s"));
        arrayList.add(addBlock("intentGetBoolean", "b", "", "getIntent().getBooleanExtra(%s, false)", "#2ca5e2", "getIntent getBooleanExtra key %s"));
        arrayList.add(addBlock("intentHasString", "b", "", "getIntent().hasExtra(%s)", "#2ca5e2", "getIntent hasExtra key %s"));
        arrayList.add(addBlock("startActivityForResult", " ", "", "Intent intentForResult = new Intent(%s.this, %s.class);\r\nstartActivityForResult(intentForResult, %d);", "#2ca5e2", "%m.activity startActivityForResult %m.activity requestCode %d"));
        arrayList.add(addBlock("startActivityResult", " ", "", "Intent intent = new Intent();\r\nintent.putExtra(%s, %s);\r\nsetResult(android.app.Activity.RESULT_OK, intent);\r\nfinish();", "#2ca5e2", "setResult key %s value %s finish"));

        // ==================== SHARE ====================
        arrayList.add(addBlock("shareText", " ", "", "Intent share = new Intent(android.content.Intent.ACTION_SEND);\r\nshare.setType(\"text/plain\");\r\nshare.putExtra(android.content.Intent.EXTRA_TEXT, %s);\r\nstartActivity(Intent.createChooser(share, %s));", "#2ca5e2", "shareText %s subject %s"));
        arrayList.add(addBlock("shareFile", " ", "", "Intent shareFile = new Intent(android.content.Intent.ACTION_SEND);\r\nshareFile.setType(%s);\r\nshareFile.putExtra(android.content.Intent.EXTRA_STREAM, android.net.Uri.fromFile(new java.io.File(%s)));\r\nstartActivity(Intent.createChooser(shareFile, %s));", "#2ca5e2", "shareFile mime %s path %s chooser %s"));

        // ==================== CLIPBOARD ====================
        arrayList.add(addBlock("clipboardSetText", " ", "", "android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.CLIPBOARD_SERVICE);\r\nandroid.content.ClipData clip = android.content.ClipData.newPlainText(\"label\", %s);\r\nclipboard.setPrimaryClip(clip);", "#4a6cd4", "clipboard setText %s"));
        arrayList.add(addBlock("clipboardGetText", "s", "", "android.content.ClipboardManager clipboardGet = (android.content.ClipboardManager) getSystemService(android.content.CLIPBOARD_SERVICE);\r\nandroid.content.ClipData clipData = clipboardGet.getPrimaryClip();\r\nclipData != null && clipData.getItemCount() > 0 ? clipData.getItemAt(0).getText().toString() : \"\";", "#4a6cd4", "clipboard getText"));

        // ==================== VIBRATOR ====================
        arrayList.add(addBlock("vibrate", " ", "", "android.os.Vibrator vibrator = (android.os.Vibrator) getSystemService(android.content.Context.VIBRATOR_SERVICE);\r\nif (vibrator != null) vibrator.vibrate(%d);", "#2ca5e2", "vibrate milliseconds %d"));
        arrayList.add(addBlock("vibratePattern", " ", "", "android.os.Vibrator vibratorP = (android.os.Vibrator) getSystemService(android.content.Context.VIBRATOR_SERVICE);\r\nif (vibratorP != null) vibratorP.vibrate(new long[]{ %s }, -1);", "#2ca5e2", "vibratePattern pattern %s"));
        arrayList.add(addBlock("vibrateCancel", " ", "", "android.os.Vibrator vibratorC = (android.os.Vibrator) getSystemService(android.content.Context.VIBRATOR_SERVICE);\r\nif (vibratorC != null) vibratorC.cancel();", "#2ca5e2", "vibrate cancel"));

        // ==================== BATTERY / POWER ====================
        arrayList.add(addBlock("batteryLevel", "d", "", "{\r\nandroid.content.IntentFilter ifilter = new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED);\r\nandroid.content.Intent batteryStatus = registerReceiver(null, ifilter);\r\nint level = batteryStatus != null ? batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) : -1;\r\nint scale = batteryStatus != null ? batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) : -1;\r\n(level * 100) / scale;\r\n}", "#2ca5e2", "batteryLevel percent"));
        arrayList.add(addBlock("isCharging", "b", "", "{\r\nandroid.content.IntentFilter ifilterC = new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED);\r\nandroid.content.Intent batteryStatusC = registerReceiver(null, ifilterC);\r\nint status = batteryStatusC != null ? batteryStatusC.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) : -1;\r\nstatus == android.os.BatteryManager.BATTERY_STATUS_CHARGING || status == android.os.BatteryManager.BATTERY_STATUS_FULL;\r\n}", "#2ca5e2", "isCharging"));

        // ==================== LOCATION ====================
        arrayList.add(addBlock("locationLastKnown", "s", "", "{\r\nandroid.location.LocationManager lm = (android.location.LocationManager) getSystemService(android.content.Context.LOCATION_SERVICE);\r\nandroid.location.Location loc = lm != null ? lm.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER) : null;\r\nloc != null ? loc.getLatitude() + \",\" + loc.getLongitude() : \"\";\r\n}", "#2ca5e2", "getLastKnownLocation lat,long"));
        arrayList.add(addBlock("isLocationEnabled", "b", "", "{\r\nandroid.location.LocationManager lmE = (android.location.LocationManager) getSystemService(android.content.Context.LOCATION_SERVICE);\r\nlmE != null && lmE.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);\r\n}", "#2ca5e2", "isGpsEnabled"));

        // ==================== CAMERA ====================
        arrayList.add(addBlock("cameraOpen", " ", "", "Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);\r\nstartActivityForResult(cameraIntent, %d);", "#4a6cd4", "openCamera requestCode %d"));

        // ==================== STORAGE / FILES ====================
        arrayList.add(addBlock("fileExists", "b", "", "new java.io.File(%s).exists()", "#a1887f", "fileExists path %s"));
        arrayList.add(addBlock("fileDelete", " ", "", "new java.io.File(%s).delete();", "#a1887f", "deleteFile path %s"));
        arrayList.add(addBlock("fileMkdir", " ", "", "new java.io.File(%s).mkdirs();", "#a1887f", "makeDir path %s"));
        arrayList.add(addBlock("fileList", " ", "", "java.io.File[] filesList = new java.io.File(%s).listFiles();", "#a1887f", "listFiles path %s"));
        arrayList.add(addBlock("fileLength", "d", "", "new java.io.File(%s).length()", "#a1887f", "fileLength path %s"));
        arrayList.add(addBlock("fileLastModified", "d", "", "new java.io.File(%s).lastModified()", "#a1887f", "fileLastModified path %s"));

        // ==================== NETWORK / HTTP ====================
        arrayList.add(addBlock("httpGet", "s", "", "AndroidXUtil.httpGet(%s)", "#2ca5e2", "httpGET url %s"));
        arrayList.add(addBlock("httpPost", "s", "", "AndroidXUtil.httpPost(%s, %s)", "#2ca5e2", "httpPOST url %s body %s"));
        arrayList.add(addBlock("isNetworkConnected", "b", "", "AndroidXUtil.isConnected(getApplicationContext())", "#2ca5e2", "isNetworkConnected"));
        arrayList.add(addBlock("getExternalStorageState", "s", "", "android.os.Environment.getExternalStorageState()", "#a1887f", "getExternalStorageState"));

        // ==================== DATE / TIME ====================
        arrayList.add(addBlock("currentTimeMillis", "d", "", "System.currentTimeMillis()", "#5cb722", "currentTimeMillis"));
        arrayList.add(addBlock("currentTimeString", "s", "", "java.text.SimpleDateFormat.getDateTimeInstance().format(new java.util.Date())", "#5cb722", "currentDateTimeString"));
        arrayList.add(addBlock("formatDate", "s", "", "new java.text.SimpleDateFormat(%s).format(new java.util.Date(%d))", "#5cb722", "formatDate pattern %s timestamp %d"));
        arrayList.add(addBlock("sleep", " ", "", "try { Thread.sleep((long)%s); } catch (InterruptedException e) { e.printStackTrace(); }", "#5cb722", "sleep millis %d"));

        // ==================== MATH ====================
        arrayList.add(addBlock("mathRandom", "d", "", "(int)(Math.random() * (%s - %s + 1)) + %s", "#5cb722", "random between %d and %d"));
        arrayList.add(addBlock("mathRandomDouble", "d", "", "Math.random()", "#5cb722", "randomDouble 0-1"));
        arrayList.add(addBlock("mathRound", "d", "", "Math.round(%s)", "#5cb722", "round %s"));
        arrayList.add(addBlock("mathPow", "d", "", "(int)Math.pow(%s, %s)", "#5cb722", "pow %d ^ %d"));
        arrayList.add(addBlock("mathSqrt", "d", "", "(int)Math.sqrt(%s)", "#5cb722", "sqrt %s"));
        arrayList.add(addBlock("mathAbs", "d", "", "Math.abs(%s)", "#5cb722", "abs %s"));
        arrayList.add(addBlock("mathMin", "d", "", "Math.min(%s, %s)", "#5cb722", "min %d %d"));
        arrayList.add(addBlock("mathMax", "d", "", "Math.max(%s, %s)", "#5cb722", "max %d %d"));

        // ==================== STRING UTILITIES ====================
        arrayList.add(addBlock("strContains", "b", "", "%s.contains(%s)", "#5cb722", "%s contains %s"));
        arrayList.add(addBlock("strStartsWith", "b", "", "%s.startsWith(%s)", "#5cb722", "%s startsWith %s"));
        arrayList.add(addBlock("strEndsWith", "b", "", "%s.endsWith(%s)", "#5cb722", "%s endsWith %s"));
        arrayList.add(addBlock("strIndexOf", "d", "", "%s.indexOf(%s)", "#5cb722", "%s indexOf %s"));
        arrayList.add(addBlock("strLastIndexOf", "d", "", "%s.lastIndexOf(%s)", "#5cb722", "%s lastIndexOf %s"));
        arrayList.add(addBlock("strTrim", "s", "", "%s.trim()", "#5cb722", "%s trim"));
        arrayList.add(addBlock("strToUpperCase", "s", "", "%s.toUpperCase()", "#5cb722", "%s toUpperCase"));
        arrayList.add(addBlock("strToLowerCase", "s", "", "%s.toLowerCase()", "#5cb722", "%s toLowerCase"));
        arrayList.add(addBlock("strLength", "d", "", "%s.length()", "#5cb722", "%s length"));
        arrayList.add(addBlock("strCharAt", "s", "", "%s.substring(%d, %d + 1)", "#5cb722", "%s charAt %d"));
        arrayList.add(addBlock("strRepeat", "s", "", "new String(new char[%s]).replace(java.lang.String.valueOf((char)0), %s)", "#5cb722", "repeat %s times %s"));
        arrayList.add(addBlock("strJoin", "s", "", "android.text.TextUtils.join(%s, %s)", "#5cb722", "join %s with %s"));
        arrayList.add(addBlock("strIsNullOrEmpty", "b", "", "android.text.TextUtils.isEmpty(%s)", "#5cb722", "isNullOrEmpty %s"));
        arrayList.add(addBlock("strIsNullOrEmptyTrim", "b", "", "android.text.TextUtils.isEmpty(%s.trim())", "#5cb722", "isNullOrEmptyTrim %s"));

        // ==================== JSON ====================
        arrayList.add(addBlock("jsonPut", " ", "", "org.json.JSONObject %sJson = new org.json.JSONObject(%s);\r\n%sJson.put(%s, %s);", "#5cb722", "json %s put key %s value %s"));
        arrayList.add(addBlock("jsonGetString", "s", "", "new org.json.JSONObject(%s).optString(%s)", "#5cb722", "json %s getString key %s"));
        arrayList.add(addBlock("jsonGetInt", "d", "", "new org.json.JSONObject(%s).optInt(%s)", "#5cb722", "json %s getInt key %s"));
        arrayList.add(addBlock("jsonGetBoolean", "b", "", "new org.json.JSONObject(%s).optBoolean(%s)", "#5cb722", "json %s getBoolean key %s"));
        arrayList.add(addBlock("jsonArrayPut", " ", "", "org.json.JSONArray %sArr = new org.json.JSONArray(%s);\r\n%sArr.put(%s);", "#5cb722", "jsonArray %s put %s"));
        arrayList.add(addBlock("jsonArrayGetString", "s", "", "new org.json.JSONArray(%s).optString(%d)", "#5cb722", "jsonArray %s getString %d"));
        arrayList.add(addBlock("jsonArrayLength", "d", "", "new org.json.JSONArray(%s).length()", "#5cb722", "jsonArray %s length"));

        // ==================== DIALOGS ====================
        arrayList.add(addBlock("dialogAlertShow", " ", "", "new androidx.appcompat.app.AlertDialog.Builder(%s.this)\r\n        .setTitle(%s)\r\n        .setMessage(%s)\r\n        .setPositiveButton(%s, new android.content.DialogInterface.OnClickListener() {\r\n            public void onClick(android.content.DialogInterface dialog, int which) {\r\n                %s\r\n            }\r\n        })\r\n        .setNegativeButton(%s, null)\r\n        .show();", "#2ca5e2", "%m.activity alertDialog title %s message %s positive %s onClick negative %s"));
        arrayList.add(addBlock("dialogInputShow", " ", "", "final android.widget.EditText input = new android.widget.EditText(%s.this);\r\nnew androidx.appcompat.app.AlertDialog.Builder(%s.this)\r\n        .setTitle(%s)\r\n        .setView(input)\r\n        .setPositiveButton(%s, new android.content.DialogInterface.OnClickListener() {\r\n            public void onClick(android.content.DialogInterface dialog, int which) {\r\n                String inputValue = input.getText().toString();\r\n                %s\r\n            }\r\n        })\r\n        .show();", "#2ca5e2", "%m.activity inputDialog title %s positive %s onInput"));

        // ==================== LIST / MAP OPERATIONS ====================
        arrayList.add(addBlock("listContains", "b", "", "%s.contains(%s)", "#cc5b22", "%m.listStr contains %s"));
        arrayList.add(addBlock("listIndexOf", "d", "", "%s.indexOf(%s)", "#cc5b22", "%m.listStr indexOf %s"));
        arrayList.add(addBlock("listSize", "d", "", "%s.size()", "#cc5b22", "%m.list size"));
        arrayList.add(addBlock("listIsEmpty", "b", "", "%s.isEmpty()", "#cc5b22", "%m.list isEmpty"));
        arrayList.add(addBlock("listClear", " ", "", "%s.clear();", "#cc5b22", "%m.list clear"));
        arrayList.add(addBlock("listAdd", " ", "", "%s.add(%s);", "#cc5b22", "%m.list add %s"));
        arrayList.add(addBlock("listRemove", " ", "", "%s.remove(%s);", "#cc5b22", "%m.list remove %s"));
        arrayList.add(addBlock("listGet", "s", "", "%s.get((int)%s)", "#cc5b22", "%m.listStr get %d"));
        arrayList.add(addBlock("mapPut", " ", "", "%s.put(%s, %s);", "#ee7d15", "%m.varMap put key %s value %s"));
        arrayList.add(addBlock("mapGet", "s", "", "%s.get(%s)", "#ee7d15", "%m.varMap get key %s"));
        arrayList.add(addBlock("mapRemove", " ", "", "%s.remove(%s);", "#ee7d15", "%m.varMap remove key %s"));
        arrayList.add(addBlock("mapContainsKey", "b", "", "%s.containsKey(%s)", "#ee7d15", "%m.varMap containsKey %s"));
        arrayList.add(addBlock("mapSize", "d", "", "%s.size()", "#ee7d15", "%m.varMap size"));
        arrayList.add(addBlock("mapClear", " ", "", "%s.clear();", "#ee7d15", "%m.varMap clear"));

        // ==================== VIEW / UI ====================
        arrayList.add(addBlock("viewSetVisibility", " ", "", "%s.setVisibility(android.view.View.%s);", "#4a6cd4", "%m.view setVisibility %m.visible"));
        arrayList.add(addBlock("viewSetEnabled", " ", "", "%s.setEnabled(%s);", "#4a6cd4", "%m.view setEnabled %b"));
        arrayList.add(addBlock("viewSetClickable", " ", "", "%s.setClickable(%s);", "#4a6cd4", "%m.view setClickable %b"));
        arrayList.add(addBlock("viewSetFocusable", " ", "", "%s.setFocusable(%s);", "#4a6cd4", "%m.view setFocusable %b"));
        arrayList.add(addBlock("viewIsEnabled", "b", "", "%s.isEnabled()", "#4a6cd4", "%m.view isEnabled"));
        arrayList.add(addBlock("viewIsClickable", "b", "", "%s.isClickable()", "#4a6cd4", "%m.view isClickable"));
        arrayList.add(addBlock("viewBringToFront", " ", "", "%s.bringToFront();", "#4a6cd4", "%m.view bringToFront"));
        arrayList.add(addBlock("viewInvalidate", " ", "", "%s.invalidate();", "#4a6cd4", "%m.view invalidate"));
        arrayList.add(addBlock("viewPostDelayed", "c", "", "%s.postDelayed(new java.lang.Runnable() {\r\n    public void run() {\r\n        %s\r\n    }\r\n}, (long)%s);", "#4a6cd4", "%m.view postDelayed %d millis"));
        arrayList.add(addBlock("viewSetTag", " ", "", "%s.setTag(%s);", "#4a6cd4", "%m.view setTag %s"));
        arrayList.add(addBlock("viewGetTag", "s", "", "%s.getTag() != null ? %s.getTag().toString() : \"\"", "#4a6cd4", "%m.view getTag"));
        arrayList.add(addBlock("viewSetPadding", " ", "", "%s.setPadding((int)%s, (int)%s, (int)%s, (int)%s);", "#4a6cd4", "%m.view setPadding left %d top %d right %d bottom %d"));
        arrayList.add(addBlock("viewSetMargins", " ", "", "{\r\nandroid.view.ViewGroup.LayoutParams lp = %s.getLayoutParams();\r\nif (lp instanceof android.view.ViewGroup.MarginLayoutParams) {\r\n    ((android.view.ViewGroup.MarginLayoutParams) lp).setMargins((int)%s, (int)%s, (int)%s, (int)%s);\r\n    %s.setLayoutParams(lp);\r\n}\r\n}", "#4a6cd4", "%m.view setMargins left %d top %d right %d bottom %d"));

        // ==================== ANIMATION ====================
        arrayList.add(addBlock("animAlpha", " ", "", "android.animation.ObjectAnimator alphaAnim = android.animation.ObjectAnimator.ofFloat(%s, \"alpha\", %s);\r\nalphaAnim.setDuration(%d);\r\nalphaAnim.start();", "#e1a92a", "%m.view animateAlpha %d duration %d"));
        arrayList.add(addBlock("animScaleX", " ", "", "android.animation.ObjectAnimator scaleXAnim = android.animation.ObjectAnimator.ofFloat(%s, \"scaleX\", %s);\r\nscaleXAnim.setDuration(%d);\r\nscaleXAnim.start();", "#e1a92a", "%m.view animateScaleX %d duration %d"));
        arrayList.add(addBlock("animScaleY", " ", "", "android.animation.ObjectAnimator scaleYAnim = android.animation.ObjectAnimator.ofFloat(%s, \"scaleY\", %s);\r\nscaleYAnim.setDuration(%d);\r\nscaleYAnim.start();", "#e1a92a", "%m.view animateScaleY %d duration %d"));
        arrayList.add(addBlock("animTranslateX", " ", "", "android.animation.ObjectAnimator transXAnim = android.animation.ObjectAnimator.ofFloat(%s, \"translationX\", %s);\r\ntransXAnim.setDuration(%d);\r\ntransXAnim.start();", "#e1a92a", "%m.view animateTranslationX %d duration %d"));
        arrayList.add(addBlock("animTranslateY", " ", "", "android.animation.ObjectAnimator transYAnim = android.animation.ObjectAnimator.ofFloat(%s, \"translationY\", %s);\r\ntransYAnim.setDuration(%d);\r\ntransYAnim.start();", "#e1a92a", "%m.view animateTranslationY %d duration %d"));
        arrayList.add(addBlock("animRotate", " ", "", "android.animation.ObjectAnimator rotAnim = android.animation.ObjectAnimator.ofFloat(%s, \"rotation\", %s);\r\nrotAnim.setDuration(%d);\r\nrotAnim.start();", "#e1a92a", "%m.view animateRotation %d duration %d"));

        // ==================== FRAGMENT ====================
        arrayList.add(addBlock("fragmentReplace", " ", "", "getSupportFragmentManager().beginTransaction()\r\n        .replace(R.id.%s, new %s())\r\n        .commit();", "#4a6cd4", "fragmentReplace containerId %s fragment %m.activity"));
        arrayList.add(addBlock("fragmentAdd", " ", "", "getSupportFragmentManager().beginTransaction()\r\n        .add(R.id.%s, new %s())\r\n        .commit();", "#4a6cd4", "fragmentAdd containerId %s fragment %m.activity"));

        // ==================== LOG / DEBUG ====================
        arrayList.add(addBlock("logd", " ", "", "android.util.Log.d(%s, %s);", "#5cb722", "logDebug tag %s message %s"));
        arrayList.add(addBlock("loge", " ", "", "android.util.Log.e(%s, %s);", "#5cb722", "logError tag %s message %s"));
        arrayList.add(addBlock("logi", " ", "", "android.util.Log.i(%s, %s);", "#5cb722", "logInfo tag %s message %s"));
        arrayList.add(addBlock("logw", " ", "", "android.util.Log.w(%s, %s);", "#5cb722", "logWarn tag %s message %s"));
        arrayList.add(addBlock("printStackTrace", " ", "", "%s.printStackTrace();", "#5cb722", "printStackTrace %s"));

        // ==================== SYSTEM ====================
        arrayList.add(addBlock("getPackageName", "s", "", "getPackageName()", "#2ca5e2", "getPackageName"));
        arrayList.add(addBlock("getAppVersionName", "s", "", "{\r\ntry {\r\n    return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;\r\n} catch (android.content.pm.PackageManager.NameNotFoundException e) {\r\n    return \"unknown\";\r\n}\r\n}", "#2ca5e2", "getAppVersionName"));
        arrayList.add(addBlock("getAppVersionCode", "d", "", "{\r\ntry {\r\n    return getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;\r\n} catch (android.content.pm.PackageManager.NameNotFoundException e) {\r\n    return 0;\r\n}\r\n}", "#2ca5e2", "getAppVersionCode"));
        arrayList.add(addBlock("isTablet", "b", "", "getResources().getConfiguration().smallestScreenWidthDp >= 600", "#2ca5e2", "isTablet"));
        arrayList.add(addBlock("getScreenWidth", "d", "", "getResources().getDisplayMetrics().widthPixels", "#2ca5e2", "getScreenWidth"));
        arrayList.add(addBlock("getScreenHeight", "d", "", "getResources().getDisplayMetrics().heightPixels", "#2ca5e2", "getScreenHeight"));
        arrayList.add(addBlock("getDensity", "d", "", "getResources().getDisplayMetrics().density", "#2ca5e2", "getScreenDensity"));
        arrayList.add(addBlock("killProcess", " ", "", "android.os.Process.killProcess(android.os.Process.myPid());", "#2ca5e2", "killProcess"));
        arrayList.add(addBlock("exitApp", " ", "", "finishAffinity();\r\nSystem.exit(0);", "#2ca5e2", "exitApp"));

        // ==================== SENSORS ====================
        arrayList.add(addBlock("sensorAccelerometerX", "d", "", "AndroidXUtil.getSensorValue(%s.this, \"accelerometerX\")", "#4a6cd4", "%m.activity sensorAccelerometerX"));
        arrayList.add(addBlock("sensorAccelerometerY", "d", "", "AndroidXUtil.getSensorValue(%s.this, \"accelerometerY\")", "#4a6cd4", "%m.activity sensorAccelerometerY"));
        arrayList.add(addBlock("sensorAccelerometerZ", "d", "", "AndroidXUtil.getSensorValue(%s.this, \"accelerometerZ\")", "#4a6cd4", "%m.activity sensorAccelerometerZ"));

        // ==================== ALARM ====================
        arrayList.add(addBlock("alarmSet", " ", "", "{\r\nandroid.app.AlarmManager alarm = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);\r\nIntent alarmIntent = new Intent(%s.this, %s.class);\r\nandroid.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(%s.this, %d, alarmIntent, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);\r\nalarm.setExact(android.app.AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + %d, pendingIntent);\r\n}", "#2ca5e2", "%m.activity setAlarm broadcast %m.activity requestCode %d delay %d"));
        arrayList.add(addBlock("alarmCancel", " ", "", "{\r\nandroid.app.AlarmManager alarmC = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);\r\nIntent alarmIntentC = new Intent(%s.this, %s.class);\r\nandroid.app.PendingIntent pendingIntentC = android.app.PendingIntent.getBroadcast(%s.this, %d, alarmIntentC, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);\r\nalarmC.cancel(pendingIntentC);\r\n}", "#2ca5e2", "%m.activity cancelAlarm broadcast %m.activity requestCode %d"));
    }

    /**
     * @return A block as HashMap&lt;String, Object&gt;.
     */
    private static HashMap<String, Object> addBlock(String name, String type, String typeName, String code, String color, String spec) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("type", type);
        map.put("typeName", typeName);
        map.put("code", code);
        map.put("color", color);
        map.put("palette", "-1");
        map.put("spec", spec);
        return map;
    }

    /**
     * @return A block as HashMap&lt;String, Object&gt; with spec2 (<code>e</code> type blocks)
     */
    private static HashMap<String, Object> addBlock(String name, String type, String typeName, String code, String color, String spec, String spec2) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("type", type);
        map.put("typeName", typeName);
        map.put("code", code);
        map.put("color", color);
        map.put("palette", "-1");
        map.put("spec", spec);
        map.put("spec2", spec2);
        return map;
    }

    public boolean isVariableUsed(int varId) {
        ArrayList<Pair<Integer, String>> arrayList = projectDataManager.k(javaName);
        ArrayList<Integer> variableList = new ArrayList<>();
        for (Pair<Integer, String> intStrPair : arrayList) {
            variableList.add(intStrPair.first);
        }
        return variableList.contains(varId);
    }

    public boolean isListUsed(int listId) {
        ArrayList<Pair<Integer, String>> arrayList = projectDataManager.j(javaName);
        ArrayList<Integer> listVar = new ArrayList<>();
        for (Pair<Integer, String> intStrPair : arrayList) {
            listVar.add(intStrPair.first);
        }
        return listVar.contains(listId);
    }

    public boolean isComponentUsed(int componentId) {
        return projectDataManager.f(javaName, componentId) || ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_SHOW_EVERY_SINGLE_BLOCK);
    }

    public boolean isCustomVarUsed(String variable) {
        if (ConfigActivity.isSettingEnabled(ConfigActivity.SETTING_SHOW_EVERY_SINGLE_BLOCK)) {
            return true;
        }

        ArrayList<String> arrayList = new ArrayList<>();
        for (String variableName : projectDataManager.e(javaName, 5)) {
            Matcher matcher = Pattern.compile("^(\\w+)[\\s]+(\\w+)").matcher(variableName);
            while (matcher.find()) {
                arrayList.add(matcher.group(1));
            }
        }
        return arrayList.contains(variable);
    }

    public void eventBlocks() {
        if (eventName.equals("onCreateOptionsMenu")) {
            logicEditor.a("Menu Item", 0xff555555);
            logicEditor.a(" ", "menuItemSetVisible");
            logicEditor.a(" ", "menuItemSetEnabled");
            logicEditor.a("", "v", "MenuItem", "menuFindItem");
        }
    }

    public void fileBlocks() {
        if (isCustomVarUsed("File")) {
            logicEditor.a("File Blocks", 0xff555555);
            logicEditor.a("b", "fileCanExecute");
            logicEditor.a("b", "fileCanRead");
            logicEditor.a("b", "fileCanWrite");
            logicEditor.a("s", "fileGetName");
            logicEditor.a("s", "fileGetParent");
            logicEditor.a("s", "fileGetPath");
            logicEditor.a("b", "fileIsHidden");
        }
    }
}
