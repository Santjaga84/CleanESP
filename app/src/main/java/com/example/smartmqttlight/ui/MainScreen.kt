package com.example.smartmqttlight.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartmqttlight.ui.components.DirectionControl
import com.example.smartmqttlight.ui.components.HoldableButton
import com.example.smartmqttlight.ui.components.RobotStatusView
import com.example.smartmqttlight.viewmodel.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val connected by viewModel.connected.collectAsState()
    val lastSent by viewModel.lastSent.collectAsState()
    val lastReceived by viewModel.lastMessage.collectAsState()
    val buttonStates = viewModel.buttonStates // теперь берём состояния кнопок

    // Подключаемся к MQTT при запуске
    // Автоподключение к MQTT
    LaunchedEffect(Unit) {
        viewModel.connect()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E132E))
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly // равномерно распределяет элементы
        ) {

            RobotStatusView(
                batteryLevel = viewModel.batteryLevel,
                binLevel = viewModel.binLevel
            )


            // 🕹 Пульт направления
            DirectionControl(
                buttonStates = buttonStates,
                onDirectionPress = { direction -> viewModel.sendCommand(direction) },
                onDirectionRelease = { direction -> viewModel.sendCommand(direction) },
                onCenterClick = { viewModel.sendActiveButtonToggle() }
            )

            // 🔘 Дополнительные кнопки
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HoldableButton(
                    label = "🏠",
                    pressed = buttonStates["home"] == true,
                    onPress = { viewModel.selectMode("home") },
                    onRelease = { }   // пусто
                )

                HoldableButton(
                    label = "🌀",
                    pressed = buttonStates["auto"] == true,
                    onPress = { viewModel.selectMode("auto") },
                    onRelease = { }
                )

                HoldableButton(
                    label = "▢",
                    pressed = buttonStates["edge"] == true,
                    onPress = { viewModel.selectMode("edge") },
                    onRelease = { }
                )

                HoldableButton(
                    label = "🎯",
                    pressed = buttonStates["spot"] == true,
                    onPress = { viewModel.selectMode("spot") },
                    onRelease = { }
                )
            }

            // 💡 Карточка MQTT-информации
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF172157)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = if (connected) "✅ MQTT подключен" else "🔴 Подключение...",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "📤 Отправлено: ${lastSent.ifEmpty { "—" }}",
                        color = Color(0xFF58A6FF),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "📥 Получено: ${lastReceived.ifEmpty { "—" }}",
                        color = Color(0xFFEE82EE),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}


//fun MainScreen(viewModel: MainViewModel) {
//    // Подписка на состояния из ViewModel (через StateFlow)
//    // Эти переменные автоматически обновятся при изменении данных
//    val connected by viewModel.connected.collectAsState() // true/false — подключено ли к брокеру
//    val lastSent by viewModel.lastSent.collectAsState() // последнее отправленное сообщение
//    val lastReceived by viewModel.lastMessage.collectAsState() // последнее полученное сообщение
//
//    // LaunchedEffect — выполняется один раз при первом запуске Composable
//    // Здесь устанавливаем соединение с MQTT брокером
//
//    LaunchedEffect(Unit) {
//        viewModel.connect()
//    }
//
//// Основной контейнер экрана
//    Box(
//        modifier = Modifier
//            .fillMaxSize() // заполняем весь экран
//            .background(Color(0xFF0E132E)), // фон тёмно-синего цвета
//        contentAlignment = Alignment.Center // центрируем содержимое
//    ) {
//        // Основная колонка, в которой расположен весь UI
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally, // выравнивание по центру
//            verticalArrangement = Arrangement.spacedBy(32.dp), // расстояние между элементами
//            modifier = Modifier.padding(24.dp) // отступы по краям
//        ) {
//            // Текстовое поле состояния подключения
//            Text(
//                text = if (connected) "✅ MQTT подключен" else "🔴 Подключение...", // динамический текст
//                style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
//            )
//
//            // Карточка, показывающая последние сообщения (отправленные и полученные)
//            Card(
//                colors = CardDefaults.cardColors(containerColor = Color(0xFF172157)), // цвет фона карточки
//                modifier = Modifier
//                    .fillMaxWidth() // растягиваем карточку по ширине
//                    .height(120.dp), // фиксированная высота
//                shape = RoundedCornerShape(20.dp) // скруглённые углы
//            ) {
//                // Контент внутри карточки
//                Column(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp), // внутренние отступы
//                    verticalArrangement = Arrangement.SpaceEvenly // равномерное распределение
//                ) {
//                    // Текст последнего отправленного сообщения
//                    Text(
//                        "📤 Отправлено: ${lastSent.ifEmpty { "—" }}", // если строка пустая, показываем "—"
//                        color = Color(0xFF58A6FF) // голубой цвет
//                    )
//
//                    // Текст последнего полученного сообщения
//                    Text(
//                        "📥 Получено: ${lastReceived.ifEmpty { "—" }}",
//                        color = Color(0xFFEE82EE) // фиолетовый цвет
//                    )
//                }
//            }
//
//            // Группа кнопок управления направлением
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(24.dp)
//            ) {
//                // Верхняя кнопка (вперёд)
//                HoldableButton(
//                    label = "⬆", // текст кнопки
//                    onPress = { viewModel.sendCommand("forward_on") }, // при удержании
//                    onRelease = { viewModel.sendCommand("forward_off") } // при отпускании
//                )
//
//                // Средний ряд — кнопки "влево" и "вправо"
//                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
//                    HoldableButton(
//                        label = "⬅",
//                        onPress = { viewModel.sendCommand("left_on") },
//                        onRelease = { viewModel.sendCommand("left_off") }
//                    )
//                    HoldableButton(
//                        label = "➡",
//                        onPress = { viewModel.sendCommand("right_on") },
//                        onRelease = { viewModel.sendCommand("right_off") }
//                    )
//                }
//
//                // Нижняя кнопка (назад)
//                HoldableButton(
//                    label = "⬇",
//                    onPress = { viewModel.sendCommand("backward_on") },
//                    onRelease = { viewModel.sendCommand("backward_off") }
//                )
//            }
//        }
//    }
//}