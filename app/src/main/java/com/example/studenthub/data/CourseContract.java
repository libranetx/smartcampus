package com.example.studenthub.data;

import android.provider.BaseColumns;

public final class CourseContract {
    private CourseContract() {}

    public static class CourseEntry implements BaseColumns {
        public static final String TABLE_NAME = "courses";
        public static final String COLUMN_COURSE_NAME = "name";
        public static final String COLUMN_CREDITS = "credits";
        public static final String COLUMN_SEMESTER = "semester";
    }
}