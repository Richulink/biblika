package com.example.biblikalearn.ui.data

data class StudyWithSections(
    val study: Study,
    val sections: MutableList<SectionItem>,
    var isSelected: Boolean = false
)

