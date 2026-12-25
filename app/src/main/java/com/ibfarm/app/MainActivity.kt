
package com.ibfarm.app

import android.app.Activity
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.BackHandler
import io.github.jan.supabase.auth.handleDeeplinks
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private var isPasswordRecovery by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isPasswordRecovery =
            intent.data?.host == "reset-password"

        SupabaseClient.client.handleDeeplinks(intent)

        setContent {
            MaterialTheme {
                IBFarmAuth(
                    isPasswordRecovery = isPasswordRecovery,
                    onRecoveryComplete = {
                        isPasswordRecovery = false
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        isPasswordRecovery =
            intent.data?.host == "reset-password"

        SupabaseClient.client.handleDeeplinks(intent)
    }
}


@Composable
fun IBFarmAuth(
    isPasswordRecovery: Boolean,
    onRecoveryComplete: () -> Unit
) {
    var loggedIn by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(true) }
    var farms by remember { mutableStateOf<List<FarmInfo>>(emptyList()) }
    var selectedFarmId by remember { mutableStateOf<String?>(null) }
    var showCreateFarm by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loggedIn = withContext(Dispatchers.IO) {
            SupabaseClient.client.auth.currentSessionOrNull() != null
        }

        checking = false
    }

    LaunchedEffect(loggedIn) {
        if (loggedIn && !isPasswordRecovery) {
            checking = true

            try {
                farms = withContext(Dispatchers.IO) {
                    FarmRepository.getMyFarms()
                }
            } catch (e: Exception) {
                farms = emptyList()
            }

            checking = false
        }
    }

    if (checking) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (isPasswordRecovery) {
        ResetPasswordScreen {
            onRecoveryComplete()
            loggedIn = false
        }
    } else if (!loggedIn) {
        LoginScreen {
            checking = true
            loggedIn = true
        }
    } else if (showCreateFarm || farms.isEmpty()) {
        CreateFarmScreen { newFarmId ->
            showCreateFarm = false

            scope.launch {
                try {
                    val updatedFarms = withContext(Dispatchers.IO) {
                        FarmRepository.getMyFarms()
                    }

                    farms = updatedFarms
                    selectedFarmId = newFarmId
                } catch (e: Exception) {
                    farms = emptyList()
                    selectedFarmId = null
                }
            }
        }
    } else if (selectedFarmId == null) {
        FarmListScreen(
            farms = farms,
            onFarmSelected = { farmId ->
                selectedFarmId = farmId
            },
            onAddFarm = {
                showCreateFarm = true
            }
        )
    } else {
        val selectedFarm = farms.firstOrNull {
            it.id == selectedFarmId
        }

    WelcomeScreen(
      farmId = selectedFarmId ?: "",
      farmName = selectedFarm?.name ?: "Peternakan",
            onChangeFarm = {
                selectedFarmId = null
            },
            onAddFarm = {
                showCreateFarm = true
            },
            onLogout = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        SupabaseClient.client.auth.signOut()
                    }

                    loggedIn = false
                    farms = emptyList()
                    selectedFarmId = null
                    showCreateFarm = false
                }
            }
        )
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val green = androidx.compose.ui.graphics.Color(0xFF124B35)
    val sendPasswordReset = {
    if (!android.util.Patterns.EMAIL_ADDRESS
            .matcher(email.trim())
            .matches()
    ) {
        message = "Masukkan email yang benar terlebih dahulu."
    } else {
        scope.launch {
            loading = true
            message = ""

            try {
                withContext(Dispatchers.IO) {
                    SupabaseClient.client.auth.resetPasswordForEmail(
                        email = email.trim()
                    )
                }

                message = "Jika email terdaftar, tautan pemulihan akan dikirim. Silakan periksa inbox atau spam."

            } catch (e: Exception) {
                message = "Gagal mengirim email pemulihan. Silakan coba lagi."
            } finally {
                loading = false
            }
        }
    }
}

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.ui.graphics.Color(0xFFF4F7F4)
    ) {
        Column(
            modifier = Modifier
    .fillMaxSize()
    .imePadding()
    .verticalScroll(rememberScrollState())
    .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "IB FARM",
                fontSize = 34.sp,
                color = green,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Text(
                text = "Manajemen Peternakan Ayam",
                color = androidx.compose.ui.graphics.Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.ui.graphics.Color.White
                )
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = if (isRegister) "Buat Akun Baru" else "Selamat Datang",
                        fontSize = 23.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                   var passwordVisible by remember { mutableStateOf(false) }

OutlinedTextField(
    value = password,
    onValueChange = { password = it },
    label = { Text("Password") },
    singleLine = true,
    visualTransformation = if (passwordVisible) {
        androidx.compose.ui.text.input.VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    },
    trailingIcon = {
        TextButton(
            onClick = {
                passwordVisible = !passwordVisible
            }
        ) {
            Text(
                if (passwordVisible) "SEMBUNYIKAN" else "LIHAT"
            )
        }
    },
    modifier = Modifier.fillMaxWidth()
)
if (!isRegister) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(
            onClick = {
                sendPasswordReset()
            },
            enabled = !loading
        ) {
            Text(
                text = "Lupa Password?",
                color = green
            )
        }
    }
}
if (isRegister) {
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = confirmPassword,
        onValueChange = { confirmPassword = it },
        label = { Text("Konfirmasi Password") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth()
    )
}
                    Spacer(modifier = Modifier.height(16.dp))

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = green,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Button(
    onClick = {
       if (!android.util.Patterns.EMAIL_ADDRESS
        .matcher(email.trim())
        .matches()
) {
    message = "Format email belum benar."
    return@Button
}

if (password.length < 6) {
    message = "Password minimal 6 karakter."
    return@Button
}

        if (isRegister && password != confirmPassword) {
            message = "Konfirmasi password tidak sama."
            return@Button
        }

        scope.launch {
            loading = true
            message = ""

            try {
                withContext(Dispatchers.IO) {
                    if (isRegister) {
                        SupabaseClient.client.auth.signUpWith(Email) {
                            this.email = email.trim()
                            this.password = password
                        }
                    } else {
                        SupabaseClient.client.auth.signInWith(Email) {
                            this.email = email.trim()
                            this.password = password
                        }
                    }
                }

                if (isRegister) {
                    message = "Pendaftaran berhasil. Silakan periksa email untuk verifikasi, lalu login."
                    isRegister = false
                    password = ""
                    confirmPassword = ""
                } else {
                    onLoginSuccess()
                }

            } catch (e: Exception) {
                message = e.message ?: "Terjadi kesalahan. Silakan coba lagi."
            } finally {
                loading = false
            }
        }
    },
    modifier = Modifier
        .fillMaxWidth()
        .height(50.dp),
    enabled = !loading,
    colors = ButtonDefaults.buttonColors(
        containerColor = green
    )
) {
    if (loading) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = androidx.compose.ui.graphics.Color.White
        )
    } else {
        Text(if (isRegister) "DAFTAR" else "MASUK")
    }
}

                    TextButton(
                        onClick = {
                            isRegister = !isRegister
                            message = ""
                            confirmPassword = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isRegister)
                                "Sudah punya akun? Login"
                            else
                                "Belum punya akun? Daftar"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResetPasswordScreen(onSuccess: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val green = androidx.compose.ui.graphics.Color(0xFF124B35)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.ui.graphics.Color(0xFFF4F7F4)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "IB FARM",
                fontSize = 34.sp,
                color = green,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.ui.graphics.Color.White
                )
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        "Buat Password Baru",
                        fontSize = 22.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password Baru") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Konfirmasi Password Baru") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (message.isNotBlank()) {
                        Text(message, color = green)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Button(
                        onClick = {
                            if (password.length < 6) {
                                message = "Password minimal 6 karakter."
                                return@Button
                            }

                            if (password != confirmPassword) {
                                message = "Konfirmasi password tidak sama."
                                return@Button
                            }

                            scope.launch {
                                loading = true
                                message = ""

                                try {
                                    withContext(Dispatchers.IO) {
                                        SupabaseClient.client.auth.updateUser {
                                            this.password = password
                                        }
                                    }

                                    message = "Password berhasil diperbarui."

                                    withContext(Dispatchers.IO) {
                                        SupabaseClient.client.auth.signOut()
                                    }

                                    onSuccess()

                                } catch (e: Exception) {
                                    message = e.message
                                        ?: "Gagal memperbarui password."
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = green
                        )
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        } else {
                            Text("SIMPAN PASSWORD BARU")
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun WelcomeScreen(
    farmId: String,
    farmName: String,
    onChangeFarm: () -> Unit,
    onAddFarm: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabHistory = remember { mutableStateListOf<Int>() }
    var darkMode by remember { mutableStateOf(false) }
    var showCoopScreen by remember { mutableStateOf(false) }
    var lastBackPressed by remember { mutableLongStateOf(0L) }
    val context = LocalContext.current
    BackHandler {
    if (showCoopScreen) {
        showCoopScreen = false
    } else if (tabHistory.isNotEmpty()) {
        selectedTab = tabHistory.removeAt(tabHistory.lastIndex)
    } else {
        val currentTime = System.currentTimeMillis()

        if (currentTime - lastBackPressed < 2000) {
            (context as? Activity)?.finish()
        } else {
            lastBackPressed = currentTime
            Toast.makeText(
                context,
                "Tekan sekali lagi untuk keluar",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
    if (showCoopScreen) {
    CoopScreen(
        farmId = farmId,
        onBack = {
    showCoopScreen = false
    selectedTab = 0
}
    )
    return
}

    val green = androidx.compose.ui.graphics.Color(0xFF124B35)
    val gold = androidx.compose.ui.graphics.Color(0xFFD4AF5A)

    val colors = if (darkMode) {
        darkColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF4CAF80),
            secondary = gold,
            background = androidx.compose.ui.graphics.Color(0xFF101A15),
            surface = androidx.compose.ui.graphics.Color(0xFF1B2921)
        )
    } else {
        lightColorScheme(
            primary = green,
            secondary = gold,
            background = androidx.compose.ui.graphics.Color(0xFFF4F7F4),
            surface = androidx.compose.ui.graphics.Color.White
        )
    }

    val menu = listOf("Home", "Kandang", "Indukan", "Produksi", "Pembesaran", "Laporan")
val emojis = listOf("⌂", "🏠", "🐔", "🥚", "🐣", "▤")
    MaterialTheme(colorScheme = colors) {
        val scope = rememberCoroutineScope()

        Scaffold(
            containerColor = colors.background,
            bottomBar = {
                NavigationBar(containerColor = colors.surface) {
                    menu.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                          onClick = {
                            if (selectedTab != index) {
                                tabHistory.add(selectedTab)
                                    }

                        selectedTab = index

                            if (index == 1) {
                                showCoopScreen = true
                                } else {
                                showCoopScreen = false
                                }
                            },
                            icon = { Text(emojis[index]) },
                            label = { Text(title) }
                        )
                    }
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            "IB FARM",
            fontSize = 26.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = colors.primary
        )

        Text(
            "Manajemen Peternakan Ayam",
            fontSize = 12.sp,
            color = colors.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            farmName,
            fontSize = 16.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = colors.primary
        )
    }

    Column(
        horizontalAlignment = Alignment.End
    ) {
        TextButton(onClick = { darkMode = !darkMode }) {
            Text(if (darkMode) "☀️" else "🌙")
        }

        TextButton(onClick = onChangeFarm) {
            Text("Pindah")
        }

        TextButton(onClick = onAddFarm) {
            Text("+ Tambah")
        }

        TextButton(
            onClick = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        SupabaseClient.client.auth.signOut()
                    }
                    onLogout()
                }
            }
        ) {
            Text("Keluar")
        }
    }
}


                Spacer(modifier = Modifier.height(24.dp))

                when (selectedTab) {
                    0 -> {
                        Text(
                            "Selamat Datang!",
                            fontSize = 23.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = colors.onBackground
                        )

                        Text(
                            "Berikut ringkasan peternakan Anda.",
                            color = colors.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.primary
                            )
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "RINGKASAN PETERNAKAN",
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                val metrics = listOf(
                                    "Jumlah Indukan" to "0 ekor",
                                    "Telur Dierami" to "0 butir",
                                    "DOC Menetas" to "0 ekor",
                                    "Ayam Hidup" to "0 ekor",
                                    "Ayam Terjual" to "0 ekor",
                                    "Ayam Mati" to "0 ekor"
                                )

                                metrics.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { metric ->
                                            Card(
                                                modifier = Modifier.weight(1f),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = androidx.compose.ui.graphics.Color.White.copy(
                                                        alpha = 0.12f
                                                    )
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp)
                                                ) {
                                                    Text(
                                                        metric.first,
                                                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
                                                        fontSize = 11.sp
                                                    )

                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    Text(
                                                        metric.second,
                                                        color = androidx.compose.ui.graphics.Color.White,
                                                        fontSize = 18.sp,
                                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            "Menu Utama",
                            fontSize = 19.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = colors.onBackground
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val shortcuts = listOf(
                                       "🏠  Data Kandang" to 1,
                                       "🐔  Data Indukan" to 2,
                                       "🥚  Produksi Telur" to 3,
                                       "🐣  Pembesaran" to 4,
                                       "📊  Laporan" to 5
                         )

                        shortcuts.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { item ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(90.dp),
                                        onClick = { selectedTab = item.second },
                                        colors = CardDefaults.cardColors(
                                            containerColor = colors.surface
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(14.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                item.first,
                                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                                color = colors.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    else -> {
                        Text(
                            menu[selectedTab],
                            fontSize = 24.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = colors.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            "Modul ${menu[selectedTab]} akan kita bangun pada tahap berikutnya.",
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
