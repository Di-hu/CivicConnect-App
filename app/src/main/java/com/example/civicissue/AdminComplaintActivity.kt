package com.example.civicissue

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class AdminComplaintActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var searchBox: EditText
    private lateinit var spinner: Spinner


    private lateinit var totalCard: TextView
    private lateinit var doneCard: TextView
    private lateinit var processCard: TextView
    private lateinit var pendingCard: TextView

    private val fullList = ArrayList<Complaint>()
    private val filteredList = ArrayList<Complaint>()

    private lateinit var adapter: AdminComplaintAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_complaint)

        recycler = findViewById(R.id.recyclerView)
        searchBox = findViewById(R.id.searchBox)
        spinner = findViewById(R.id.filterSpinner)

        totalCard = findViewById(R.id.totalCard)
        doneCard = findViewById(R.id.doneCard)
        processCard = findViewById(R.id.processCard)
        pendingCard = findViewById(R.id.pendingCard)

        recycler.layoutManager = LinearLayoutManager(this)

        adapter = AdminComplaintAdapter(filteredList)
        recycler.adapter = adapter

        setupFilter()
        setupSearch()
        loadData()
    }


    private fun setupFilter() {
        val list = arrayOf("All", "Electricity", "Water", "Road", "Garbage", "Other")

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            list
        )

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                applyFilter()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    // 🔥 SEARCH
    private fun setupSearch() {
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                applyFilter()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    // 🔥 LOAD DATA FROM FIREBASE
    private fun loadData() {

        val ref = FirebaseDatabase.getInstance().getReference("Complaints")

        ref.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                fullList.clear()

                var total = 0
                var done = 0
                var processing = 0
                var pending = 0

                for (data in snapshot.children) {

                    val item = data.getValue(Complaint::class.java)

                    if (item != null && data.key != null) {

                        item.id = data.key!!   // 🔥 MUST

                        total++

                        when (item.status) {
                            "Done" -> done++
                            "Processing" -> processing++
                            "Pending" -> pending++
                        }

                        fullList.add(item)
                    }
                }

                // 🔥 UPDATE DASHBOARD CARDS
                totalCard.text = "Total\n$total"
                doneCard.text = "Done\n$done"
                processCard.text = "Processing\n$processing"
                pendingCard.text = "Pending\n$pending"

                applyFilter()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@AdminComplaintActivity, "Error loading data", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // 🔥 APPLY FILTER + SEARCH
    private fun applyFilter() {

        val selected = spinner.selectedItem?.toString() ?: "All"
        val search = searchBox.text.toString().lowercase()

        filteredList.clear()

        for (item in fullList) {

            val matchType =
                selected == "All" || item.issueType.equals(selected, true)

            val matchSearch =
                item.issueType.lowercase().contains(search) ||
                        item.description.lowercase().contains(search)

            if (matchType && matchSearch) {
                filteredList.add(item)
            }
        }

        adapter.notifyDataSetChanged()
    }
}