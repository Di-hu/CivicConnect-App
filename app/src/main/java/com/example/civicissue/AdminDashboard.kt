package com.example.civicissue

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminDashboard : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        val recycler = findViewById<RecyclerView>(R.id.dashboardRecycler)

        recycler.layoutManager = GridLayoutManager(this, 2)

        val list = listOf(
            AdminDashboardItem("Complaints", R.drawable.img_7),
            AdminDashboardItem("Map", R.drawable.img_11),
            AdminDashboardItem("Analytics", R.drawable.img_17),
            AdminDashboardItem("Notifications", R.drawable.img_18),
            AdminDashboardItem("AI", R.drawable.img_9),
            AdminDashboardItem("Settings", R.drawable.img_6)
        )

        val adapter = AdminDashboardAdapter(list) { item ->

            when (item.title) {
                "Complaints" -> startActivity(Intent(this, AdminComplaintActivity::class.java))
                "Map" -> startActivity(Intent(this, AdminMapActivity::class.java))
                "Analytics" -> startActivity(Intent(this, AnalyticsActivity::class.java))
                "Notifications" -> startActivity(Intent(this, AdminNotificationActivity::class.java))
                "AI" -> startActivity(Intent(this, AIActivity::class.java))
                "Settings" -> startActivity(Intent(this, SettingsActivity::class.java))
            }
        }

        recycler.adapter = adapter
    }
}