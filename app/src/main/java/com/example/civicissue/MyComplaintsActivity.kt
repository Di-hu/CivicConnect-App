package com.example.civicissue


import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class MyComplaintsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var countText: TextView

    private val list = ArrayList<Complaint>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_complaints)

        recyclerView = findViewById(R.id.recyclerView)
        countText = findViewById(R.id.countText)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadComplaints()
    }

    private fun loadComplaints() {

        val ref = FirebaseDatabase.getInstance().getReference("Complaints")

        ref.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                list.clear()

                for (data in snapshot.children) {
                    val complaint = data.getValue(Complaint::class.java)
                    if (complaint != null) {
                        list.add(complaint)
                    }
                }

                recyclerView.adapter = ComplaintAdapter(list)

                // 🔥 Show count
                countText.text = "Total Complaints: ${list.size}"
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}