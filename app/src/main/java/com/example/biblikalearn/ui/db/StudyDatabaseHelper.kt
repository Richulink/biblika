package com.example.biblikalearn.ui.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class StudyDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "studies.sqlite3"

        // 👇 subir versión
        private const val DATABASE_VERSION = 3
    }

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS studies (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                tags TEXT,
                created_at INTEGER,
                updated_at INTEGER,

                image_cover INTEGER DEFAULT 0,
                font_index INTEGER DEFAULT 0,
                font_size TEXT DEFAULT 'medium'
            )
            """.trimIndent()
        )

        // resto igual...
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        // v2
        if (oldVersion < 2) {

            db.execSQL(
                """
                ALTER TABLE studies 
                ADD COLUMN image_cover INTEGER DEFAULT 0
                """.trimIndent()
            )
        }

        // v3
        if (oldVersion < 3) {

            db.execSQL(
                """
                ALTER TABLE studies 
                ADD COLUMN font_index INTEGER DEFAULT 0
                """.trimIndent()
            )

            db.execSQL(
                """
                ALTER TABLE studies 
                ADD COLUMN font_size TEXT DEFAULT 'medium'
                """.trimIndent()
            )
        }
    }
}
// ⚠️ Antes tenías esto que borraba todo:
// db.execSQL("DROP TABLE IF EXISTS attendance")
// db.execSQL("DROP TABLE IF EXISTS classes")
// db.execSQL("DROP TABLE IF EXISTS group_studies")
// db.execSQL("DROP TABLE IF EXISTS group_students")
// db.execSQL("DROP TABLE IF EXISTS students")
// db.execSQL("DROP TABLE IF EXISTS groups")
// db.execSQL("DROP TABLE IF EXISTS locations")
// db.execSQL("DROP TABLE IF EXISTS courses")
// db.execSQL("DROP TABLE IF EXISTS study_sections")
// db.execSQL("DROP TABLE IF EXISTS tasks")
// db.execSQL("DROP TABLE IF EXISTS studies")
// onCreate(db)
// ⚠️ No lo uses en producción, solo si querés resetear la base en desarrollo.