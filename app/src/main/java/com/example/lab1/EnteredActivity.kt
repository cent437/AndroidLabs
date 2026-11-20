package com.example.lab1

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class EnteredActivity : AppCompatActivity() {
    val list : ArrayList<String> = ArrayList();
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("RegisterActivity", "OnCreate")
        enableEdgeToEdge()
        setContentView(R.layout.activity_entered)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val fio = intent.getStringExtra(HelloActivity.KEY_FIO) ?: ""
        val email = intent.getStringExtra(HelloActivity.KEY_EMAIL) ?: ""
        val dob = intent.getStringExtra(HelloActivity.KEY_DATE) ?: ""
        val gender = intent.getStringExtra(HelloActivity.KEY_GENDER) ?: ""
        val table = findViewById<ListView>(R.id.lvTable)
        list.add("ФИО: ${fio}\nEmail: ${email}\nПол: ${gender}\nДата рождения: ${dob}\n")

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, list)
        table.adapter = adapter
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java).apply {
                putExtra(HelloActivity.KEY_EMAIL, email)
                putExtra(HelloActivity.KEY_FIO, fio)
                putExtra(HelloActivity.KEY_DATE, dob)
                putExtra(HelloActivity.KEY_GENDER, gender)
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<Button>(R.id.btnBugReport).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:4071505")
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, HelloActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            finishAffinity()
        }
    }
}