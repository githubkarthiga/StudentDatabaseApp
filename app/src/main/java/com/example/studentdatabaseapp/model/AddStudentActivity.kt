package com.example.studentdatabaseapp.model

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.studentdatabaseapp.UserDatabaseHelper
import com.example.studentdatabaseapp.databinding.ActivityAddStudentBinding
import java.io.ByteArrayOutputStream
import java.io.File

class AddStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddStudentBinding
    private lateinit var dbHelper: UserDatabaseHelper

    private var studentPhoto: ByteArray? = null
    private var latitude: Double? = null
    private var longitude: Double? = null

    companion object {
        private const val CAMERA_REQUEST = 101
        private const val MAP_REQUEST = 102
        private const val CAMERA_PERMISSION_CODE = 201
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = UserDatabaseHelper(this)

        // Capture photo
        binding.layoutUploadPhoto.setOnClickListener {
            if (checkCameraPermission()) {
                openCamera()
            } else {
                requestCameraPermission()
            }
        }

        // Pick location
        binding.etLocation.setOnClickListener {
            val intent = Intent(this, MapViewActivity::class.java)
            intent.putExtra("pick_mode", true)
            startActivityForResult(intent, MAP_REQUEST)
        }


        // Save student
        binding.btnSubmit.setOnClickListener {
            saveStudent()
        }
    }

    private fun saveStudent() {
        val name = binding.etName.text.toString().trim()

        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return
        }
        if (studentPhoto == null) {
            Toast.makeText(this, "Please capture a photo", Toast.LENGTH_SHORT).show()
            return
        }
        if (latitude == null || longitude == null) {
            Toast.makeText(this, "Please pick a location", Toast.LENGTH_SHORT).show()
            return
        }

        // Save the photo to app's storage and store the file path instead of raw bytes
        val photoPath = savePhotoToInternalStorage(studentPhoto!!)

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("photoPath", photoPath)
            put("latitude", latitude)
            put("longitude", longitude)
        }
        val result = db.insert("students", null, values)
        db.close()

        if (result != -1L) {
            Toast.makeText(this, "Student saved successfully", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to save student", Toast.LENGTH_SHORT).show()
        }
    }
    private fun savePhotoToInternalStorage(photoBytes: ByteArray): String {
        val fileName = "student_${System.currentTimeMillis()}.png"
        val file = File(filesDir, fileName)
        file.outputStream().use {
            it.write(photoBytes)
        }
        return file.absolutePath
    }

    // ----------------- Camera Permission Handling -----------------
    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAMERA_REQUEST)
    }

    // ----------------- Activity Results -----------------
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                CAMERA_REQUEST -> {
                    val photo = data?.extras?.get("data") as Bitmap
                    binding.ivPhoto.setImageBitmap(photo)

                    val stream = ByteArrayOutputStream()
                    photo.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    studentPhoto = stream.toByteArray()
                }

                MAP_REQUEST -> {
                    latitude = data?.getDoubleExtra("latitude", 0.0)
                    longitude = data?.getDoubleExtra("longitude", 0.0)
                    binding.etLocation.setText("Lat: $latitude, Lng: $longitude")


                }
            }
        }
    }
}
