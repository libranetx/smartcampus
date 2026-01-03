package com.example.studenthub.storage;

import android.content.Context;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class InternalFileManager {
    private final Context context;
    private static final String BIO_FILE = "student_bio.txt";

    public InternalFileManager(Context context) {
        this.context = context;
    }

    public void saveBio(String bioText) {
        try (FileOutputStream fos = context.openFileOutput(BIO_FILE, Context.MODE_PRIVATE)) {
            fos.write(bioText.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String readBio() {
        StringBuilder sb = new StringBuilder();
        try (FileInputStream fis = context.openFileInput(BIO_FILE);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(isr)) {

            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (Exception e) {
            return "No Bio Found.";
        }
        return sb.toString();
    }
}