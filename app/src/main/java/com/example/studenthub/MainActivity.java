package com.example.studenthub;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studenthub.data.CourseContract;
import com.example.studenthub.data.CourseDbHelper;
import com.example.studenthub.storage.ExternalFileManager;
import com.example.studenthub.storage.GlobalPreferenceManager;
import com.example.studenthub.storage.InternalFileManager;
import com.example.studenthub.storage.PublicStorageManager;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_STORAGE = 101;

    private GlobalPreferenceManager globalPrefs;
    private InternalFileManager internalFileMgr;
    private ExternalFileManager externalFileMgr;
    private PublicStorageManager publicStorageMgr;
    private CourseDbHelper courseDbHelper;
    private TextView tvWelcome;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize UI references
        tvWelcome = findViewById(R.id.tvWelcome);
        tvStatus = findViewById(R.id.tvStatus);

        // Initialize all managers
        globalPrefs = new GlobalPreferenceManager(this);
        internalFileMgr = new InternalFileManager(this);
        externalFileMgr = new ExternalFileManager(this);
        publicStorageMgr = new PublicStorageManager(this);
        courseDbHelper = new CourseDbHelper(this);

        // Demo login
        demoLogin();

        // Demo bio save/read
        demoBioOperations();

        // Demo syllabus save
        demoSyllabusSave();

        // Display course list
        displayCourseList();
    }

    private void demoLogin() {
        globalPrefs.performLogin("MR Elijah", "abc123");
        tvWelcome.setText("Welcome, " + globalPrefs.getUsername() + "!");
        Log.i("LOGIN", "User logged in: " + globalPrefs.getUsername());
        updateStatus("✅ Logged in successfully");
    }

    private void demoBioOperations() {

        String bio = internalFileMgr.readBio();
        Log.i("BIO", "Student bio: " + bio);
        // Update bio field if exists
        TextInputEditText etBio = findViewById(R.id.etBio);
        etBio.setText(bio.trim());
        updateStatus("✅ Bio loaded from internal storage");
    }

    private void demoSyllabusSave() {
        if (externalFileMgr.isExternalStorageWritable()) {
            String result = externalFileMgr.saveSyllabus("Mobile Development", "Comprehensive syllabus covering Android architecture, data storage, and modern development practices.");
            Log.i("SYLLABUS", result);
        } else {
            Log.e("SYLLABUS", "External storage not writable");
        }
    }

    public void saveCourseToDb(View view) {
        TextInputEditText etName = findViewById(R.id.etCourseName);
        TextInputEditText etCredits = findViewById(R.id.etCredits);

        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter course name", Toast.LENGTH_SHORT).show();
            return;
        }

        int credits;
        try {
            credits = Integer.parseInt(etCredits.getText().toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid credits", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = courseDbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CourseContract.CourseEntry.COLUMN_COURSE_NAME, name);
        values.put(CourseContract.CourseEntry.COLUMN_CREDITS, credits);
        values.put(CourseContract.CourseEntry.COLUMN_SEMESTER, "Fall 2025");

        long newRowId = db.insert(CourseContract.CourseEntry.TABLE_NAME, null, values);
        db.close();

        if (newRowId != -1) {
            Toast.makeText(this, "✅ Course enrolled successfully!", Toast.LENGTH_SHORT).show();
            etName.setText("");
            etCredits.setText("");
            displayCourseList();
            updateStatus("✅ Enrolled: " + name + " (" + credits + " credits)");
        } else {
            Toast.makeText(this, "❌ Error saving course", Toast.LENGTH_SHORT).show();
            updateStatus("❌ Failed to enroll course");
        }
    }

    public void displayCourseList() {
        SQLiteDatabase db = courseDbHelper.getReadableDatabase();
        String[] projection = {
                CourseContract.CourseEntry._ID,
                CourseContract.CourseEntry.COLUMN_COURSE_NAME,
                CourseContract.CourseEntry.COLUMN_CREDITS
        };

        Cursor cursor = null;
        try {
            cursor = db.query(
                    CourseContract.CourseEntry.TABLE_NAME,
                    projection,
                    null,
                    null,
                    null,
                    null,
                    null
            );

            StringBuilder courseList = new StringBuilder();
            if (cursor.getCount() == 0) {
                courseList.append("No courses enrolled yet. Add your first course above! 🎓");
            } else {
                while (cursor.moveToNext()) {
                    String currentName = cursor.getString(cursor.getColumnIndexOrThrow(CourseContract.CourseEntry.COLUMN_COURSE_NAME));
                    int currentCredits = cursor.getInt(cursor.getColumnIndexOrThrow(CourseContract.CourseEntry.COLUMN_CREDITS));
                    courseList.append("✔\uFE0F")
                            .append(currentName)
                            .append("\n")
                            .append("  ")
                            .append(currentCredits)
                            .append(" credits ")
                            .append("\n\n");
                }
                // Remove last newline
                if (courseList.length() > 0) {
                    courseList.setLength(courseList.length() - 2);
                }
            }

            TextView courseListView = findViewById(R.id.tvCourseList);
            courseListView.setText(courseList.toString());

        } catch (Exception e) {
            Log.e("DB_READ", "Error reading: " + e.getMessage());
            updateStatus("❌ Database error: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    public void saveBioClicked(View view) {
        TextInputEditText etBio = findViewById(R.id.etBio);
        String bioText = etBio.getText().toString().trim();

        if (bioText.isEmpty()) {
            Toast.makeText(this, "Please enter your bio", Toast.LENGTH_SHORT).show();
            return;
        }

        internalFileMgr.saveBio(bioText);
        Toast.makeText(this, "✅ Bio saved successfully!", Toast.LENGTH_SHORT).show();
        updateStatus("✅ Student bio saved to internal storage");
    }

    public void exportFlyer(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R &&
                shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            new AlertDialog.Builder(this)
                    .setTitle("📁 Storage Permission Needed")
                    .setMessage("This app needs permission to save files to your Downloads folder so you can easily share study flyers with classmates.")
                    .setPositiveButton("Grant Permission", (dialog, which) -> checkPermissionsAndExport())
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .create()
                    .show();
        } else {
            checkPermissionsAndExport();
        }
    }

    private void checkPermissionsAndExport() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            performExport();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                performExport();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_CODE_STORAGE);
            }
        }
    }

    private void performExport() {
        String result = publicStorageMgr.exportFlyer("study_group_flyer",
                "🚀 LEVEL UP YOUR JAVA SKILLS! 🚀\n\n" +
                        "🎓 Java & Android Study Group\n\n" +
                        "📅 When: Every Tuesday at 7:00 PM\n" +
                        "📍 Where: Library Room 305\n\n" +
                        "👥 Who can join? All Computer Science students\n\n" +
                        "🔥 What we cover:\n" +
                        "• Android App Development\n" +
                        "• Data Structures & Algorithms\n" +
                        "• Coding Interviews & Problem Solving\n\n" +
                        "💻 Bring your laptop, curiosity, and questions!\n" +
                        "☕ Free coffee & great discussions included!");

        Toast.makeText(this, "✅ " + result, Toast.LENGTH_LONG).show();
        Log.i("EXPORT", result);
        updateStatus("✅ Study flyer exported to Downloads folder");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                performExport();
            } else {
                Toast.makeText(this, "❌ Permission denied", Toast.LENGTH_SHORT).show();

                new AlertDialog.Builder(this)
                        .setTitle("Save Locally Instead?")
                        .setMessage("I can save your flyer to the app's private storage. You'll be able to access it within the app, but won't be able to share it easily with others.")
                        .setPositiveButton("Save Privately", (dialog, which) -> {
                            if (externalFileMgr.isExternalStorageWritable()) {
                                String result = externalFileMgr.saveSyllabus("study_group_flyer",
                                        "🎓 JOIN OUR JAVA STUDY GROUP! 🎓\n\n" +
                                                "📅 Time: Every Tuesday, 7:00 PM\n" +
                                                "📍 Location: Hall 3");
                                Toast.makeText(MainActivity.this, "✅ " + result, Toast.LENGTH_LONG).show();
                                updateStatus("✅ Flyer saved to app storage: " + result);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .create()
                        .show();
            }
        }
    }

    private void updateStatus(String message) {
        tvStatus.setText(message);
        Log.i("STATUS", message);
    }
}