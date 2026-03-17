package com.example.biblikalearn.ui.data

import com.example.biblikalearn.R

object LearnProvider {
    fun getItems(): List<LearnItem> {
        return listOf(
            LearnItem(
                id = 1,
                title = "Geografía Bíblica",
                description = "Descubre territorios y ciudades de las Escrituras y cómo la geografía influye en los relatos bíblicos.",
                imageRes = R.drawable.geo,
                currentLevel = 2,
                maxLevel = 3
            ),
            LearnItem(
                id = 2,
                title = "Historia Bíblica",
                description = "Recorre los grandes eventos y personajes que marcaron la historia y tradición del pueblo bíblico.",
                imageRes = R.drawable.history,
                currentLevel = 1,
                maxLevel = 3
            ),
            LearnItem(
                id = 3,
                title = "Tanakh",
                description = "Explora la Ley y los Profetas, con enseñanzas religiosas, históricas y poéticas de las Escrituras hebreas.",
                imageRes = R.drawable.tanak,
                currentLevel = 3,
                maxLevel = 3
            )
        )
    }
}
