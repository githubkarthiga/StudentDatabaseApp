package com.example.studentdatabaseapp.model

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.studentdatabaseapp.UserDatabaseHelper
import com.example.studentdatabaseapp.databinding.ActivityMapViewPickerBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import java.io.File

class MapViewPickerActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapViewPickerBinding
    private lateinit var mMap: GoogleMap
    private lateinit var dbHelper: UserDatabaseHelper
    private var studentMarkers = hashMapOf<Marker, Student>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapViewPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = UserDatabaseHelper(this)

        // Init map
        val mapFragment = supportFragmentManager
            .findFragmentById(com.example.studentdatabaseapp.R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        val students = dbHelper.getAllStudents()

        if (students.isNotEmpty()) {
            for (student in students) {
                val location = LatLng(student.lat, student.lng)

                // Convert photo to Bitmap for marker
                val imgFile = File(student.photoPath)
                var bitmap: Bitmap? = null
                if (imgFile.exists()) {
                    bitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                    bitmap = Bitmap.createScaledBitmap(bitmap, 120, 120, false)
                }

                val markerOptions = MarkerOptions()
                    .position(location)
                    .title(student.name)
                    .icon(
                        if (bitmap != null)
                            BitmapDescriptorFactory.fromBitmap(bitmap)
                        else
                            BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )

                val marker = mMap.addMarker(markerOptions)
                if (marker != null) {
                    studentMarkers[marker] = student
                }
            }

            // Move camera to first student
            val first = students[0]
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(first.lat, first.lng), 13f))
        }

        // When marker is clicked → show name
        mMap.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            true
        }

        // When info window is clicked → open Google Maps navigation
        mMap.setOnInfoWindowClickListener { marker ->
            val student = studentMarkers[marker]
            student?.let {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("geo:${it.lat},${it.lng}?q=${it.name}")
                )
                startActivity(intent)
            }
        }
    }
}