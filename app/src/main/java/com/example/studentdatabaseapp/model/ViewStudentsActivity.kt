package com.example.studentdatabaseapp.model

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentdatabaseapp.R
import com.example.studentdatabaseapp.UserDatabaseHelper
import com.example.studentdatabaseapp.databinding.ActivityViewStudentsBinding

class ViewStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewStudentsBinding
    private lateinit var dbHelper: UserDatabaseHelper
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewStudentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = UserDatabaseHelper(this)
        val studentList: List<Student> = dbHelper.getAllStudents()

        adapter = StudentAdapter(studentList) { student ->
            // On student click, open details page
           val intent = Intent(this, AddStudentActivity::class.java)
            intent.putExtra("studentId", student.id)
            startActivity(intent)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }
}