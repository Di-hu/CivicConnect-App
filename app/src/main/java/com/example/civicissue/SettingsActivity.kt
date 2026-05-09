package com.example.civicissue

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private var zoom = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {

        prefs = getSharedPreferences("admin_settings", MODE_PRIVATE)


        val theme = prefs.getString("theme", "Dark")
        if (theme == "Dark") {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val darkBtn = findViewById<Button>(R.id.darkBtn)
        val lightBtn = findViewById<Button>(R.id.lightBtn)
        val themeLabel = findViewById<TextView>(R.id.themeLabel)

        val zoomLabel = findViewById<TextView>(R.id.zoomLabel)
        val zoomIn = findViewById<Button>(R.id.zoomIn)
        val zoomOut = findViewById<Button>(R.id.zoomOut)
        val resetZoom = findViewById<Button>(R.id.resetZoom)

        val logoutBtn = findViewById<Button>(R.id.logoutBtn)


        zoom = prefs.getFloat("zoom", 1.0f)

        themeLabel.text = "Current: $theme"
        zoomLabel.text = "Scale: ${"%.2f".format(zoom)}x"


        darkBtn.setOnClickListener {
            prefs.edit().putString("theme", "Dark").apply()
            applyTheme(true)
        }

        lightBtn.setOnClickListener {
            prefs.edit().putString("theme", "Light").apply()
            applyTheme(false)
        }


        zoomIn.setOnClickListener {
            zoom += 0.1f
            saveZoom()
            recreate()
        }

        zoomOut.setOnClickListener {
            zoom -= 0.1f
            if (zoom < 0.7f) zoom = 0.7f
            saveZoom()
            recreate()
        }

        resetZoom.setOnClickListener {
            zoom = 1.0f
            saveZoom()
            recreate()
        }


        logoutBtn.setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }
    }

    private fun applyTheme(isDark: Boolean) {
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        recreate()
    }

    private fun saveZoom() {
        prefs.edit().putFloat("zoom", zoom).apply()
    }
}