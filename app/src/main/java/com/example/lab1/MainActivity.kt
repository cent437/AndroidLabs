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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
        val themeManager = ThemeManager(this)

        setContent {

            var isDarkTheme by remember { mutableStateOf(themeManager.getTheme()) }
            MaterialTheme(colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation(
                        isDarkTheme = isDarkTheme,
                        onThemeChange = {
                            isDarkTheme = it
                            themeManager.saveTheme(it)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    val navController = rememberNavController()
    val viewModel: UserViewModel = viewModel()

    NavHost(navController = navController, startDestination = "hello") {
        composable("hello") {
            HelloScreen(viewModel, isDarkTheme, onThemeChange,
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToEntered = { navController.navigate("entered") })
        }
        composable("register") {
            RegisterScreen(viewModel, isDarkTheme, onRegisterSuccess = {
                navController.navigate("entered") { popUpTo("hello") { inclusive = true } }
            }, onBack = { navController.popBackStack() })
        }
        composable("entered") {
            EnteredScreen(viewModel,
                onNavigateToProfile = { navController.navigate("profile/${viewModel.currentUser.value?.id}") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToAdmin = { navController.navigate("admin") },
                onLogout = { navController.navigate("hello") { popUpTo(0) } })
        }
        composable("admin") {
            AdminScreen(viewModel, onBack = { navController.popBackStack() }, onUserClick = { userId ->
                navController.navigate("profile/$userId")
            })
        }
        composable("profile/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull() ?: 0
            ProfileScreen(viewModel, userId, onBack = { navController.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(viewModel, isDarkTheme, onThemeToggle = onThemeChange, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun HelloScreen(viewModel: UserViewModel, isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit, onNavigateToRegister: () -> Unit, onNavigateToEntered: () -> Unit) {
    val context = LocalContext.current
    val email by viewModel.currentEmail
    val password by viewModel.currentPassword

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Логотип", fontSize = 20.sp, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(value = email, onValueChange = { viewModel.currentEmail.value = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
        OutlinedTextField(value = password, onValueChange = { viewModel.currentPassword.value = it }, label = { Text("Пароль") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))

        Button(onClick = {
            if (email.isEmpty() || password.isEmpty()) Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show()
            else viewModel.login(email, password) { onNavigateToEntered() }
        }, modifier = Modifier.padding(top = 16.dp)) { Text("Войти") }

        Text("Нет аккаунта?", modifier = Modifier.padding(top = 16.dp))
        Button(onClick = onNavigateToRegister) { Text("Зарегистрироваться") }

        Button(onClick = { onThemeChange(!isDarkTheme) }, modifier = Modifier.padding(top = 16.dp)) {
            Text(if (isDarkTheme) "Светлая тема" else "Темная тема")
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = { (context as? ComponentActivity)?.finishAffinity() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
            Text("Выход", color = MaterialTheme.colorScheme.onError)
        }
    }
}

@Composable
fun RegisterScreen(viewModel: UserViewModel, isDarkTheme: Boolean, onRegisterSuccess: () -> Unit, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fio by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("not set") }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }

    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> avatarUri = uri }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Регистрация", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = fio, onValueChange = { fio = it }, label = { Text("ФИО") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Дата рождения") }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = gender == "Мужской", onClick = { gender = "Мужской" })
            Text("Мужской")
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(selected = gender == "Женский", onClick = { gender = "Женский" })
            Text("Женский")
        }
        if (avatarUri != null) {
            AsyncImage(model = avatarUri, contentDescription = "Аватар", modifier = Modifier.size(150.dp).padding(8.dp))
        }
        Button(onClick = { pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
            Text("Выбрать изображение")
        }
        Button(onClick = {
            if (email.isNotBlank() && password.isNotBlank()) {
                viewModel.register(email, password, fio, dob, gender, avatarUri?.toString(), isDarkTheme) {
                    onRegisterSuccess()
                }
            }
        }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) { Text("Зарегистрироваться") }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable
fun EnteredScreen(viewModel: UserViewModel, onNavigateToProfile: () -> Unit, onNavigateToSettings: () -> Unit, onNavigateToAdmin: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    val user = viewModel.currentUser.value
    val weatherText = viewModel.weatherInfo.value

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Привет, ${user?.fio ?: ""}", style = MaterialTheme.typography.headlineSmall)

        Button(onClick = onNavigateToProfile, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) { Text("Профиль") }
        Button(onClick = onNavigateToSettings, modifier = Modifier.fillMaxWidth()) { Text("Настройки") }

        if (user?.isAdmin == true) {
            Button(onClick = onNavigateToAdmin, modifier = Modifier.fillMaxWidth()) { Text("Администрирование") }
        }

        Button(onClick = { viewModel.fetchWeather() }, modifier = Modifier.fillMaxWidth()) { Text("Узнать погоду (API)") }
        if (weatherText.isNotEmpty()) {
            Text(weatherText, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp))
        }

        Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) { Text("Сообщить о проблеме") }

        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Выйти из аккаунта") }
        Button(onClick = { (context as? ComponentActivity)?.finishAffinity() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth()) {
            Text("Закрыть приложение", color = MaterialTheme.colorScheme.onError)
        }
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
                    val intent = Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse("mailto:support@example.com") }
                    context.startActivity(intent)
                    showDialog = false
                }) { Text("Написать") }
            }
        )
    }
}

@Composable
fun AdminScreen(viewModel: UserViewModel, onBack: () -> Unit, onUserClick: (Int) -> Unit) {
    LaunchedEffect(Unit) { viewModel.loadAllUsers() }
    val users = viewModel.allUsers.value

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Список пользователей", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
            items(users) { user ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { onUserClick(user.id) }) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ФИО: ${user.fio}")
                        Text("Email: ${user.email}")
                        Text("Админ: ${if (user.isAdmin) "Да" else "Нет"}")
                    }
                }
            }
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable
fun ProfileScreen(viewModel: UserViewModel, userId: Int, onBack: () -> Unit) {
    LaunchedEffect(Unit) { viewModel.loadAllUsers() }
    val users = viewModel.allUsers.value
    val user = users.find { it.id == userId }
    val isCurrentUserAdmin = viewModel.currentUser.value?.isAdmin == true

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Профиль", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 24.dp))
        Text("Email: ${user?.email ?: "Загрузка..."}", style = MaterialTheme.typography.bodyLarge)
        Text("ФИО: ${user?.fio ?: ""}", style = MaterialTheme.typography.bodyLarge)
        Text("Дата рождения: ${user?.dob ?: ""}", style = MaterialTheme.typography.bodyLarge)
        Text("Пол: ${user?.gender ?: ""}", style = MaterialTheme.typography.bodyLarge)
        Text("Админ: ${if (user?.isAdmin == true) "Да" else "Нет"}", style = MaterialTheme.typography.bodyLarge)

        if (isCurrentUserAdmin && user?.isAdmin == false) {
            Button(onClick = { viewModel.makeAdmin(userId) }, modifier = Modifier.padding(top = 16.dp)) {
                Text("Сделать администратором")
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable
fun SettingsScreen(viewModel: UserViewModel, isDarkTheme: Boolean, onThemeToggle: (Boolean) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Настройки", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 24.dp))
        Button(onClick = {
            val newTheme = !isDarkTheme
            onThemeToggle(newTheme)
            viewModel.saveUserTheme(newTheme)
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isDarkTheme) "Включить светлую тему" else "Включить темную тему")
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}