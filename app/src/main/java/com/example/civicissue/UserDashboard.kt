package com.example.civicissue


import android.content.Intent
import android.os.Bundle

import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class UserDashboard : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_dashboard)

        val recycler = findViewById<RecyclerView>(R.id.dashboardRecycler)

        val list = listOf(
            DashboardItem("Report Issue", R.drawable.img_6),
            DashboardItem("My Complaints", R.drawable.img_7),
            DashboardItem("Track Complaints", R.drawable.img_8),
            DashboardItem("Map", R.drawable.img_11),
            DashboardItem("AI Chatbot", R.drawable.img_10)
        )

        val adapter = DashboardAdapter(list) { item ->
            when (item.title) {
                "Report Issue" -> startActivity(Intent(this, ReportIssueActivity::class.java))
                "My Complaints" -> startActivity(Intent(this, MyComplaintsActivity::class.java))
                "Track Complaints" -> startActivity(Intent(this, TrackStatusActivity::class.java))
                "Map" -> startActivity(Intent(this, MapActivity::class.java))
                "AI Chatbot" -> startActivity(Intent(this, ChatbotActivity::class.java))
            }
        }

        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = adapter
    }
}