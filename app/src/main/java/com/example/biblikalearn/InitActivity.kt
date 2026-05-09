package com.example.biblikalearn

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import com.example.biblikalearn.ui.db.ExamDatabaseHelper
import com.example.biblikalearn.ui.db.StudyDatabaseHelper

class InitActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_init)

        // =============================
        // COLOR SISTEMA (igual que tenías)
        // =============================
        val typedValue = TypedValue()
        theme.resolveAttribute(R.attr.background_custom, typedValue, true)
        val color = ContextCompat.getColor(this, typedValue.resourceId)

        window.statusBarColor = color
        window.navigationBarColor = color

        // =============================
        // INICIALIZAR BASE DE DATOS
        // =============================
        val dbHelper = StudyDatabaseHelper(this)
        val db = dbHelper.writableDatabase
        db.close()

        // =============================
        // ESPERA Y NAVEGACIÓN
        // =============================
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 1500)
    }
}



