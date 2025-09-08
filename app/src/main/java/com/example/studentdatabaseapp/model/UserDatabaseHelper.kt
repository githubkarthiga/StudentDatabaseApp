package com.example.studentdatabaseapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.studentdatabaseapp.model.Student

class UserDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "student_db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        // Create users table
        db.execSQL(
            "CREATE TABLE users(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE, " +
                    "password TEXT)"
        )

        // Create students table (store photoPath as TEXT instead of BLOB)
        db.execSQL(
            "CREATE TABLE students(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "photoPath TEXT," +   // store image path as string
                    "latitude REAL," +
                    "longitude REAL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS students")
        onCreate(db)
    }

    // Insert user only if username does not exist
    fun insertUser(username: String, password: String): Boolean {
        if (isUserExists(username)) {
            return false // Username already exists
        }

        val db = writableDatabase
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
        }
        val result = db.insert("users", null, values)
        db.close()
        return result != -1L
    }

    // Check if user exists (for signup validation)
    fun isUserExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE username=?",
            arrayOf(username)
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // Validate user credentials (for login)
    fun checkUser(username: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE username=? AND password=?",
            arrayOf(username, password)
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // ✅ Insert student
    fun insertStudent(student: Student): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", student.name)
            put("photoPath", student.photoPath)
            put("latitude", student.lat)
            put("longitude", student.lng)
        }
        val result = db.insert("students", null, values)
        db.close()
        return result != -1L
    }

    // ✅ Get all students
    fun getAllStudents(): List<Student> {
        val students = mutableListOf<Student>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM students", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                val photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath")) ?: ""
                val lat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"))
                val lng = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))

                val student = Student(id, name, photoPath, lat, lng)
                students.add(student)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return students
    }
}
