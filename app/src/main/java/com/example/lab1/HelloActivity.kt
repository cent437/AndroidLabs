package com.example.lab1
import android.app.Activity
import android.os.Bundle
import android.os.PersistableBundle

class HelloActivity : Activity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_helloact)
    }
}