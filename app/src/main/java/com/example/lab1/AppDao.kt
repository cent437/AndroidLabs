package com.example.lab1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.delay

@Dao
interface AppDao {
    @Insert
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login(email: String, password: String): User?

    @Query("SELECT * FROM users ORDER BY id ASC")
    suspend fun getAllUsersWithDelay(): List<User>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUsersCount(): Int

    @Query("UPDATE users SET isAdmin = :isAdmin WHERE id = :userId")
    suspend fun updateAdminStatus(userId: Int, isAdmin: Boolean)

    @Query("UPDATE users SET isDarkTheme = :isDark WHERE id = :userId")
    suspend fun updateUserTheme(userId: Int, isDark: Boolean)

    @Insert
    suspend fun insertWeatherRecord(record: WeatherRecord)
}