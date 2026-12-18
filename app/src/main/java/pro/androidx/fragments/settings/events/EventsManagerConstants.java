package pro.androidx.fragments.settings.events;

import android.os.Environment;

import java.io.File;

public class EventsManagerConstants {
    public static final File EVENT_EXPORT_LOCATION = new File(Environment.getExternalStorageDirectory(),
            ".androidx/data/system/export/events/");
    public static final File EVENTS_FILE = new File(Environment.getExternalStorageDirectory(),
            ".androidx/data/system/events.json");
    public static final File LISTENERS_FILE = new File(Environment.getExternalStorageDirectory(),
            ".androidx/data/system/listeners.json");
}