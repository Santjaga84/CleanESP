package com.example.smartmqttlight.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DirectionControl(
    buttonStates: Map<String, Boolean>,
    onDirectionPress: (String) -> Unit,
    onDirectionRelease: (String) -> Unit,
    onCenterClick: () -> Unit
) {
    val sectorColor = Color(0xFF7CFC00).copy(alpha = 0.3f) // светло-зеленый
    val sweepAngle = 90f

    Box(
        modifier = Modifier
            .size(220.dp)
            .background(Color(0xFF172157), shape = CircleShape)
            .border(3.dp, Color(0xFF40A4FF), shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Подсветка секторов
            if (buttonStates["forward"] == true) drawArc(
                sectorColor, -135f, sweepAngle, true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )
            if (buttonStates["right"] == true) drawArc(
                sectorColor, -45f, sweepAngle, true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )
            if (buttonStates["backward"] == true) drawArc(
                sectorColor, 45f, sweepAngle, true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )
            if (buttonStates["left"] == true) drawArc(
                sectorColor, 135f, sweepAngle, true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )

            // крест
            rotate(45f, center) {
                val c = size / 2f
                drawLine(Color(0xFF40A4FF), Offset(c.width, 0f), Offset(c.width, size.height), 2.dp.toPx())
                drawLine(Color(0xFF40A4FF), Offset(0f, c.height), Offset(size.width, c.height), 2.dp.toPx())
            }

            drawCircle(Color(0xFF40A4FF).copy(alpha = 0.25f), radius * 0.98f, style = Stroke(2.dp.toPx()))
        }

        // Кнопки
        Box(modifier = Modifier.fillMaxSize()) {
            DirectionButton(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                active = buttonStates["forward"] == true,
                onPress = { onDirectionPress("forward_on") },
                onRelease = { onDirectionRelease("forward_off") }
            ) { Icon(Icons.Default.ArrowUpward, null, tint = Color.White) }

            DirectionButton(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                active = buttonStates["backward"] == true,
                onPress = { onDirectionPress("backward_on") },
                onRelease = { onDirectionRelease("backward_off") }
            ) { Icon(Icons.Default.ArrowDownward, null, tint = Color.White) }

            DirectionButton(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp),
                active = buttonStates["left"] == true,
                onPress = { onDirectionPress("left_on") },
                onRelease = { onDirectionRelease("left_off") }
            ) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }

            DirectionButton(
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
                active = buttonStates["right"] == true,
                onPress = { onDirectionPress("right_on") },
                onRelease = { onDirectionRelease("right_off") }
            ) { Icon(Icons.Default.ArrowForward, null, tint = Color.White) }

            // Центр
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.Center)
                    .background(
                        if (buttonStates["center"] == true) Color(0xFF58A6FF) else Color(0xFF0E132E),
                        shape = CircleShape
                    )
                    .border(3.dp, Color(0xFF58A6FF), CircleShape)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onCenterClick()
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("⏯", color = Color.White, fontSize = 28.sp)
            }
        }
    }
}
//    var pressedDirection by remember { mutableStateOf<String?>(null) }
//
//    // Основной круг с фоном и обводкой
//    Box(
//        modifier = Modifier
//            .size(220.dp)
//            .background(Color(0xFF172157), shape = CircleShape)
//            .border(3.dp, Color(0xFF40A4FF), shape = CircleShape),
//        contentAlignment = Alignment.Center
//    ) {
//        Canvas(modifier = Modifier.matchParentSize()) {
//            val radius = size.minDimension / 2f
//            val centerOffset = Offset(size.width / 2f, size.height / 2f)
//
//            // Рисуем подсветку сектора в зависимости от pressedDirection
//            val sectorColor = Color(0xFF7CFC00).copy(alpha = 0.3f)
//            val sweepAngle = 90f // каждый сектор 90 градусов
//
//            when (pressedDirection) {
//                "forward_on" -> drawArc(
//                    color = sectorColor,
//                    startAngle = -135f, // верхний сектор (с учётом поворота креста)
//                    sweepAngle = sweepAngle,
//                    useCenter = true,
//                    topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
//                    size = Size(radius * 2, radius * 2)
//                )
//                "right_on" -> drawArc(
//                    color = sectorColor,
//                    startAngle = -45f, // правый сектор
//                    sweepAngle = sweepAngle,
//                    useCenter = true,
//                    topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
//                    size = Size(radius * 2, radius * 2)
//                )
//                "backward_on" -> drawArc(
//                    color = sectorColor,
//                    startAngle = 45f, // нижний сектор
//                    sweepAngle = sweepAngle,
//                    useCenter = true,
//                    topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
//                    size = Size(radius * 2, radius * 2)
//                )
//                "left_on" -> drawArc(
//                    color = sectorColor,
//                    startAngle = 135f, // левый сектор
//                    sweepAngle = sweepAngle,
//                    useCenter = true,
//                    topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
//                    size = Size(radius * 2, radius * 2)
//                )
//            }
//
//            // Поворачиваем систему координат на 45 градусов относительно центра для крестa
//            rotate(degrees = 45f, pivot = centerOffset) {
//                val center = size / 2f
//                // Вертикальная линия
//                drawLine(
//                    color = Color(0xFF40A4FF),
//                    start = Offset(center.width, 0f),
//                    end = Offset(center.width, size.height),
//                    strokeWidth = 2.dp.toPx()
//                )
//                // Горизонтальная линия
//                drawLine(
//                    color = Color(0xFF40A4FF),
//                    start = Offset(0f, center.height),
//                    end = Offset(size.width, center.height),
//                    strokeWidth = 2.dp.toPx()
//                )
//            }
//
//            // Внешний ободок для красоты
//            drawCircle(
//                color = Color(0xFF40A4FF).copy(alpha = 0.25f),
//                radius = radius * 0.98f,
//                style = Stroke(width = 2.dp.toPx())
//            )
//        }
//
//        // Слои с кликабельными направлениями
//        Box(modifier = Modifier.fillMaxSize()) {
//
//            // Вверх
//            DirectionButton(
//                label = null,
//                modifier = Modifier
//                    .align(Alignment.TopCenter)
//                    .padding(top = 12.dp),
//                active = pressedDirection == "forward_on",
//                onPress = {
//                    pressedDirection = "forward_on"
//                    onDirectionPress("forward_on")
//                },
//                onRelease = {
//                    pressedDirection = null
//                    onDirectionRelease("forward_off")
//                }
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ArrowUpward,
//                    contentDescription = "Up",
//                    tint = Color.White
//                )
//            }
//
//            // Вниз
//            DirectionButton(
//                label = null,
//                modifier = Modifier
//                    .align(Alignment.BottomCenter)
//                    .padding(bottom = 12.dp),
//                active = pressedDirection == "backward_on",
//                onPress = {
//                    pressedDirection = "backward_on"
//                    onDirectionPress("backward_on")
//                },
//                onRelease = {
//                    pressedDirection = null
//                    onDirectionRelease("backward_off")
//                }
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ArrowDownward,
//                    contentDescription = "Down",
//                    tint = Color.White
//                )
//            }
//
//            // Влево
//            DirectionButton(
//                label = null,
//                modifier = Modifier
//                    .align(Alignment.CenterStart)
//                    .padding(start = 12.dp),
//                active = pressedDirection == "left_on",
//                onPress = {
//                    pressedDirection = "left_on"
//                    onDirectionPress("left_on")
//                },
//                onRelease = {
//                    pressedDirection = null
//                    onDirectionRelease("left_off")
//                }
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ArrowBack,
//                    contentDescription = "Left",
//                    tint = Color.White
//                )
//            }
//
//// Вправо
//            DirectionButton(
//                label = null,
//                modifier = Modifier
//                    .align(Alignment.CenterEnd)
//                    .padding(end = 12.dp),
//                active = pressedDirection == "right_on",
//                onPress = {
//                    pressedDirection = "right_on"
//                    onDirectionPress("right_on")
//                },
//                onRelease = {
//                    pressedDirection = null
//                    onDirectionRelease("right_off")
//                }
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ArrowForward,
//                    contentDescription = "Right",
//                    tint = Color.White
//                )
//            }
//
//            // Центральная кнопка (Старт / Пауза)
//            Box(
//                modifier = Modifier
//                    .size(80.dp)
//                    .align(Alignment.Center)
//                    .background(
//                        if (pressedDirection == "center")
//                            Color(0xFF58A6FF)
//                        else Color(0xFF0E132E),
//                        shape = CircleShape
//                    )
//                    .border(3.dp, Color(0xFF58A6FF), CircleShape)
//                    .pointerInput(Unit) {
//                        detectTapGestures(
//                            onPress = {
//                                pressedDirection = "center"
//                                onCenterClick()
//                                tryAwaitRelease()
//                                pressedDirection = null
//                            }
//                        )
//                    },
//                contentAlignment = Alignment.Center
//            ) {
//                Text("⏯", color = Color.White, fontSize = 28.sp)
//            }
//        }
//    }
//}
