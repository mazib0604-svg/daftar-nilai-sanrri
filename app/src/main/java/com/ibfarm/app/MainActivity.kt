
package com.ibfarm.app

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

    LaunchedEffect(Unit) {
        loggedIn = withContext(Dispatchers.IO) {
            SupabaseClient.client.auth.currentSessionOrNull() != null
        }
        checking = false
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
    } else if (loggedIn) {
        WelcomeScreen {
            loggedIn = false
        }
    } else {
        LoginScreen {
            loggedIn = true
        }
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
fun WelcomeScreen(onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "IB FARM",
            fontSize = 34.sp,
            color = androidx.compose.ui.graphics.Color(0xFF124B35),
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Login berhasil!")

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        SupabaseClient.client.auth.signOut()
                    }
                    onLogout()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFF124B35)
            )
        ) {
            Text("Keluar Akun")
        }
    }
}
