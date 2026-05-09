package com.example.biblikalearn.ui.db

import android.content.ContentValues
import android.util.Log
import androidx.core.database.getIntOrNull
import androidx.core.database.getStringOrNull
import com.example.biblikalearn.ui.data.CourseItem
import com.example.biblikalearn.ui.data.Student
import com.example.biblikalearn.ui.data.Study
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.study.data.Task

class BibleRepository(private val helper: StudyDatabaseHelper) {

    // =============================
    // COURSES
    // =============================


    // =============================
// ESTUDIOS ↔ GRUPOS
// =============================

    fun assignSectionToGroup(
        groupId: Long,
        studyId: Long,
        sectionId: Long
    ) {
        val db = helper.writableDatabase

        val stmt = db.compileStatement("""
        INSERT INTO group_study_sections 
        (group_id, study_id, section_id, enabled)
        VALUES (?, ?, ?, 1)
    """)

        stmt.bindLong(1, groupId)
        stmt.bindLong(2, studyId)
        stmt.bindLong(3, sectionId)

        stmt.executeInsert()
        db.close()
    }

    fun toggleStudy(groupId: Long, studyId: Long) {
        val db = helper.writableDatabase

        val cursor = db.rawQuery(
            "SELECT id FROM group_studies WHERE group_id=? AND study_id=?",
            arrayOf(groupId.toString(), studyId.toString())
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        if (exists) {
            // ❌ eliminar asignación
            db.delete(
                "group_studies",
                "group_id=? AND study_id=?",
                arrayOf(groupId.toString(), studyId.toString())
            )
        } else {
            // ➕ agregar asignación con posición automática
            val posCursor = db.rawQuery(
                "SELECT COALESCE(MAX(position), 0) + 1 FROM group_studies WHERE group_id=?",
                arrayOf(groupId.toString())
            )

            val position = if (posCursor.moveToFirst()) posCursor.getInt(0) else 1
            posCursor.close()

            val stmt = db.compileStatement("""
            INSERT INTO group_studies (group_id, study_id, position)
            VALUES (?, ?, ?)
        """)

            stmt.bindLong(1, groupId)
            stmt.bindLong(2, studyId)
            stmt.bindLong(3, position.toLong())

            stmt.executeInsert()
        }

        db.close()
    }

    fun getAssignedStudyIds(groupId: Long): Set<Long> {
        val db = helper.readableDatabase

        val cursor = db.rawQuery(
            "SELECT study_id FROM group_studies WHERE group_id=?",
            arrayOf(groupId.toString())
        )

        val set = mutableSetOf<Long>()

        while (cursor.moveToNext()) {
            set.add(cursor.getLong(0))
        }

        cursor.close()
        db.close()

        return set
    }

    fun getAssignedStudentIds(groupId: Long): Set<Long> {
        val db = helper.readableDatabase

        val cursor = db.rawQuery(
            "SELECT student_id FROM group_students WHERE group_id=?",
            arrayOf(groupId.toString())
        )

        val result = mutableSetOf<Long>()

        while (cursor.moveToNext()) {
            result.add(cursor.getLong(0))
        }

        cursor.close()
        db.close()

        return result
    }

    fun assignStudy(groupId: Long, studyId: Long) {
        val db = helper.writableDatabase

        // 🔍 verificar si ya existe
        val cursor = db.rawQuery(
            "SELECT id FROM group_studies WHERE group_id=? AND study_id=?",
            arrayOf(groupId.toString(), studyId.toString())
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        if (exists) {
            db.close()
            return
        }

        // 📊 calcular posición
        val posCursor = db.rawQuery(
            "SELECT COALESCE(MAX(position), 0) + 1 FROM group_studies WHERE group_id=?",
            arrayOf(groupId.toString())
        )

        val position = if (posCursor.moveToFirst()) posCursor.getInt(0) else 1
        posCursor.close()

        // 💾 insertar
        val stmt = db.compileStatement("""
        INSERT INTO group_studies (group_id, study_id, position)
        VALUES (?, ?, ?)
    """)

        stmt.bindLong(1, groupId)
        stmt.bindLong(2, studyId)
        stmt.bindLong(3, position.toLong())

        stmt.executeInsert()
        db.close()
    }
    fun getAllStudents(): List<Student> {
        val db = helper.readableDatabase

        val cursor = db.query(
            "students",
            arrayOf("id", "name"),
            null, null, null, null, "name ASC"
        )

        val list = mutableListOf<Student>()

        while (cursor.moveToNext()) {
            list.add(
                Student(
                    id = cursor.getInt(0),
                    name = cursor.getString(1),
                    isSelected = false
                )
            )
        }

        cursor.close()
        db.close()

        return list
    }
    fun createLocation(
        name: String,
        address: String,
        type: String
    ): Long {

        val db = helper.writableDatabase

        // 🔍 evitar duplicados (más robusto)
        val cursor = db.rawQuery(
            "SELECT id FROM locations WHERE name=? AND address=?",
            arrayOf(name, address)
        )

        if (cursor.moveToFirst()) {
            val existingId = cursor.getLong(0)
            cursor.close()
            db.close()
            return existingId
        }
        cursor.close()

        // 💾 insertar
        val stmt = db.compileStatement("""
        INSERT INTO locations (name, address, type)
        VALUES (?, ?, ?)
    """)

        stmt.bindString(1, name)
        stmt.bindString(2, address)
        stmt.bindString(3, type)

        val id = stmt.executeInsert()
        db.close()

        return id
    }

    fun toggleStudent(groupId: Long, studentId: Long) {
        val db = helper.writableDatabase

        val cursor = db.rawQuery(
            "SELECT id FROM group_students WHERE group_id=? AND student_id=?",
            arrayOf(groupId.toString(), studentId.toString())
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        if (exists) {
            db.delete(
                "group_students",
                "group_id=? AND student_id=?",
                arrayOf(groupId.toString(), studentId.toString())
            )
        } else {
            val stmt = db.compileStatement("""
            INSERT INTO group_students (group_id, student_id)
            VALUES (?, ?)
        """)
            stmt.bindLong(1, groupId)
            stmt.bindLong(2, studentId)
            stmt.executeInsert()
        }

        db.close()
    }


    fun createGroup(
        courseId: Long,
        name: String?,
        startDate: String?,
        endDate: String?,
        capacity: Int,
        locationId: Long?
    ): Long {

        val db = helper.writableDatabase

        val stmt = db.compileStatement("""
        INSERT INTO groups 
        (course_id, name, start_date, end_date, capacity, location_id)
        VALUES (?, ?, ?, ?, ?, ?)
    """)

        stmt.bindLong(1, courseId)

        if (name != null) stmt.bindString(2, name) else stmt.bindNull(2)
        if (startDate != null) stmt.bindString(3, startDate) else stmt.bindNull(3)
        if (endDate != null) stmt.bindString(4, endDate) else stmt.bindNull(4)

        stmt.bindLong(5, capacity.toLong())

        if (locationId != null) stmt.bindLong(6, locationId) else stmt.bindNull(6)

        val id = stmt.executeInsert()
        db.close()

        return id
    }


    fun deleteCourse(courseId: Int) {
        val db = helper.writableDatabase
        db.delete("courses", "id = ?", arrayOf(courseId.toString()))
    }

    fun insertCourse(item: CourseItem): Long {
        val db = helper.writableDatabase

        val values = ContentValues().apply {
            put("title", item.courseTitle)

            // podés usar description o null
            put("description", item.groupName) // o null si no querés mezclar
        }

        return db.insert("courses", null, values)
    }
    fun createCourse(title: String, description: String?): Long {
        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            "INSERT INTO courses (title, description) VALUES (?, ?)"
        )

        stmt.bindString(1, title)
        if (description != null) stmt.bindString(2, description) else stmt.bindNull(2)

        val id = stmt.executeInsert()
        db.close()

        return id
    }
    fun assignStudent(groupId: Long, studentId: Long) {
        val db = helper.writableDatabase

        val stmt = db.compileStatement("""
        INSERT INTO group_students (group_id, student_id)
        VALUES (?, ?)
    """)

        stmt.bindLong(1, groupId)
        stmt.bindLong(2, studentId)

        stmt.executeInsert()
        db.close()
    }


    fun getCourseItems(): List<CourseItem> {
        val db = helper.readableDatabase

        val query = """
        SELECT 
            c.id,
            c.title,

            g.id,
            g.name,
            g.start_date,
            g.end_date,

            l.name,

            IFNULL(g.capacity, 0),

            COUNT(DISTINCT gs.student_id),
            COUNT(DISTINCT cl.id),
            IFNULL(SUM(CASE WHEN cl.completed = 1 THEN 1 ELSE 0 END), 0),
            COUNT(DISTINCT gst.study_id)

        FROM courses c
        LEFT JOIN groups g ON g.course_id = c.id
        LEFT JOIN locations l ON g.location_id = l.id
        LEFT JOIN group_students gs ON gs.group_id = g.id
        LEFT JOIN classes cl ON cl.group_id = g.id
        LEFT JOIN group_studies gst ON gst.group_id = g.id

        GROUP BY g.id
        ORDER BY c.id DESC
    """

        val cursor = db.rawQuery(query, null)

        val list = mutableListOf<CourseItem>()

        while (cursor.moveToNext()) {
            list.add(
                CourseItem(
                    courseId = cursor.getInt(0),
                    courseTitle = cursor.getString(1),

                    groupId = cursor.getIntOrNull(2),
                    groupName = cursor.getStringOrNull(3),
                    startDate = cursor.getStringOrNull(4),
                    endDate = cursor.getStringOrNull(5),

                    locationName = cursor.getStringOrNull(6),

                    capacity = cursor.getInt(7),
                    studentsCount = cursor.getInt(8),

                    totalClasses = cursor.getInt(9),
                    completedClasses = cursor.getInt(10),

                    studiesCount = cursor.getInt(11)
                )
            )
        }

        cursor.close()
        db.close()

        return list
    }
    // =============================
// STUDIES
// =============================

    fun getStudiesByTag(tag: String?): List<Study> {

        val db = helper.readableDatabase

        val selection: String?
        val selectionArgs: Array<String>?

        if (tag.isNullOrEmpty() || tag == "estudios") {
            selection = null
            selectionArgs = null
        } else {
            selection = "tags=?"
            selectionArgs = arrayOf(tag)
        }

        val cursor = db.query(
            "studies",
            arrayOf(
                "id",
                "title",
                "description",
                "tags",
                "created_at",
                "updated_at",
                "image_cover",
                "font_index",
                "font_size"
            ),
            selection,
            selectionArgs,
            null,
            null,
            "created_at DESC"
        )

        val studies = mutableListOf<Study>()

        while (cursor.moveToNext()) {

            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
            val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
            val tags = cursor.getString(cursor.getColumnIndexOrThrow("tags"))
            val createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
            val updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))

            val imageCover = cursor.getInt(cursor.getColumnIndexOrThrow("image_cover"))
            val fontIndex = cursor.getInt(cursor.getColumnIndexOrThrow("font_index"))
            val fontSize = cursor.getString(cursor.getColumnIndexOrThrow("font_size")) ?: "medium"

            // =========================
            // 🔥 DEBUG (IMPORTANTE)
            // =========================
            Log.d(
                "DB_READ_DEBUG",
                """
            READ STUDY:
            id=$id
            imageCover=$imageCover
            fontIndex=$fontIndex
            fontSize=$fontSize
            """.trimIndent()
            )

            studies.add(
                Study(
                    id = id,
                    title = title,
                    description = description,
                    tags = tags,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                    imageCover = imageCover,
                    fontIndex = fontIndex,
                    fontSize = fontSize
                )
            )
        }

        cursor.close()
        db.close()

        return studies
    }
    fun getStudies(): List<Study> {
        val db = helper.readableDatabase

        val cursor = db.query(
            "studies",
            arrayOf("id", "title", "description", "tags", "created_at", "updated_at", "image_cover"), // 👈 incluimos image_cover
            null, null, null, null,
            "created_at DESC"
        )

        val list = mutableListOf<Study>()

        while (cursor.moveToNext()) {
            list.add(
                Study(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getLong(4),
                    cursor.getLong(5),
                    cursor.getInt(6) // 👈 image_cover
                )
            )
        }

        cursor.close()
        db.close()
        return list
    }

