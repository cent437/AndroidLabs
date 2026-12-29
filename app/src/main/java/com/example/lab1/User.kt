package com.example.lab1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val password: String,
    val fio: String,
    val dob: String,
    val gender: String,
    val avatarUri: String? = null,
    val isAdmin: Boolean = false,
    val isDarkTheme: Boolean = false
)