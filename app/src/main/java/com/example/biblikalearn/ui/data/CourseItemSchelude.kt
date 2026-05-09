package com.example.biblikalearn.ui.data

class CourseItemSchelude {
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

        val studiesCount: Int
    )
}
