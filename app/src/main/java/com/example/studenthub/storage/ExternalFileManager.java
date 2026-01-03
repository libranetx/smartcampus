package com.example.studenthub.storage;

import android.content.Context;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class ExternalFileManager {
    private final Context context;

    public ExternalFileManager(Context context) {
        this.context = context;
    }

    public boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }

    public String saveSyllabus(String courseName, String content) {
        if (!isExternalStorageWritable()) {
            return "Error: Storage not writable!";
        }

        File folder = context.getExternalFilesDir(null);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File file = new File(folder, courseName + "_syllabus.txt");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            return "Saved to: " + file.getAbsolutePath();
        } catch (Exception e) {
            return "Save failed: " + e.getMessage();
        }
    }
}