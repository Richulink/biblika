package com.example.biblikalearn.ui.db

import com.example.biblikalearn.ui.data.BibleItem
import com.example.biblikalearn.ui.data.Study
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.study.data.Task

class BibleRepository(private val helper: ExamDatabaseHelper) {

    fun addTask(studyId: Int, title: String): Long {
        val db = helper.openDatabase(readOnly = false)
        val stmt = db.compileStatement(
            "INSERT INTO tasks (study_id, title, created_at, completed) VALUES (?, ?, ?, ?)"
        )
        stmt.bindLong(1, studyId.toLong())
        stmt.bindString(2, title)
        stmt.bindLong(3, System.currentTimeMillis())
        stmt.bindLong(4, 0) // pendiente
        val id = stmt.executeInsert()
        db.close()
        return id
    }

    fun getTasksForStudy(studyId: Int): List<Task> {
        val db = helper.openDatabase()
        val cursor = db.query(
            "tasks",
            arrayOf("id", "study_id", "title", "created_at", "completed"),
            "study_id=?",
            arrayOf(studyId.toString()),
            null, null, "created_at DESC"
        )
        val tasks = mutableListOf<Task>()
        while (cursor.moveToNext()) {
            tasks.add(
                Task(
                    id = cursor.getInt(0),
                    studyId = cursor.getInt(1),
                    title = cursor.getString(2),
                    createdAt = cursor.getLong(3),
                    completed = cursor.getInt(4) == 1
                )
            )
        }
        cursor.close()
        db.close()
        return tasks
    }

    fun toggleTaskCompletion(taskId: Int, completed: Boolean) {
        val db = helper.openDatabase(readOnly = false)
        val stmt = db.compileStatement("UPDATE tasks SET completed=? WHERE id=?")
        stmt.bindLong(1, if (completed) 1 else 0)
        stmt.bindLong(2, taskId.toLong())
        stmt.executeUpdateDelete()
        db.close()
    }
    fun deleteTask(taskId: Int) {
        val db = helper.openDatabase(readOnly = false)
        val stmt = db.compileStatement("DELETE FROM tasks WHERE id=?")
        stmt.bindLong(1, taskId.toLong())
        stmt.executeUpdateDelete()
        db.close()
    }



    fun saveStudy(title: String, description: String?, tags: String?): Long {
        val db = helper.openDatabase(readOnly = false)
        val stmt = db.compileStatement(
            "INSERT INTO studies (title, description, created_at, updated_at, tags) VALUES (?, ?, ?, ?, ?)"
        )
        stmt.bindString(1, title)
        if (description != null) stmt.bindString(2, description) else stmt.bindNull(2)
        val now = System.currentTimeMillis()
        stmt.bindLong(3, now)
        stmt.bindLong(4, now)
        if (tags != null) stmt.bindString(5, tags) else stmt.bindNull(5)
        val id = stmt.executeInsert()
        db.close()
        return id
    }

    fun getStudies(): List<Study> {
        val db = helper.openDatabase()
        val cursor = db.query(
            "studies",
            arrayOf("id", "title", "description", "tags", "created_at", "updated_at"),
            null, null, null, null, "created_at DESC"
        )
        val studies = mutableListOf<Study>()
        while (cursor.moveToNext()) {
            studies.add(
                Study(
                    id = cursor.getInt(0),
                    title = cursor.getString(1),
                    description = cursor.getString(2),
                    tags = cursor.getString(3),
                    createdAt = cursor.getLong(4),
                    updatedAt = cursor.getLong(5)
                )
            )
        }
        cursor.close()
        db.close()
        return studies
    }

    fun updateStudy(study: Study) {
        val db = helper.openDatabase(readOnly = false)
        val stmt = db.compileStatement(
            "UPDATE studies SET title=?, description=?, tags=?, updated_at=? WHERE id=?"
        )
        stmt.bindString(1, study.title)
        if (study.description != null) stmt.bindString(2, study.description) else stmt.bindNull(2)
        if (study.tags != null) stmt.bindString(3, study.tags) else stmt.bindNull(3)
        stmt.bindLong(4, System.currentTimeMillis())
        stmt.bindLong(5, study.id.toLong())
        stmt.executeUpdateDelete()
        db.close()
    }

