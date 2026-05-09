package com.example.civicissue

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.google.firebase.database.*

class AdminMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap

    private lateinit var title: TextView
    private lateinit var desc: TextView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_admin_map)

        title = findViewById(R.id.adminTitle)
        desc = findViewById(R.id.adminDesc)
        status = findViewById(R.id.adminStatus)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.adminMap) as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        googleMap.uiSettings.isZoomControlsEnabled = true

        loadComplaints()
    }

    private fun loadComplaints() {

        val ref = FirebaseDatabase.getInstance().getReference("Complaints")

        ref.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                googleMap.clear()

                for (data in snapshot.children) {

                    val item = data.getValue(Complaint::class.java)

                    if (item != null && item.latitude != 0.0) {

                        val position = LatLng(item.latitude, item.longitude)

                        val color = getMarkerColor(item.status)

                        val marker = googleMap.addMarker(
                            MarkerOptions()
                                .position(position)
                                .title(item.issueType)
                                .icon(BitmapDescriptorFactory.defaultMarker(color))
                        )

                        marker?.tag = item
                    }
                }

                googleMap.setOnMarkerClickListener {

                    val item = it.tag as Complaint

                    title.text = item.issueType
                    desc.text = item.description
                    status.text = "Status: ${item.status}"

                    true
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun getMarkerColor(status: String): Float {
        return when (status) {
            "Pending" -> BitmapDescriptorFactory.HUE_RED
            "Processing" -> BitmapDescriptorFactory.HUE_ORANGE
            "Done" -> BitmapDescriptorFactory.HUE_GREEN
            else -> BitmapDescriptorFactory.HUE_AZURE
        }
    }
}