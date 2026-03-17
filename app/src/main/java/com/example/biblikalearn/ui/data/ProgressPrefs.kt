package com.example.biblikalearn.ui.data

import android.content.Context

object ProgressPrefs {
    private const val PREFS_NAME = "progress_prefs"

    fun getLevel(context: Context, topicId: Int): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt("level_$topicId", 1)
    }

    fun saveLevel(context: Context, topicId: Int, level: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt("level_$topicId", level).apply()
    }

    fun resetLevel(context: Context, topicId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt("level_$topicId", 1).apply()
    }

    fun resetAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}