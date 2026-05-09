package com.example.civicissue

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class RoleDashboard : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        setContentView(R.layout.activity_role_dashboard)

        val adminCard = findViewById<CardView>(R.id.adminCard)
        val userCard = findViewById<CardView>(R.id.userCard)

    
        adminCard.setOnClickListener {
            Toast.makeText(this, "Admin Selected", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, AdminDashboard::class.java))
            finish()
        }


        userCard.setOnClickListener {
            Toast.makeText(this, "User Selected", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, UserDashboard::class.java))
            finish()
        }
    }
}