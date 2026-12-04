package com.example.lab1

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DarkThemeRemember()
        }
    }

    @Composable
    fun DarkThemeRemember() {
        val systemDarkTheme = isSystemInDarkTheme()

        var isDarkTheme by remember { mutableStateOf(systemDarkTheme) }

        MaterialTheme(
            colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
        ) {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppNavigation(
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }

    @Composable
    fun AppNavigation(isDarkTheme: Boolean, onThemeChange: () -> Unit) {
        val navController = rememberNavController()
        val viewModel: UserViewModel = viewModel()

        NavHost(navController = navController, startDestination = "hello") {
            composable("hello") {
                HelloScreen(
                    viewModel, onNavigateToRegister = { navController.navigate("register") },
                    onNavigateToEntered = { navController.navigate("entered") })
            }
            composable("register") {
                RegisterScreen(viewModel, onRegisterSuccess = {
                    navController.navigate("entered") { popUpTo("hello") { inclusive = true } }
                }, onBack = { navController.popBackStack() })
            }
            composable("entered") {
                EnteredScreen(
                    viewModel,
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onLogout = { navController.navigate("hello") { popUpTo(0) } })
            }
            composable("profile") {
                ProfileScreen(viewModel, onBack = { navController.popBackStack() })
            }
            composable("settings") {
                SettingsScreen(
                    isDarkTheme,
                    onThemeToggle = onThemeChange,
                    onBack = { navController.popBackStack() })
            }
        }
    }


    @Composable
    fun HelloScreen(
        viewModel: UserViewModel,
        onNavigateToRegister: () -> Unit,
        onNavigateToEntered: () -> Unit
    ) {
        val context = LocalContext.current
        val email by viewModel.currentEmail
        val password by viewModel.currentPassword

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Логотип", fontSize = 20.sp, modifier = Modifier.padding(top = 16.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { viewModel.currentEmail.value = it },
                label = { Text("Email") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { viewModel.currentPassword.value = it },
                label = { Text("Пароль") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            Button(onClick = {
                if (email.isEmpty() || password.isEmpty()) Toast.makeText(
                    context,
                    "Заполните все поля",
                    Toast.LENGTH_SHORT
                ).show()
                else onNavigateToEntered()
            }, modifier = Modifier.padding(top = 16.dp)) { Text("Войти") }
            Text("Нет аккаунта?", modifier = Modifier.padding(top = 16.dp))
            Button(onClick = onNavigateToRegister) { Text("Зарегистрироваться") }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { (context as? ComponentActivity)?.finishAffinity() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Выход", color = MaterialTheme.colorScheme.onError) }
        }
    }

    @Composable
    fun RegisterScreen(
        viewModel: UserViewModel,
        onRegisterSuccess: () -> Unit,
        onBack: () -> Unit
    ) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var fio by remember { mutableStateOf("") }
        var dob by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf("not set") }
        var avatarUri by remember { mutableStateOf<Uri?>(null) }

        val pickMedia =
            rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                avatarUri = uri
            }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Регистрация", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Пароль") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fio,
                onValueChange = { fio = it },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Дата рождения") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = gender == "Мужской", onClick = { gender = "Мужской" })
                Text("Мужской")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = gender == "Женский", onClick = { gender = "Женский" })
                Text("Женский")
            }
            if (avatarUri != null) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = "Аватар",
                    modifier = Modifier
                        .size(150.dp)
                        .padding(8.dp)
                )
            }
            Button(onClick = { pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text(
                    "Выбрать изображение"
                )
            }
            Button(
                onClick = {
                    if (email.isNotBlank() && password.isNotBlank()) {
                        viewModel.userList.add(
                            UserData(
                                email,
                                password,
                                fio,
                                dob,
                                gender,
                                avatarUri
                            )
                        )
                        onRegisterSuccess()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) { Text("Зарегистрироваться") }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
        }
    }

    @Composable
    fun EnteredScreen(
        viewModel: UserViewModel,
        onNavigateToProfile: () -> Unit,
        onNavigateToSettings: () -> Unit,
        onLogout: () -> Unit
    ) {
        val context = LocalContext.current
        var showDialog by remember { mutableStateOf(false) }

        Column(modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)) {
            Button(
                onClick = onNavigateToProfile,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Профиль") }
            Button(
                onClick = onNavigateToSettings,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Настройки") }

            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Сообщить о проблеме") }

            // Аналог ListView в Compose - это LazyColumn (вертикальный)
            // или LazyRow (горизонтальный). Заменяем на LazyRow.
            LazyRow(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp), // Отступ между карточками
               // contentPadding = PaddingValues(horizontal = 16.dp) // Отступы по краям экрана
            ) {
                items(viewModel.userList) { user ->
                    Card(
                        modifier = Modifier
                            .fillParentMaxWidth(0.7f) // 70% от ширины экрана
                            .fillMaxHeight(0.3f) // (Опционально) Можно задать высоту, чтобы карточки не растягивались на весь экран
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "ФИО: ${user.fio}\nEmail: ${user.email}\nПол: ${user.gender}\nДата рождения: ${user.dob}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Выйти из аккаунта") }
            Button(
                onClick = { (context as? ComponentActivity)?.finishAffinity() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Закрыть приложение", color = MaterialTheme.colorScheme.onError) }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Как сообщить о проблеме?") },
                text = { Text("Выберите удобный способ связи:") },
                confirmButton = {
                    TextButton(onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:4071505"))
                        context.startActivity(intent)
                        showDialog = false
                    }) { Text("Позвонить") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:support@example.com")
                        }
                        context.startActivity(intent)
                        showDialog = false
                    }) { Text("Написать") }
                }
            )
        }
    }

    @Composable
    fun ProfileScreen(viewModel: UserViewModel, onBack: () -> Unit) {
        val user = viewModel.userList.lastOrNull()
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)) {
            Text(
                "Профиль",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            Text("Email: ${user?.email ?: "Не указан"}", style = MaterialTheme.typography.bodyLarge)
            Text("ФИО: ${user?.fio ?: "Не указан"}", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Дата рождения: ${user?.dob ?: "Не указана"}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text("Пол: ${user?.gender ?: "Не указан"}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
        }
    }

    @Composable
    fun SettingsScreen(isDarkTheme: Boolean, onThemeToggle: () -> Unit, onBack: () -> Unit) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)) {
            Text(
                "Настройки",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            Button(onClick = onThemeToggle, modifier = Modifier.fillMaxWidth()) {
                Text(if (isDarkTheme) "Включить светлую тему" else "Включить темную тему")
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
        }
    }
}