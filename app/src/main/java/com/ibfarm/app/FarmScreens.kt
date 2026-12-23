
package com.ibfarm.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CreateFarmScreen(
    onFarmCreated: (String) -> Unit
) {
    var farmName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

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
            fontSize = 30.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Buat Peternakan", fontSize = 23.sp)

        Spacer(modifier = Modifier.height(8.dp))

        Text("Masukkan nama peternakan Anda.")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = farmName,
            onValueChange = { farmName = it },
            label = { Text("Nama Peternakan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                if (farmName.isBlank()) {
                    message = "Nama peternakan wajib diisi."
                    return@Button
                }

                scope.launch {
                    loading = true
                    message = ""

                    try {
                        val farmId = withContext(Dispatchers.IO) {
                            FarmRepository.createFarm(farmName)
                        }
                        onFarmCreated(farmId)
                    } catch (e: Exception) {
                        message = e.message
                            ?: "Gagal membuat peternakan."
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("BUAT PETERNAKAN")
            }
        }
    }
}

@Composable
fun FarmListScreen(
    farms: List<FarmInfo>,
    onFarmSelected: (String) -> Unit,
    onAddFarm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "IB FARM",
            fontSize = 30.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Peternakan Saya",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Pilih peternakan yang ingin Anda kelola.")

        Spacer(modifier = Modifier.height(20.dp))

        farms.forEach { farm ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = farm.name,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onFarmSelected(farm.id)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("PILIH PETERNAKAN")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onAddFarm,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("+ TAMBAH PETERNAKAN")
        }
    }
}
