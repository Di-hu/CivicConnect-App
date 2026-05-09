package com.example.civicissue

import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.google.firebase.database.*
import java.util.*

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var db: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        db = FirebaseDatabase.getInstance().getReference("Complaints")

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Default India view
        val india = LatLng(28.6139, 77.2090)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(india, 5f))

        loadLocations()
    }

    private fun loadLocations() {

        db.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                mMap.clear()
                val geocoder = Geocoder(this@MapActivity, Locale.getDefault())

                for (data in snapshot.children) {

                    val complaint = data.getValue(Complaint::class.java)

                    if (complaint != null && complaint.location.isNotEmpty()) {

                        Log.d("MAP_DEBUG", "Location: ${complaint.location}")

                        try {
                            val list = geocoder.getFromLocationName(complaint.location, 1)

                            if (!list.isNullOrEmpty()) {

                                val latLng = LatLng(
                                    list[0].latitude,
                                    list[0].longitude
                                )

                                // 📍 Marker
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(latLng)
                                        .title(complaint.issueType)
                                        .snippet(complaint.location)
                                )

                                Log.d("MAP_DEBUG", "Marker added")

                            } else {
                                Log.d("MAP_DEBUG", "Geocoder FAILED")
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}