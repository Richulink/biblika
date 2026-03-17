package com.example.biblikalearn

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import com.example.biblikalearn.ui.db.ExamDatabaseHelper

class InitActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_init)

        // Aplicar colores de la app al status y navigation bar
        val primaryColor = ContextCompat.getColor(this, R.color.primary_light)
        window.statusBarColor = primaryColor
        window.navigationBarColor = primaryColor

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