    fun deleteStudy(studyId: Int) {
        val db = helper.openDatabase(readOnly = false)
        db.delete("studies", "id=?", arrayOf(studyId.toString()))
        db.close()
    }

    fun saveSection(studyId: Int, title: String?, content: String?): Long {
        val db = helper.openDatabase(readOnly = false)

        val cursor = db.rawQuery(
            "SELECT MAX(order_index) FROM study_sections WHERE study_id=?",
            arrayOf(studyId.toString())
        )
        val nextIndex = if (cursor.moveToFirst()) cursor.getInt(0) + 1 else 1
        cursor.close()

        val stmt = db.compileStatement(
            "INSERT INTO study_sections (study_id, order_index, title, content) VALUES (?, ?, ?, ?)"
        )
        stmt.bindLong(1, studyId.toLong())
        stmt.bindLong(2, nextIndex.toLong())
        if (title != null) stmt.bindString(3, title) else stmt.bindNull(3)
        if (content != null) stmt.bindString(4, content) else stmt.bindNull(4)
        val id = stmt.executeInsert()
        db.close()
        return id
    }

    fun getSectionCount(studyId: Int): Int {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM study_sections WHERE study_id = ?",
            arrayOf(studyId.toString())
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return count
    }
    fun getSections(studyId: Int): List<StudySection> {
        val db = helper.openDatabase()
        val cursor = db.query(
            "study_sections",
            arrayOf("id", "study_id", "order_index", "title", "content"),
            "study_id = ?",
            arrayOf(studyId.toString()),
            null, null, "order_index ASC"
        )
        val sections = mutableListOf<StudySection>()
        while (cursor.moveToNext()) {
            sections.add(
                StudySection(
                    id = cursor.getInt(0),
                    studyId = cursor.getInt(1),
                    orderIndex = cursor.getInt(2),
                    title = cursor.getString(3),
                    content = cursor.getString(4)
                )
            )
        }
        cursor.close()
        db.close()
        return sections
    }

    fun updateSection(section: StudySection) {
        val db = helper.openDatabase(readOnly = false)
        val stmt = db.compileStatement(
            "UPDATE study_sections SET title=?, content=? WHERE id=?"
        )
        if (section.title != null) stmt.bindString(1, section.title) else stmt.bindNull(1)
        if (section.content != null) stmt.bindString(2, section.content) else stmt.bindNull(2)
        stmt.bindLong(3, section.id.toLong())
        stmt.executeUpdateDelete()
        db.close()
    }

    fun deleteSection(sectionId: Int) {
        val db = helper.openDatabase(readOnly = false)
        db.delete("study_sections", "id=?", arrayOf(sectionId.toString()))
        db.close()
    }


    ///////--------

    fun saveComment(bookNumber: Int, chapter: Int, verse: Int, comment: String) {
        val db = helper.openDatabase(readOnly = false)
        val stmt =
            db.compileStatement("INSERT INTO comments (book_number, chapter, verse, comment) VALUES (?, ?, ?, ?)")
        stmt.bindLong(1, bookNumber.toLong())
        stmt.bindLong(
            2,
            chapter.toLong()
        )
        stmt.bindLong(3, verse.toLong())
        stmt.bindString(4, comment)
        stmt.executeInsert()
        db.close()
    }

    fun getComments(bookNumber: Int, chapter: Int, verse: Int): List<String> {
        val db = helper.openDatabase()
        val cursor = db.query(
            "comments",
            arrayOf("comment"),
            "book_number = ? AND chapter = ? AND verse = ?",
            arrayOf(bookNumber.toString(), chapter.toString(), verse.toString()),
            null,
            null,
            null
        )
        val comments = mutableListOf<String>()
        while (cursor.moveToNext()) {
            comments.add(cursor.getString(0))
        }
        cursor.close()
        db.close()
        return comments
    }

    fun deleteComment(bookNumber: Int, chapter: Int, verse: Int, comment: String) {
        val db =
            helper.openDatabase(readOnly = false)
        db.delete(
            "comments",
            "book_number = ? AND chapter = ? AND verse = ? AND comment = ?",
            arrayOf(bookNumber.toString(), chapter.toString(), verse.toString(), comment)
        )
        db.close()
    }


