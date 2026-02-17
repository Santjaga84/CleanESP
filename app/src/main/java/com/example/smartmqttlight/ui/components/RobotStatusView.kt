package com.example.smartmqttlight.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RobotStatusView(
    batteryLevel: Int,
    binLevel: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        StatusCard(
            title = "Батарея",
            value = "$batteryLevel%",
            emoji = "🔋",
            modifier = Modifier.weight(1f)
        )

        StatusCard(
            title = "Пылесборник",
            value = "$binLevel%",
            emoji = "🧺",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatusCard(
    title: String,
    value: String,
    emoji: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF172157), RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            emoji,
            fontSize = 40.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            title,
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.8f)
        )

        Text(
            value,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}