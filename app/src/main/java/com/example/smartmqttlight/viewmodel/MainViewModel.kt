package com.example.smartmqttlight.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartmqttlight.mqtt.MqttRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


// ViewModel — это класс, который управляет логикой и состоянием UI.
// Здесь происходит работа с MQTT через репозиторий.
class MainViewModel(
    // Репозиторий, который инкапсулирует всю работу с MQTT (подключение, публикация, отключение)
    private val repository: MqttRepository = MqttRepository()
) : ViewModel() {

    // --- СОСТОЯНИЯ ДЛЯ UI ---

    // MutableStateFlow хранит текущее состояние подключения к MQTT брокеру (true / false)
    private val _connected = MutableStateFlow(false)
    // Публичная версия (только для чтения), чтобы UI мог подписываться, но не менять значение
    val connected: StateFlow<Boolean> = _connected

    // Последнее полученное сообщение от брокера (например, ответ от Arduino)
    private val _lastMessage = MutableStateFlow("")
    val lastMessage: StateFlow<String> = _lastMessage

    // Последнее отправленное сообщение (например, команда "forward_on")
    private val _lastSent = MutableStateFlow("")
    val lastSent: StateFlow<String> = _lastSent

    // --- Новый блок для режима ---
    private var activeMode: String? = null       // текущий выбранный режим
    private var isModeRunning = false            // true если режим запущен

    var batteryLevel by mutableStateOf(0)
        private set

    var binLevel by mutableStateOf(0)
        private set


    // --- Состояние каждой кнопки ---
    private val _buttonStates = mutableStateMapOf(
        "forward" to false,
        "backward" to false,
        "left" to false,
        "right" to false,
        "center" to false,

        "home" to false,
        "auto" to false,
        "edge" to false,
        "spot" to false
    )
    val buttonStates: Map<String, Boolean> get() = _buttonStates

    // --- MQTT ПОДКЛЮЧЕНИЕ ---
    // Эта функция запускает подключение к MQTT брокеру
    fun connect() {
        // Запускаем корутину в фоновом потоке (чтобы не блокировать UI)
        viewModelScope.launch(Dispatchers.IO) {

            // repository.connect — функция, которая пытается подключиться к брокеру
            // и принимает callback, который будет вызван при получении сообщения
            val success = repository.connect { message ->
                // Обновляем состояние кнопок в зависимости от сообщения
                CoroutineScope(Dispatchers.Main).launch {

                    if (message.startsWith("bat=")) {
                        val value = message.removePrefix("bat=").toIntOrNull() ?: 0
                        onBrokerDataReceived(value, binLevel)
                        return@launch
                    }

                    if (message.startsWith("bin=")) {
                        val value = message.removePrefix("bin=").toIntOrNull() ?: 0
                        onBrokerDataReceived(batteryLevel, value)
                        return@launch
                    }


                    when (message) {
                        "forward_on" -> _buttonStates["forward"] = true
                        "forward_off" -> _buttonStates["forward"] = false
                        "backward_on" -> _buttonStates["backward"] = true
                        "backward_off" -> _buttonStates["backward"] = false
                        "left_on" -> _buttonStates["left"] = true
                        "left_off" -> _buttonStates["left"] = false
                        "right_on" -> _buttonStates["right"] = true
                        "right_off" -> _buttonStates["right"] = false
                        "center_on" -> _buttonStates["center"] = true
                        "center_off" -> _buttonStates["center"] = false

                        "home_on" -> _buttonStates["home"] = true
                        "home_off" -> _buttonStates["home"] = false

                        "auto_on" -> _buttonStates["auto"] = true
                        "auto_off" -> _buttonStates["auto"] = false

                        "edge_on" -> _buttonStates["edge"] = true
                        "edge_off" -> _buttonStates["edge"] = false

                        "spot_on" -> _buttonStates["spot"] = true
                        "spot_off" -> _buttonStates["spot"] = false
                    }
                    // Когда приходит новое сообщение — обновляем StateFlow
                    _lastMessage.value = message
                }
            }
            // После попытки подключения сохраняем результат (успех или ошибка)
            _connected.value = success
        }
    }

    fun sendActiveButtonToggle() {
        val mode = activeMode ?: return

        if (!isModeRunning) {
            sendCommand("${mode}_on")   // стартуем режим
            isModeRunning = true
        } else {
            sendCommand("${mode}_off")  // останавливаем режим
            isModeRunning = false
        }
    }

    fun selectMode(mode: String) {
        // Сбрасываем все кнопки
        _buttonStates.keys.forEach { _buttonStates[it] = false }

        // Активируем выбранную
        _buttonStates[mode] = true

        // Сохраняем выбранный режим, но пока не запускаем
        activeMode = mode
        isModeRunning = false
    }


    // --- ОТПРАВКА КОМАНД ---
    // Эта функция публикует сообщение в MQTT (например, "forward_on" или "backward_off")
    fun sendCommand(cmd: String) {
        // Опять используем корутину в IO-потоке (сетевые операции)
        viewModelScope.launch(Dispatchers.IO) {
            // Логируем команду перед отправкой
            Log.d("MQTT", "Отправляю команду: $cmd")
            repository.publish(cmd) // публикуем сообщение в брокер
            _lastSent.value = cmd   // сохраняем команду как "последнюю отправленную"
        }
    }

    fun onBrokerDataReceived(battery: Int, bin: Int) {
        batteryLevel = battery
        binLevel = bin
    }

    // --- ОТКЛЮЧЕНИЕ ---
    // Этот метод вызывается автоматически, когда ViewModel уничтожается
    // (например, при закрытии экрана или уничтожении Activity)
    override fun onCleared() {
        super.onCleared()
        // Закрываем MQTT соединение корректно
        repository.disconnect()
    }


}