    fun deleteNote(bookNumber: Int, chapter: Int, verse: Int, note: String) {
        val db = helper.openDatabase(readOnly = false) // abrir en modo escritura
        db.delete(
            "notes",
            "book_number = ? AND chapter = ? AND verse = ? AND note = ?",
            arrayOf(bookNumber.toString(), chapter.toString(), verse.toString(), note)
        )
        db.close()
    }


    // Devuelve Pair(book_number, long_name)
    fun getBooks(): List<Pair<Int, String>> {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT book_number, long_name FROM books ORDER BY book_number",
            null
        )
        val list = mutableListOf<Pair<Int, String>>()
        while (cursor.moveToNext()) {
            list.add(cursor.getInt(0) to cursor.getString(1))
        }
        cursor.close()
        db.close()
        return list
    }

    fun getBookName(bookNumber: Int): String? {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT long_name FROM books WHERE book_number=?",
            arrayOf(bookNumber.toString())
        )
        val name = if (cursor.moveToFirst()) cursor.getString(0) else null
        cursor.close()
        db.close()
        return name
    }


    fun getBook(bookNumber: Int): List<BibleItem> {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT chapter, verse, text FROM verses WHERE book_number=? ORDER BY chapter, verse",
            arrayOf(bookNumber.toString())
        )

        val list = mutableListOf<BibleItem>()
        var currentChapter = -1

        while (cursor.moveToNext()) {
            val chapter = cursor.getInt(0)
            val verse = cursor.getInt(1)
            val text = cursor.getString(2)

            if (chapter != currentChapter) {
                list.add(BibleItem.Chapter(chapter))
                currentChapter = chapter
            }
            list.add(BibleItem.Verse(bookNumber, chapter, verse, text))
        }

        cursor.close()
        db.close()
        return list
    }

    fun addNote(bookNumber: Int, chapter: Int, verse: Int, note: String) {
        val db = helper.openDatabase(readOnly = false) // 🔹 abrir en modo escritura
        val stmt = db.compileStatement(
            "INSERT INTO notes (book_number, chapter, verse, note) VALUES (?, ?, ?, ?)"
        )
        stmt.bindLong(1, bookNumber.toLong())
        stmt.bindLong(2, chapter.toLong())
        stmt.bindLong(3, verse.toLong())
        stmt.bindString(4, note)
        stmt.executeInsert()
        db.close()
    }


    fun getNote(bookNumber: Int, chapter: Int, verse: Int): String? {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT note FROM notes WHERE book_number=? AND chapter=? AND verse=?",
            arrayOf(bookNumber.toString(), chapter.toString(), verse.toString())
        )
        val note = if (cursor.moveToFirst()) cursor.getString(0) else null
        cursor.close()
        db.close()
        return note
    }

    fun getNotes(bookNumber: Int, chapter: Int, verse: Int): List<String> {
        val db = helper.openDatabase(readOnly = true)
        val cursor = db.rawQuery(
            "SELECT note FROM notes WHERE book_number=? AND chapter=? AND verse=?",
            arrayOf(bookNumber.toString(), chapter.toString(), verse.toString())
        )
        val notes = mutableListOf<String>()
        while (cursor.moveToNext()) {
            notes.add(cursor.getString(0))
        }
        cursor.close()
        db.close()
        return notes
    }


    // Cantidad de capítulos del libro (requiere que tu DB tenga esa info; si no, calcula por max(chapter))
    fun getChapterCount(bookNumber: Int): Int {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT MAX(chapter) FROM verses WHERE book_number=?",
            arrayOf(bookNumber.toString())
        )
        val count = if (cursor.moveToFirst()) cursor.getInt(0) else 1
        cursor.close()
        db.close()
        return count
    }

    // Lista de versículos del capítulo (devuelve el texto; si solo querés índices, podés cambiar)
    fun getVerses(bookNumber: Int, chapter: Int): List<String> {
        val db = helper.openDatabase()
        val cursor = db.rawQuery(
            "SELECT text FROM verses WHERE book_number=? AND chapter=? ORDER BY verse",
            arrayOf(bookNumber.toString(), chapter.toString())
        )
        val list = mutableListOf<String>()
        while (cursor.moveToNext()) {
            list.add(cursor.getString(0))
        }
        cursor.close()
        db.close()
        return list
    }


}