package com.example.lab1

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val email = intent.getStringExtra(HelloActivity.KEY_EMAIL) ?: ""
        val fio = intent.getStringExtra(HelloActivity.KEY_FIO) ?: ""
        val dob = intent.getStringExtra(HelloActivity.KEY_DATE) ?: ""
        val gender = intent.getStringExtra(HelloActivity.KEY_GENDER) ?: ""



        findViewById<TextView>(R.id.tvEmail).text =
            if (email.isEmpty()) getString(R.string.profile_no_email) else email

        findViewById<TextView>(R.id.tvFio).text =
            if (fio.isEmpty()) getString(R.string.profile_no_email) else fio

        findViewById<TextView>(R.id.tvDoB).text =
            if (dob.isEmpty()) getString(R.string.profile_no_email) else dob

        findViewById<TextView>(R.id.tvGender).text =
            if (gender.isEmpty()) getString(R.string.profile_no_email) else gender

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}