    fun saveStudy(title: String, description: String?, tags: String?, imageCover: Int = 0): Long {
        val db = helper.writableDatabase

        val values = ContentValues().apply {
            put("title", title)
            put("description", description)
            put("tags", tags)
            put("created_at", System.currentTimeMillis())
            put("updated_at", System.currentTimeMillis())
            put("image_cover", imageCover) // 👈 nuevo campo
        }

        val id = db.insert("studies", null, values)
        db.close()

        return id
    }

    fun updateStudy(study: Study) {
        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            "UPDATE studies SET title=?, description=?, tags=?, updated_at=?, image_cover=? WHERE id=?"
        )

        stmt.bindString(1, study.title)
        if (study.description != null) stmt.bindString(2, study.description) else stmt.bindNull(2)
        if (study.tags != null) stmt.bindString(3, study.tags) else stmt.bindNull(3)
        stmt.bindLong(4, System.currentTimeMillis())
        stmt.bindLong(5, study.imageCover?.toLong() ?: 0L) // 👈 portada
        stmt.bindLong(6, study.id.toLong())

        stmt.executeUpdateDelete()
        db.close()
    }

    fun deleteStudy(studyId: Int) {
        val db = helper.writableDatabase
        db.delete("studies", "id=?", arrayOf(studyId.toString()))
        db.close()
    }

    // =============================
    // TASKS
    // =============================

    fun addTask(studyId: Int, title: String): Long {
        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            "INSERT INTO tasks (study_id, title, created_at, completed) VALUES (?, ?, ?, ?)"
        )

        stmt.bindLong(1, studyId.toLong())
        stmt.bindString(2, title)
        stmt.bindLong(3, System.currentTimeMillis())
        stmt.bindLong(4, 0)

        val id = stmt.executeInsert()

        db.close()
        return id
    }

    fun getTasksForStudy(studyId: Int): List<Task> {
        val db = helper.readableDatabase

        val cursor = db.query(
            "tasks",
            arrayOf("id", "study_id", "title", "created_at", "completed"),
            "study_id=?",
            arrayOf(studyId.toString()),
            null, null,
            "created_at DESC"
        )

        val tasks = mutableListOf<Task>()

        while (cursor.moveToNext()) {
            tasks.add(
                Task(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getString(2),
                    cursor.getLong(3),
                    cursor.getInt(4) == 1
                )
            )
        }

        cursor.close()
        db.close()
        return tasks
    }

    fun toggleTaskCompletion(taskId: Int, completed: Boolean) {
        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            "UPDATE tasks SET completed=? WHERE id=?"
        )

        stmt.bindLong(1, if (completed) 1 else 0)
        stmt.bindLong(2, taskId.toLong())

        stmt.executeUpdateDelete()
        db.close()
    }

    fun deleteTask(taskId: Int) {
        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            "DELETE FROM tasks WHERE id=?"
        )

        stmt.bindLong(1, taskId.toLong())
        stmt.executeUpdateDelete()

        db.close()
    }

    // =============================
    // SECTIONS
    // =============================

    fun saveSection(studyId: Int, title: String?, content: String?): Long {
        val db = helper.writableDatabase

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

    fun getSections(studyId: Int): List<StudySection> {
        val db = helper.readableDatabase

        val cursor = db.query(
            "study_sections",
            arrayOf("id", "study_id", "order_index", "title", "content"),
            "study_id=?",
            arrayOf(studyId.toString()),
            null, null,
            "order_index ASC"
        )

        val sections = mutableListOf<StudySection>()

        while (cursor.moveToNext()) {
            sections.add(
                StudySection(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getInt(2),
                    cursor.getString(3),
                    cursor.getString(4)
                )
            )
        }

        cursor.close()
        db.close()
        return sections
    }

    fun getSectionCount(studyId: Int): Int {
        val db = helper.readableDatabase

        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM study_sections WHERE study_id=?",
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

    fun updateSection(section: StudySection) {
        val db = helper.writableDatabase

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
        val db = helper.writableDatabase
        db.delete("study_sections", "id=?", arrayOf(sectionId.toString()))
        db.close()
    }


    fun updateStudyCover(
        studyId: Int,
        coverIndex: Int,
        fontIndex: Int,
        fontSize: String
    ) {

        val db = helper.writableDatabase

        val stmt = db.compileStatement(
            """
        UPDATE studies 
        SET 
            image_cover=?,
            font_index=?,
            font_size=?,
            updated_at=?
        WHERE id=?
        """.trimIndent()
        )

        stmt.bindLong(1, coverIndex.toLong())
        stmt.bindLong(2, fontIndex.toLong())
        stmt.bindString(3, fontSize)
        stmt.bindLong(4, System.currentTimeMillis())
        stmt.bindLong(5, studyId.toLong())

        val rows = stmt.executeUpdateDelete()

        Log.d(
            "StudyRepo",
            "Portada actualizada " +
                    "studyId=$studyId " +
                    "coverIndex=$coverIndex " +
                    "fontIndex=$fontIndex " +
                    "fontSize=$fontSize " +
                    "filas=$rows"
        )

        db.close()
    }
    fun getAssignedSectionIds(
        groupId: Long,
        studyId: Long
    ): List<Long> {

        val db = helper.readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT section_id 
        FROM group_study_sections 
        WHERE group_id=? AND study_id=?
        """,
            arrayOf(groupId.toString(), studyId.toString())
        )

        val list = mutableListOf<Long>()

        while (cursor.moveToNext()) {
            list.add(cursor.getLong(0))
        }

        cursor.close()
        db.close()

        return list
    }

    fun clearStudyAssignments(groupId: Long) {
        val db = helper.writableDatabase

        db.beginTransaction()
        try {
            db.delete(
                "group_studies",
                "group_id=?",
                arrayOf(groupId.toString())
            )

            db.delete(
                "group_study_sections",
                "group_id=?",
                arrayOf(groupId.toString())
            )

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getStudyById(studyId: Int): Study {

        val db = helper.readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT 
            id,
            title,
            description,
            tags,
            created_at,
            updated_at,
            image_cover,
            font_index,
            font_size
        FROM studies
        WHERE id = ?
        """.trimIndent(),
            arrayOf(studyId.toString())
        )

        var study = Study(
            id = studyId,
            title = "",
            description = null,
            tags = null,
            createdAt = 0L,
            updatedAt = 0L,
            imageCover = 0,
            fontIndex = 0,
            fontSize = "medium"
        )

        if (cursor.moveToFirst()) {

            study = Study(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                tags = cursor.getString(cursor.getColumnIndexOrThrow("tags")),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at")),
                imageCover = cursor.getInt(cursor.getColumnIndexOrThrow("image_cover")),
                fontIndex = cursor.getInt(cursor.getColumnIndexOrThrow("font_index")),
                fontSize = cursor.getString(cursor.getColumnIndexOrThrow("font_size")) ?: "medium"
            )
        }

        cursor.close()
        db.close()

        android.util.Log.d(
            "BibleRepository",
            """
        📦 getStudyById:
        id=${study.id}
        fontIndex=${study.fontIndex}
        fontSize=${study.fontSize}
        """.trimIndent()
        )

        return study
    }
}