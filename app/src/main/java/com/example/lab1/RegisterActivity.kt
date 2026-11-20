package com.example.lab1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "RegisterActivity"
        private const val Email = ""
        private const val Passwd = ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")

        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etFIO = findViewById<EditText>(R.id.etFIO)
        val etDateOfBirth = findViewById<EditText>(R.id.etDateOfBirth)

        val rbMale = findViewById<RadioButton>(R.id.rbMale)
        val rbFemale = findViewById<RadioButton>(R.id.rbFemale)
        val ivAvatar = findViewById<ImageView>(R.id.ivAvatar)

        if (savedInstanceState != null) {
            etEmail.setText(savedInstanceState.getString(Email, ""))
            etPassword.setText(savedInstanceState.getString(Passwd, ""))
            etFIO.setText(savedInstanceState.getString(Email, ""))
            etDateOfBirth.setText(savedInstanceState.getString(Passwd, ""))
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val fio = etFIO.text.toString().trim()
            val dob = etDateOfBirth.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = getString(R.string.error_empty_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword.error = getString(R.string.error_empty_password)
                etPassword.requestFocus()
                return@setOnClickListener
            }

            val intent = Intent(this, EnteredActivity::class.java).apply {
                putExtra("email", email)
                putExtra("fio", fio)
                putExtra("DateOfBirth", dob)
                if (rbMale.isChecked)
                {putExtra("Gender", rbMale.text)}
                else if (rbFemale.isChecked)
                {putExtra("Gender", rbFemale.text)}
                else {putExtra("Gender", "not set")}
            }

            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        Log.d(TAG, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(TAG, "onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        outState.putString(Email, etEmail.text.toString())
        outState.putString(Passwd, etPassword.text.toString())
    }
}