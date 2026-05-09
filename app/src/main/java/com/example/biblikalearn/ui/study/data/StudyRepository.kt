package com.example.biblikalearn.ui.study.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.example.biblikalearn.ui.data.StudySection

class StudyRepository(private val context: Context) {

    private val dbFile = context.getDatabasePath("studies_exp.sqlite3")
    private val db: SQLiteDatabase =
        SQLiteDatabase.openOrCreateDatabase(dbFile, null)

    init {
        createTables()
        migrateDatabase() // 🔥 CLAVE
    }

    // =========================
    // CREACIÓN BASE
    // =========================

    private fun createTables() {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS studies (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                created_at INTEGER,
                updated_at INTEGER,
                tags TEXT,
                image_cover INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS study_sections (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                study_id INTEGER NOT NULL,
                order_index INTEGER,
                title TEXT,
                content TEXT,
                FOREIGN KEY(study_id) REFERENCES studies(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    // =========================
    // MIGRACIÓN SEGURA
    // =========================

    private fun migrateDatabase() {

        val cursor = db.rawQuery("PRAGMA table_info(studies)", null)

        val columns = mutableListOf<String>()

        if (cursor.moveToFirst()) {
            do {
                columns.add(
                    cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()

        Log.d("StudyRepo", "Columnas actuales: $columns")

        if (!columns.contains("image_cover")) {
            db.execSQL(
                "ALTER TABLE studies ADD COLUMN image_cover INTEGER DEFAULT 0"
            )
            Log.d("StudyRepo", "Migrado: image_cover")
        }

        if (!columns.contains("font_index")) {
            db.execSQL(
                "ALTER TABLE studies ADD COLUMN font_index INTEGER DEFAULT 0"
            )
            Log.d("StudyRepo", "Migrado: font_index")
        }

        if (!columns.contains("font_size")) {
            db.execSQL(
                "ALTER TABLE studies ADD COLUMN font_size TEXT DEFAULT 'medium'"
            )
            Log.d("StudyRepo", "Migrado: font_size")
        }
    }

    // =========================
    // SAVE STUDY
    // =========================

    fun saveStudy(
        studyId: Int,
        studyTitle: String?,
        studyDescription: String?,
        studyCreatedAt: Long,
        studyTags: String?,
        studyImageCover: Int,
        fontIndex: Int,
        fontSize: String,
        sections: List<StudySection>
    ) {

        Log.d(
            "StudyRepo",
            """
            🔵 GUARDANDO STUDY:
            id=$studyId
            title=$studyTitle
            description=$studyDescription
            createdAt=$studyCreatedAt
            tags=$studyTags
            imageCover=$studyImageCover
            fontIndex=$fontIndex
            fontSize=$fontSize
            sections=${sections.size}
            """.trimIndent()
        )

        val cursor = db.rawQuery(
            "SELECT id FROM studies WHERE id = ?",
            arrayOf(studyId.toString())
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        if (exists) {

            val stmt = db.compileStatement(
                """
                UPDATE studies 
                SET title=?, description=?, created_at=?, updated_at=?, tags=?, image_cover=?, font_index=?, font_size=?
                WHERE id=?
                """.trimIndent()
            )

            stmt.bindString(1, studyTitle ?: "")
            stmt.bindString(2, studyDescription ?: "")
            stmt.bindLong(3, studyCreatedAt)
            stmt.bindLong(4, System.currentTimeMillis())
            stmt.bindString(5, studyTags ?: "")
            stmt.bindLong(6, studyImageCover.toLong())
            stmt.bindLong(7, fontIndex.toLong())
            stmt.bindString(8, fontSize)
            stmt.bindLong(9, studyId.toLong())

            val rows = stmt.executeUpdateDelete()

            Log.d("StudyRepo", "Estudio actualizado rows=$rows")

        } else {

            val stmt = db.compileStatement(
                """
                INSERT INTO studies 
                (id, title, description, created_at, updated_at, tags, image_cover, font_index, font_size)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            )

            stmt.bindLong(1, studyId.toLong())
            stmt.bindString(2, studyTitle ?: "")
            stmt.bindString(3, studyDescription ?: "")
            stmt.bindLong(4, studyCreatedAt)
            stmt.bindLong(5, System.currentTimeMillis())
            stmt.bindString(6, studyTags ?: "")
            stmt.bindLong(7, studyImageCover.toLong())
            stmt.bindLong(8, fontIndex.toLong())
            stmt.bindString(9, fontSize)

            val id = stmt.executeInsert()

            Log.d("StudyRepo", "Estudio insertado id=$id")
        }

        saveSections(studyId, sections)
        logSections(studyId)
    }

    // =========================
    // SECTIONS
    // =========================

    private fun saveSections(
        studyId: Int,
        sections: List<StudySection>
    ) {

        Log.d("StudyRepo", "Guardando secciones=${sections.size}")

        for ((index, section) in sections.withIndex()) {

            val cursor = db.rawQuery(
                "SELECT id FROM study_sections WHERE id=? AND study_id=?",
                arrayOf(section.id.toString(), studyId.toString())
            )

            val exists = cursor.moveToFirst()
            cursor.close()

            if (exists) {

                val stmt = db.compileStatement(
                    """
                    UPDATE study_sections 
                    SET study_id=?, order_index=?, title=?, content=? 
                    WHERE id=?
                    """.trimIndent()
                )

                stmt.bindLong(1, studyId.toLong())
                stmt.bindLong(2, index.toLong())
                stmt.bindString(3, section.title ?: "")
                stmt.bindString(4, section.content ?: "")
                stmt.bindLong(5, section.id.toLong())

                stmt.executeUpdateDelete()

            } else {

                val stmt = db.compileStatement(
                    """
                    INSERT INTO study_sections 
                    (study_id, order_index, title, content)
                    VALUES (?, ?, ?, ?)
                    """.trimIndent()
                )

                stmt.bindLong(1, studyId.toLong())
                stmt.bindLong(2, index.toLong())
                stmt.bindString(3, section.title ?: "")
                stmt.bindString(4, section.content ?: "")

                stmt.executeInsert()
            }
        }
    }

    // =========================
    // DEBUG SECTIONS
    // =========================

    private fun logSections(studyId: Int) {

        val cursor = db.rawQuery(
            """
            SELECT id, order_index, title, content 
            FROM study_sections 
            WHERE study_id=? 
            ORDER BY order_index
            """.trimIndent(),
            arrayOf(studyId.toString())
        )

        Log.d("StudyRepo", "📄 SECCIONES EN DB:")

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val order = cursor.getInt(1)
                val title = cursor.getString(2)
                val content = cursor.getString(3)

                Log.d(
                    "StudyRepo",
                    "id=$id order=$order title=$title content=${content.take(40)}"
                )

            } while (cursor.moveToNext())
        } else {
            Log.d("StudyRepo", "No hay secciones")
        }

        cursor.close()
    }
}





/*
    fun updateStudyCover(studyId: Int, coverIndex: Int) {
        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            "UPDATE studies SET image_cover=?, updated_at=? WHERE id=?"
        )
        stmt.bindLong(1, coverIndex.toLong())
        stmt.bindLong(2, System.currentTimeMillis())
        stmt.bindLong(3, studyId.toLong())

        val rows = stmt.executeUpdateDelete()
        Log.d("StudyRepo", "Portada actualizada studyId=$studyId coverIndex=$coverIndex filas=$rows")

        db.close()
    }
 */