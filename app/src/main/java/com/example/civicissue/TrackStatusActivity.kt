package com.example.civicissue

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class TrackStatusActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val list = ArrayList<Complaint>()
    private lateinit var adapter: TrackAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_track_status)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TrackAdapter(list)
        recyclerView.adapter = adapter

        loadData()
    }

    private fun loadData() {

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

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}