package com.example.lab1

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class HelloActivity : Activity() {

    companion object {
        private const val TAG = "HelloActivity"
        public val KEY_FIO = "Fio"
        public val KEY_EMAIL = "Email"
        public val KEY_PASSWORD = "Passwd"
        public val KEY_DATE = "DateOfBirth"
        public val KEY_GENDER = "Gender"
        public var list : ArrayList<String> = ArrayList();
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        setContentView(R.layout.activity_helloact)

        val etEmail = findViewById<EditText>(R.id.editTextTextEmailAddress)
        val etPassword = findViewById<EditText>(R.id.editTextTextPassword)

        if (savedInstanceState != null) {
            etEmail.setText(savedInstanceState.getString(KEY_EMAIL, ""))
            etPassword.setText(savedInstanceState.getString(KEY_PASSWORD, ""))
        }

        val btnRegister = findViewById<Button>(R.id.register)
        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        val btnEnter = findViewById<Button>(R.id.enter)
        btnEnter.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_fill_email_password), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, EnteredActivity::class.java).apply {
                putExtra("email", email)
            }
            startActivity(intent)
        }

        val btnExit = findViewById<Button>(R.id.exit)
        btnExit.setOnClickListener {
            finishAffinity()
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

        val etEmail = findViewById<EditText>(R.id.editTextTextEmailAddress)
        val etPassword = findViewById<EditText>(R.id.editTextTextPassword)

        outState.putString(KEY_EMAIL, etEmail.text.toString())
        outState.putString(KEY_PASSWORD, etPassword.text.toString())
    }
}