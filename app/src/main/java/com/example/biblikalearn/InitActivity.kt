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

class InitActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_init)

        val typedValue = TypedValue()
        theme.resolveAttribute(R.attr.background_custom, typedValue, true)
        val color = ContextCompat.getColor(this, typedValue.resourceId)

// Aplicar a status y navigation bar
        window.statusBarColor = color
        window.navigationBarColor = color

        val dbFile = getDatabasePath("exam.db")

        if (!dbFile.exists()) {
            val dbHelper = ExamDatabaseHelper(this)
            dbHelper.writableDatabase.close()
            Log.d("InitActivity", "Base creada con tablas vacías")
        } else {
            Log.d("InitActivity", "Base ya existe")
        }

        // Simular breve espera para que se vea la pantalla de bienvenida
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }, 2000) // 2 segundos
    }
}



