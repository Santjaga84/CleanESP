package com.example.smartmqttlight.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp


/**
 * Кастомная кнопка, реагирующая на удержание.
 *
 * Когда пользователь нажимает и удерживает кнопку:
 *  - вызывается `onPress()` (например, отправка сигнала "on" на Arduino)
 * Когда пользователь отпускает кнопку:
 *  - вызывается `onRelease()` (например, отправка сигнала "off")
 *
 * Также кнопка меняет цвет с плавной анимацией, показывая состояние "нажата / не нажата".
 *
 * @param label Текст или символ, отображаемый в центре кнопки (например: "⬆" или "⬇").
 * @param modifier Позволяет кастомизировать размер и позицию (по умолчанию пустой).
 * @param onPress Лямбда, вызываемая при нажатии (срабатывает один раз в момент начала удержания).
 * @param onRelease Лямбда, вызываемая при отпускании кнопки.
 * @param activeColor Цвет кнопки в активном (нажатом) состоянии.
 * @param inactiveColor Цвет кнопки в обычном (не нажатом) состоянии.
 */
@Composable
fun HoldableButton(
    label: String,                     // Текст внутри кнопки (например: "⬆" или "ON")
    modifier: Modifier = Modifier,     // Позволяет переопределять стиль снаружи (по желанию)
    pressed: Boolean = false,
    onPress: () -> Unit,               // Колбэк, вызываемый при нажатии (передаём команду "on")
    onRelease: () -> Unit,             // Колбэк, вызываемый при отпускании (передаём команду "off")
    activeColor: Color = Color(0xFF58A6FF),   // Цвет при нажатии (активный)
    inactiveColor: Color = Color(0xFF172157)  // Цвет по умолчанию (неактивный)
) {

    // Локальное состояние — "нажата ли сейчас кнопка"
   // var pressed by remember { mutableStateOf(false) }

    /**
     * Анимация плавного перехода цвета фона кнопки.
     *
     * Если кнопка нажата → цвет меняется на activeColor,
     * если отпущена → обратно на inactiveColor.
     *
     * tween(durationMillis = 150) задаёт плавность (150 мс).
     */
    val backgroundColor by animateColorAsState(
        targetValue = if (pressed) activeColor else inactiveColor,
        animationSpec = tween(durationMillis = 150)
    )

    /**
     * Контейнер Box, в котором размещаем визуальное представление кнопки.
     * Используем Box, а не Button, чтобы полностью контролировать поведение.
     */
    Box(
        modifier = modifier
            .size(70.dp) // Фиксированный размер кнопки
            .shadow(8.dp, RoundedCornerShape(16.dp)) // Небольшая тень для глубины
            .clip(RoundedCornerShape(16.dp)) // Скругляем углы
            .background(backgroundColor) // Задаём текущий цвет (с анимацией)
            // 👇 Обработка касаний
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        // Когда пользователь нажимает (палец опустился):
                      //  pressed = true        // Обновляем состояние (цвет → активный)
                        onPress()             // Отправляем сигнал "включить" / "on"

                        // tryAwaitRelease() приостанавливает выполнение,
                        // пока пользователь не отпустит палец.
                        tryAwaitRelease()

                        // Когда палец отпущен:
                    //    pressed = false       // Возвращаем цвет в неактивный
                        onRelease()           // Отправляем сигнал "выключить" / "off"
                    }
                )
            },
        contentAlignment = Alignment.Center    // Центрируем содержимое
    ) {
        /**
         * Текст внутри кнопки.
         * Например, стрелка или надпись ("ON", "⬇", "STOP").
         */
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
        )
    }
}