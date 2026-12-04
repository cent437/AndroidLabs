package com.example.lab1


import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

data class UserData(
    val email: String,
    val password: String,
    val fio: String,
    val dob: String,
    val gender: String,
    val avatarUri: Uri? = null
)

class UserViewModel : ViewModel() {
    val userList = mutableStateListOf<UserData>()
    var currentEmail = mutableStateOf("")
    var currentPassword = mutableStateOf("")
}