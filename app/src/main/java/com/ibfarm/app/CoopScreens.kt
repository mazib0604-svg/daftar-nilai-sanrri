
package com.ibfarm.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CoopScreen(
    farmId: String,
    onBack: () -> Unit
) {
    var coops by remember { mutableStateOf<List<CoopInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var showForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selectedCoop by remember { mutableStateOf<CoopInfo?>(null) }
    var deleting by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun loadCoops() {
        scope.launch {
            loading = true
            try {
                coops = withContext(Dispatchers.IO) {
                    FarmRepository.getCoops(farmId)
                }
                message = ""
            } catch (e: Exception) {
                message = "Gagal memuat data kandang: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(farmId) {
        loadCoops()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text("← Kembali")
            }

            Text(
                "DATA KANDANG",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                name = ""
                description = ""
                showForm = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ TAMBAH KANDANG")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (loading) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (coops.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada data kandang.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(coops) { coop ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                coop.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (coop.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(coop.description)
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(
                                onClick = {
                                    selectedCoop = coop
                                },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("HAPUS KANDANG")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = {
                showForm = false
            },
            title = {
                Text("Tambah Kandang")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Kandang") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Keterangan") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            message = "Nama kandang wajib diisi."
                        } else {
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) {
                                        FarmRepository.createCoop(
                                            farmId = farmId,
                                            name = name,
                                            description = description
                                        )
                                    }
                                        if (selectedCoop != null) {
        AlertDialog(
            onDismissRequest = {
                if (!deleting) {
                    selectedCoop = null
                }
            },
            title = {
                Text("Hapus Kandang?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus kandang ${selectedCoop?.name}?"
                )
            },
            confirmButton = {
                Button(
                    enabled = !deleting,
                    onClick = {
                        val coop = selectedCoop ?: return@Button

                        scope.launch {
                            deleting = true

                            try {
                                withContext(Dispatchers.IO) {
                                    FarmRepository.deleteCoop(coop.id)
                                }

                                selectedCoop = null
                                loadCoops()
                            } catch (e: Exception) {
                                message = "Gagal menghapus kandang: ${e.message}"
                            } finally {
                                deleting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(if (deleting) "MENGHAPUS..." else "HAPUS")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        selectedCoop = null
                    }
                ) {
                    Text("BATAL")
                }
            }
        )
    }

                                    showForm = false
                                    loadCoops()
                                } catch (e: Exception) {
                                    message = "Gagal menyimpan kandang: ${e.message}"
                                }
                            }
                        }
                    }
                ) {
                    Text("SIMPAN")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showForm = false
                    }
                ) {
                    Text("BATAL")
                }
            }
        )
    }
}
