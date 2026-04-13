package com.example.biblikalearn.ui.data
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class StudySection(
    val id: Int,
    val studyId: Int,
    val orderIndex: Int,
    val title: String?,
    val content: String?
) : Parcelable
