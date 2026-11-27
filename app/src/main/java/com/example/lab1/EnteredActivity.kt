package com.example.lab1

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import android.util.Log
import android.widget.Button
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class EnteredActivity : AppCompatActivity() {

    companion object {
        private const val KEY_LIST = "KEY_LIST"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("RegisterActivity", "OnCreate")

        setContentView(R.layout.activity_entered)

        val fio = intent.getStringExtra(HelloActivity.KEY_FIO) ?: ""
        val email = intent.getStringExtra(HelloActivity.KEY_EMAIL) ?: ""
        val dob = intent.getStringExtra(HelloActivity.KEY_DATE) ?: ""
        val gender = intent.getStringExtra(HelloActivity.KEY_GENDER) ?: ""
        val table = findViewById<ListView>(R.id.lvTable)
        if (savedInstanceState != null) {
            HelloActivity.list = savedInstanceState.getStringArrayList(KEY_LIST) ?: ArrayList()
        } else {
            // Инициализация при самом первом запуске
            HelloActivity.list.add("ФИО: ${fio}\nEmail: ${email}\nПол: ${gender}\nДата рождения: ${dob}\n")
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, HelloActivity.list)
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

            intent.putStringArrayListExtra("USER_LIST", HelloActivity.list)
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            finishAffinity()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_LIST, HelloActivity.list)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        HelloActivity.list = savedInstanceState.getStringArrayList(KEY_LIST) ?: ArrayList()
    }
}
//@Composable
//@Preview
//fun Buttons()
//{
//    val colElementStyle = TextStyle(
//        fontSize = 28.sp,
//        color = Color.Cyan,super.onRestoreInstanceState(savedInstanceState)
//        fontWeight = FontWeight.Bold,
//        textAlign = TextAlign.Center
//    )
//    val colElementModifier = Modifier.fillMaxWidth().height(40.dp).padding(5.dp)
//        .clip(CircleShape)
//        .background(color = Color.White)
//        .border(width = 2.dp, color = Color.Yellow, shape = CircleShape)
//    Column(modifier = Modifier.height(600.dp)
//        .padding(10.dp)
//        .background(Color.LightGray)
//        .fillMaxWidth()
//        .padding(30.dp),
//        verticalArrangement = Arrangement.Top, Alignment.CenterHorizontally
//    ) {
//        for (i in 1..5){
//            val clicksState = remember { mutableStateOf(0) }
//            val onClicksChange = {value : Int -> clicksState.value = value}
//            Text("Element " + i.toString() + " clicked: ${clicksState.value}", style = colElementModifier.clickable(onClicksChange(clicksState.value+1)))
//        }
//
//    }
//}