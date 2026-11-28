package com.shaikhutech.callrecorder.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;

import java.io.File;

public final class StoragePathHelper {
    private static final String DIRECTORY_PREF = "DIRECTORY";
    private static final String DIRECTORY_KEY = "DIR";
    private static final String DEFAULT_RECORDING_DIR = "CallRecorder";

    private StoragePathHelper() {
    }

    public static String getRecordingDirectory(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(DIRECTORY_PREF, Context.MODE_PRIVATE);
        String savedPath = preferences.getString(DIRECTORY_KEY, "");
        if (savedPath != null && !savedPath.trim().isEmpty()) {
            File savedDir = new File(savedPath);
            if (savedDir.exists() || savedDir.mkdirs()) {
                return savedDir.getAbsolutePath();
            }
        }

        return persistDefaultRecordingDirectory(context);
    }

    public static String persistDefaultRecordingDirectory(Context context) {
        String defaultPath = getDefaultRecordingDirectory(context);
        context.getSharedPreferences(DIRECTORY_PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(DIRECTORY_KEY, defaultPath)
                .apply();
        return defaultPath;
    }

    private static String getDefaultRecordingDirectory(Context context) {
        File baseDir = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            baseDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC);
            if (baseDir == null) {
                baseDir = context.getExternalFilesDir(null);
            }
        }

        if (baseDir == null) {
            baseDir = Environment.getExternalStorageDirectory();
        }

        File recordingDir = new File(baseDir, DEFAULT_RECORDING_DIR);
        if (!recordingDir.exists()) {
            recordingDir.mkdirs();
        }
        return recordingDir.getAbsolutePath();
    }
}
