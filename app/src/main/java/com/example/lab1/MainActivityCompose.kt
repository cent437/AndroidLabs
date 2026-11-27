package com.example.lab1

import android.os.Bundle
import android.text.style.BackgroundColorSpan
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivityCompose : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Hello()

        }
    }
}
@Composable
@Preview
fun Hello()
{
    Text(text = "Hello compose", style = TextStyle(fontSize = 28.sp, color = Color.White), modifier =
    Modifier.padding(30.dp).background(Color.LightGray).padding(30.dp))
}
