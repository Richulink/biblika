package com.example.biblikalearn.ui.study.data

import com.example.biblikalearn.R

object CoverManager {

    const val FONT_SMALL = "small"
    const val FONT_MEDIUM = "medium"
    const val FONT_LARGE = "large"

    // 🔹 Covers
    val covers = listOf(
        R.drawable.acua_variante1,
        R.drawable.acua_variante2,
        R.drawable.acua_variante3,
        R.drawable.acua_variante4,
        R.drawable.acua_variante5,
        R.drawable.acua_variante6,
        R.drawable.acua_variante7,
        R.drawable.acua_variante8,
        R.drawable.acua_variante9,
        R.drawable.acua_variante10,
        R.drawable.acua_variante11,
        R.drawable.acua_variante12,
        R.drawable.acua_variante13,
        R.drawable.acua_variante14,
        R.drawable.solid_variante7,
        R.drawable.solid_variante8,
        R.drawable.solid_variante9,
        R.drawable.solid_variante4,
        R.drawable.solid_variante5,
        R.drawable.solid_variante6,
    )

    // 🔹 Fuentes disponibles
    val fonts = listOf(
        R.font.cinzel_extrabold,
        R.font.caveat_bold,
    )

    // 🔹 Tamaños disponibles
    val fontSizes = listOf(
        FONT_SMALL,
        FONT_MEDIUM,
        FONT_LARGE
    )

    fun getDrawableRes(index: Int): Int {
        val safeIndex = index.coerceIn(0, covers.size - 1)
        return covers[safeIndex]
    }

    fun getFontRes(index: Int): Int {
        val safeIndex = index.coerceIn(0, fonts.size - 1)
        return fonts[safeIndex]
    }

    fun getFontSize(index: Int): String {
        val safeIndex = index.coerceIn(0, fontSizes.size - 1)
        return fontSizes[safeIndex]
    }
}