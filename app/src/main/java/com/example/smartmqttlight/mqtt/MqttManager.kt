package com.example.smartmqttlight.mqtt

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence


class MqttManager(
    // Адрес брокера (MQTT сервер)
    private val brokerUrl: String = "tcp://broker.mqtt-dashboard.com:1883",
    // Топик, на который подписываемся и публикуем сообщения
    private val topic: String = "esp/test"
) {
    // Клиент MQTT (из библиотеки Eclipse Paho)
    private var mqttClient: MqttClient? = null


    /**
     * Подключение к MQTT брокеру
     * onMessageReceived — callback, вызывается при получении сообщения от брокера
     */

    suspend fun connect(onMessageReceived: (String) -> Unit): Boolean {
        // Выполняем подключение в фоновом потоке (чтобы не блокировать UI)
        return withContext(Dispatchers.IO) {
            try {
                // 🔹 Генерируем уникальный clientId (обязательно для MQTT-сессии)
                val clientId = MqttClient.generateClientId()

                // 🔹 Создаем экземпляр клиента MQTT
                mqttClient = MqttClient(brokerUrl, clientId, MemoryPersistence())

                // MemoryPersistence — сохраняет состояние клиента в памяти (не на диск)

                // 🔹 Настройки подключения
                val options = MqttConnectOptions().apply {
                    isCleanSession = true
                    isAutomaticReconnect = true
                }

                // 🔹 Устанавливаем обработчики событий MQTT
                mqttClient?.setCallback(object : MqttCallback {
                    // Срабатывает, если соединение потеряно
                    override fun connectionLost(cause: Throwable?) {
                        Log.e("MQTT", "Соединение потеряно", cause)
                    }

                    // Срабатывает, когда пришло сообщение от брокера
                    override fun messageArrived(topic: String?, message: MqttMessage?) {
                        // Декодируем байты в текст
                        val text = message?.payload?.decodeToString() ?: return
                        Log.d("MQTT", "📩 Пришло сообщение: $text от $topic")

//                        // Переносим обновление в Main поток
//                        kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
//                            onMessageReceived(text)
//                        }
//                    }
                        // ⚙️ Вызываем callback в главном потоке (UI)
                        // Это важно, чтобы обновления UI не вызывали краш
                        CoroutineScope(Dispatchers.Main).launch {
                            onMessageReceived(text)
                        }
                    }

                    // Срабатывает, когда сообщение успешно доставлено брокеру

                    override fun deliveryComplete(token: IMqttDeliveryToken?) {
                        Log.d("MQTT", "✅ Сообщение доставлено: ${token?.message?.toString()}")
                    }
                })

                // 🔹 Пытаемся подключиться к брокеру
                mqttClient?.connect(options)
                Log.d("MQTT", "Подключение успешно: ${mqttClient?.isConnected}")

                // 🔹 Подписываемся на нужный топик, чтобы получать сообщения
                mqttClient?.subscribe(topic)
                Log.d("MQTT", "📡 Подписка на топик: $topic")

                // Возвращаем true, если подключение прошло успешно
                true
            } catch (e: Exception) {
                Log.e("MQTT", "Ошибка подключения", e)
                false
            }
        }
    }


// * Отправка сообщения в MQTT топик
//

fun publish(payload: String) {
        try {
            val client = mqttClient
            if (client != null && client.isConnected) {
                // Создаем сообщение из переданной строки
                val message = MqttMessage(payload.toByteArray())

                // Публикуем сообщение в указанный топик
                client.publish(topic, message)
                Log.d("MQTT", "📤 Отправлено сообщение: $payload")
            } else {
                // Если нет соединения — предупреждаем в логе
                Log.w("MQTT", "⚠️ Не удалось отправить — нет соединения")
            }
        } catch (e: Exception) {
            Log.e("MQTT", "Ошибка при отправке", e)
        }
    }


//    Отключение от брокера и освобождение ресурсов

    fun disconnect() {
        try {
            mqttClient?.apply {
                if (isConnected) disconnect() // если подключен — отключаем
                close()                        // закрываем клиент
            }
            Log.d("MQTT", "🔌 MQTT клиент отключен")
        } catch (_: Exception) {
            // Игнорируем возможные ошибки при закрытии
        }
    }
}