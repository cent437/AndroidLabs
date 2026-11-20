package com.example.lab1

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton

import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia

class RegisterActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "RegisterActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)


        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etFIO = findViewById<EditText>(R.id.etFIO)
        val etDateOfBirth = findViewById<EditText>(R.id.etDateOfBirth)
        val rbMale = findViewById<RadioButton>(R.id.rbMale)
        val rbFemale = findViewById<RadioButton>(R.id.rbFemale)
        val ivAvatar = findViewById<ImageView>(R.id.ivAvatar)

        val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            // Callback is invoked after the user selects a media item or closes the
            // photo picker.
            if (uri != null) {
                Log.d("PhotoPicker", "Selected URI: $uri")
                try {
                    ivAvatar.setImageURI(uri)
                }catch (e: Exception)
                {
                    showErrorDialog("Unable to open picker: ${e.localizedMessage}")
                }

            } else {
                Log.d("PhotoPicker", "No media selected")
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        if (savedInstanceState != null) {
            etEmail.setText(savedInstanceState.getString(HelloActivity.KEY_EMAIL, ""))
            etPassword.setText(savedInstanceState.getString(HelloActivity.KEY_PASSWORD, ""))
            etFIO.setText(savedInstanceState.getString(HelloActivity.KEY_FIO, ""))
            etDateOfBirth.setText(savedInstanceState.getString(HelloActivity.KEY_DATE, ""))
        }
        findViewById<Button>(R.id.btnPickImage).setOnClickListener() {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        findViewById<Button>(R.id.btnRegister).setOnClickListener {

            if (etEmail.text.isEmpty()) {
                etEmail.error = getString(R.string.error_empty_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }
            if (etPassword.text.isEmpty()) {
                etPassword.error = getString(R.string.error_empty_password)
                etPassword.requestFocus()
                return@setOnClickListener
            }

            val intent = Intent(this, EnteredActivity::class.java).apply {
                putExtra(HelloActivity.KEY_FIO, etFIO.text.toString())
                putExtra(HelloActivity.KEY_EMAIL, etEmail.text.toString())
                putExtra(HelloActivity.KEY_DATE, etDateOfBirth.text.toString())
                if (rbMale.isChecked)
                {putExtra(HelloActivity.KEY_GENDER, rbMale.text.toString())}
                else if (rbFemale.isChecked)
                {putExtra(HelloActivity.KEY_GENDER, rbFemale.text.toString())}
                else {putExtra(HelloActivity.KEY_GENDER, "not set")}
            }

            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
    private fun showErrorDialog(message: String)
    {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK") {dialog, _ -> dialog.dismiss()}
            .show()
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

        outState.putString(HelloActivity.KEY_EMAIL, etEmail.text.toString())
        outState.putString(HelloActivity.KEY_PASSWORD, etPassword.text.toString())
    }
}