package com.example.biblikalearn.ui.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.FileOutputStream


class ExamDatabaseHelper(private val context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    private val dbName = "biblia_btx.SQLite3"

    companion object {
        private const val DATABASE_NAME = "exam.db"
        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla principal de textos
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS texts (
                text_id TEXT PRIMARY KEY,
                tema_id TEXT NOT NULL,
                level TEXT NOT NULL,
                text TEXT NOT NULL
            )
            """.trimIndent()
        )

        // Tabla de preguntas vinculada a text_id
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                text_id TEXT NOT NULL,
                questions TEXT NOT NULL,
                answers TEXT NOT NULL,
                assert_answer TEXT NOT NULL,
                detail_answer TEXT,
                FOREIGN KEY(text_id) REFERENCES texts(text_id)
            )
            """.trimIndent()
        )

        // tabla de estudios
        db.execSQL(
            """
                CREATE TABLE IF NOT EXISTS study_sections (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    study_id INTEGER NOT NULL,
                    order_index INTEGER NOT NULL,
                    title TEXT,
                    content TEXT,
                    FOREIGN KEY(study_id) REFERENCES studies(id)
                )
                """.trimIndent()
        )



    }
    private fun copyDatabaseIfNeeded() {
        val dbFile = context.getDatabasePath(dbName)
        if (!dbFile.exists()) {
            dbFile.parentFile?.mkdirs()
            context.assets.open(dbName).use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
    }
    fun openDatabase(readOnly: Boolean = true): SQLiteDatabase {
        copyDatabaseIfNeeded()
        val flags = if (readOnly) SQLiteDatabase.OPEN_READONLY else SQLiteDatabase.OPEN_READWRITE
        val db = SQLiteDatabase.openDatabase(context.getDatabasePath(dbName).path, null, flags)

        if (!readOnly) {

            db.execSQL(
                """
    CREATE TABLE IF NOT EXISTS memo (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        date INTEGER NOT NULL,
        color TEXT NOT NULL,
        text TEXT NOT NULL
    )
    """.trimIndent()
            )

            // 🔹 Tabla de notas
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    book_number INTEGER NOT NULL,
                    chapter INTEGER NOT NULL,
                    verse INTEGER NOT NULL,
                    note TEXT
                )
                """.trimIndent()
            )

            // 🔹 Tabla de comentarios
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS comments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    book_number INTEGER NOT NULL,
                    chapter INTEGER NOT NULL,
                    verse INTEGER NOT NULL,
                    comment TEXT
                )
                """.trimIndent()
            )

            // 🔹 Tabla de estudios
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS studies (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    created_at INTEGER,
                    updated_at INTEGER,
                    tags TEXT
                )
                """.trimIndent()
            )

            // 🔹 Tabla de secciones de estudio
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_sections (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    study_id INTEGER NOT NULL,
                    order_index INTEGER NOT NULL,
                    title TEXT,
                    content TEXT,
                    FOREIGN KEY(study_id) REFERENCES studies(id)
                )
                """.trimIndent()
            )

            // 🔹 Tabla de referencias bíblicas asociadas al estudio
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_references (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    study_id INTEGER NOT NULL,
                    book_number INTEGER NOT NULL,
                    chapter INTEGER NOT NULL,
                    verse INTEGER NOT NULL,
                    note TEXT,
                    FOREIGN KEY(study_id) REFERENCES studies(id)
                )
                """.trimIndent()
            )

            // 🔹 Tabla de recursos complementarios del estudio
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_resources (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    study_id INTEGER NOT NULL,
                    type TEXT,
                    uri TEXT,
                    description TEXT,
                    FOREIGN KEY(study_id) REFERENCES studies(id)
                )
                """.trimIndent()
            )
        }

        return db
    }


    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS questions")
        db.execSQL("DROP TABLE IF EXISTS texts")
        onCreate(db)
    }
}
