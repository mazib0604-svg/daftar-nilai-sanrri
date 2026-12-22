
package com.ibfarm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                IBFarmDashboard()
            }
        }
    }
}

@Composable
fun IBFarmDashboard() {
    val green = Color(0xFF176B45)
    val background = Color(0xFFF4F7F4)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                text = "IB FARM",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Text(
                text = "Manajemen Peternakan Ayam",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Dashboard Peternakan",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            DashboardCard("Jumlah Indukan", "0 ekor", green)
            DashboardCard("Telur Dierami", "0 butir", green)
            DashboardCard("DOC Menetas", "0 ekor", green)
            DashboardCard("Ayam Hidup", "0 ekor", green)
            DashboardCard("Ayam Terjual", "0 ekor", green)
            DashboardCard("Ayam Mati", "0 ekor", green)
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    value: String,
    green: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )
        }
    }
}
