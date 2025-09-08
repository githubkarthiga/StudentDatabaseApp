package com.example.studentdatabaseapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentdatabaseapp.databinding.ActivitySignInBinding

class SignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignInBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Log In button -> Dashboard
        binding.btnSignin.setOnClickListener {
            val username = binding.etSignInUsername.text.toString().trim()
            val password = binding.etSignInPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter username & password", Toast.LENGTH_SHORT).show()
            } else {
                val db = UserDatabaseHelper(this)
                val valid = db.checkUser(username, password)
                if (valid) {
                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                }
            }
        }


        // Apply span only for "Sign Up"
        setBoldColoredClickableSpan(
            textView = binding.tvSigninLink,
            fullText = "Don't have an account? Sign Up",
            clickablePart = "Sign Up",
            color = "#004D40"
        ) {
            // Action on click
            startActivity(Intent(this, SignUpActivity::class.java))
        }
        // Don't have an account? -> Sign Up
        binding.tvSigninLink.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }

    private fun setBoldColoredClickableSpan(
        textView: TextView,
        fullText: String,
        clickablePart: String,
        color: String,
        onClick: () -> Unit
    ) {
        val spannable = SpannableString(fullText)

        val startIndex = fullText.indexOf(clickablePart)
        val endIndex = startIndex + clickablePart.length

        if (startIndex != -1) {
            // Bold
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            // Clickable with custom color
            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    onClick()
                }

                override fun updateDrawState(ds: android.text.TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false   // remove underline
                    ds.color = Color.parseColor(color) // apply custom color
                }
            }
            spannable.setSpan(
                clickableSpan,
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        textView.text = spannable
        textView.movementMethod = LinkMovementMethod.getInstance()
    }


}
