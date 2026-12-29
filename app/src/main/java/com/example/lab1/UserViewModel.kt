package com.example.lab1

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).appDao()
    private val gateway = WeatherGateway(dao)

    var currentUser = mutableStateOf<User?>(null)
    var allUsers = mutableStateOf<List<User>>(emptyList())
    var weatherInfo = mutableStateOf("")
    var currentEmail = mutableStateOf("")
    var currentPassword = mutableStateOf("")

    fun register(
        email: String,
        pass: String,
        fio: String,
        dob: String,
        gender: String,
        avatarUri: String?,
        isDarkTheme: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val count = dao.getUsersCount()
            val isFirst = count == 0
            val newUser = User(
                email = email, password = pass, fio = fio, dob = dob, gender = gender,
                avatarUri = avatarUri, isAdmin = isFirst, isDarkTheme = isDarkTheme
            )
            dao.insertUser(newUser)
            currentUser.value = newUser
            onSuccess()
        }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = dao.login(email, pass)
            if (user != null) {
                currentUser.value = user
                onSuccess()
            }
        }
    }

    fun loadAllUsers() {
        viewModelScope.launch {
            allUsers.value = dao.getAllUsersWithDelay()
        }
    }

    fun makeAdmin(userId: Int) {
        viewModelScope.launch {
            dao.updateAdminStatus(userId, true)
            loadAllUsers()
        }
    }

    fun saveUserTheme(isDark: Boolean) {
        val user = currentUser.value
        if (user != null) {
            viewModelScope.launch {
                dao.updateUserTheme(user.id, isDark)
                currentUser.value = user.copy(isDarkTheme = isDark)
            }
        }
    }

    fun fetchWeather() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            weatherInfo.value = "Загрузка..."
            gateway.fetchAndSaveWeather(user.id)
            weatherInfo.value = "Погода сохранена в БД!"
        }
    }
}