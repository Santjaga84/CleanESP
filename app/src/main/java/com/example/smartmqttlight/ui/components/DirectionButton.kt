package com.example.smartmqttlight.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun DirectionButton(
    label: String? = null,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    content: (@Composable () -> Unit)? = null
) {
    val animatedColor by animateColorAsState(
        targetValue = if (active)
            Color(0xFF40A4FF).copy(alpha = 0.3f)
        else
            Color.Transparent,
        animationSpec = tween(durationMillis = 150)
    )

    Box(
        modifier = modifier
            .size(70.dp)
            .background(animatedColor, shape = CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPress()
                        tryAwaitRelease()
                        onRelease()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            content != null -> content()
            label != null -> Text(
                text = label,
                color = Color.White,
                fontSize = 24.sp
            )
        }
    }
}