package com.example.studenthub.storage;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class PublicStorageManager {
    private final Context context;

    public PublicStorageManager(Context context) {
        this.context = context;
    }

    public String exportFlyer(String fileName, String content) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return saveUsingMediaStore(fileName, content);
            } else {
                return saveUsingFileApi(fileName, content);
            }
        } catch (Exception e) {
            Log.e("EXPORT_ERROR", "Failed to export flyer: " + e.getMessage());
            return "Export failed: " + e.getMessage();
        }
    }

    private String saveUsingMediaStore(String fileName, String content) throws Exception {
        ContentResolver resolver = context.getContentResolver();

        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.Downloads.DISPLAY_NAME, fileName + ".txt");
        contentValues.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
        contentValues.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        android.net.Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);

        if (uri == null) {
            throw new Exception("Failed to create file in MediaStore");
        }

        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) {
                throw new Exception("Failed to open output stream");
            }
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }

        return "Exported to Downloads!";
    }

    private String saveUsingFileApi(String fileName, String content) throws Exception {
        File publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!publicDir.exists()) {
            publicDir.mkdirs();
        }

        File file = new File(publicDir, fileName + ".txt");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }

        refreshFileSystem(file);
        return "Exported to Downloads!";
    }

    private void refreshFileSystem(File file) {
        android.media.MediaScannerConnection.scanFile(context,
                new String[]{file.toString()}, null,
                (path, uri) -> Log.i("MEDIA_SCANNER", "File scanned: " + path));
    }
}