package com.example.biblikalearn.ui.data

data class CourseItem(
    val courseId: Int,
    val courseTitle: String,

    val groupId: Int?,
    val groupName: String?,
    val startDate: String?,
    val endDate: String?,

    val locationName: String?,

    val capacity: Int,
    val studentsCount: Int,

    val totalClasses: Int,
    val completedClasses: Int,

    val studiesCount: Int,

    // 🔥 NUEVO (NO rompe nada)
    var startFormatted: String = "--",
    var endFormatted: String = "--",
    var state: CourseState = CourseState.SIN_FIJAR
)

enum class CourseState {
    PENDIENTE,
    ACTIVO,
    FINALIZADO,
    SIN_FIJAR
}