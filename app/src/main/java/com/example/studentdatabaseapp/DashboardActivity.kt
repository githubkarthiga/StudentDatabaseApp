package com.example.studentdatabaseapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentdatabaseapp.databinding.ActivityDashboardBinding
import com.example.studentdatabaseapp.model.AddStudentActivity
import com.example.studentdatabaseapp.model.MapViewActivity
import com.example.studentdatabaseapp.model.MapViewPickerActivity
import com.example.studentdatabaseapp.model.ViewStudentActivity

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Add Student ---
        binding.cardAdd.setOnClickListener {
            startActivity(Intent(this, AddStudentActivity::class.java))
        }

        // --- View Students ---
        binding.cardView.setOnClickListener {
            startActivity(Intent(this, ViewStudentActivity::class.java))
        }

        // --- Map View ---
        binding.cardMap.setOnClickListener {
            startActivity(Intent(this, MapViewPickerActivity::class.java))
        }

     /*   // --- (Optional) Top Menu / Profile Circle ---
        binding.cardMap.setOnClickListener {
            Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show()
        }*/

        binding.circleIcon.setOnClickListener {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show()
        }
    }
}
