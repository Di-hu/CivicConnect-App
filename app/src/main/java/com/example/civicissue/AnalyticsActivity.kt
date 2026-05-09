package com.example.civicissue

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.database.*

class AnalyticsActivity : AppCompatActivity() {

    private lateinit var barChart: BarChart

    private lateinit var pendingCard: TextView
    private lateinit var processCard: TextView
    private lateinit var doneCard: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        barChart = findViewById(R.id.barChart)

        pendingCard = findViewById(R.id.pendingCard)
        processCard = findViewById(R.id.processCard)
        doneCard = findViewById(R.id.doneCard)

        loadData()
    }

    private fun loadData() {

        val ref = FirebaseDatabase.getInstance().getReference("Complaints")

        ref.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                var pending = 0
                var processing = 0
                var done = 0

                for (data in snapshot.children) {

                    val item = data.getValue(Complaint::class.java)

                    if (item != null) {

                        when (item.status) {
                            "Pending" -> pending++
                            "Processing" -> processing++
                            "Done" -> done++
                        }
                    }
                }

                // UPDATE CARDS
                pendingCard.text = "Pending\n$pending"
                processCard.text = "Processing\n$processing"
                doneCard.text = "Done\n$done"

                // UPDATE GRAPH
                updateChart(pending, processing, done)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateChart(pending: Int, processing: Int, done: Int) {

        val entries = ArrayList<BarEntry>()
        entries.add(BarEntry(0f, pending.toFloat()))
        entries.add(BarEntry(1f, processing.toFloat()))
        entries.add(BarEntry(2f, done.toFloat()))

        val dataSet = BarDataSet(entries, "Complaints")

        dataSet.setColors(
            Color.RED,
            Color.YELLOW,
            Color.GREEN
        )

        val data = BarData(dataSet)
        data.barWidth = 0.5f

        barChart.data = data

        val labels = listOf("Pending", "Processing", "Done")

        val xAxis = barChart.xAxis
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.granularity = 1f
        xAxis.position = XAxis.XAxisPosition.BOTTOM

        barChart.axisRight.isEnabled = false
        barChart.description.isEnabled = false

        barChart.animateY(1000)
        barChart.invalidate()
    }
}