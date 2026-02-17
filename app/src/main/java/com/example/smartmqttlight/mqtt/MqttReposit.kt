package com.example.smartmqttlight.mqtt


/**
 * Репозиторий MQTT — это прослойка между ViewModel и низкоуровневым менеджером MQTT (MqttManager).
 *
 * Его задача — скрыть детали реализации подключения, отправки и получения сообщений,
 * предоставляя ViewModel простой и чистый интерфейс для работы.
 *
 * Таким образом ViewModel не знает, как именно происходит подключение к брокеру —
 * она просто вызывает методы репозитория.
 */
class MqttRepository(
    // Внедряем (или создаём по умолчанию) экземпляр MqttManager,
    // который выполняет реальную работу с брокером
    private val mqttManager: MqttManager = MqttManager()
) {
    /**
     * Подключает приложение к MQTT-брокеру.
     *
     * @param onMessageReceived — функция-обработчик, вызываемая каждый раз,
     * когда от брокера приходит новое сообщение.
     *
     * suspend — т.к. подключение выполняется в фоне (через корутины, внутри MqttManager).
     * Возвращает Boolean: true, если подключение прошло успешно, false — если нет.
     */
    suspend fun connect(onMessageReceived: (String) -> Unit) =
        mqttManager.connect(onMessageReceived)


    /**
     * Публикует сообщение (отправляет команду) в брокер по заранее заданному топику.
     *
     * @param message — текст, который нужно отправить (например: "led_on", "forward_off").
     *
     * Здесь мы просто делегируем вызов функции publish() менеджеру MQTT.
     */
    fun publish(message: String) = mqttManager.publish(message)


    /**
     * Безопасно отключается от брокера и освобождает ресурсы клиента.
     *
     * Обычно вызывается:
     * - при закрытии приложения,
     * - или при уничтожении ViewModel (в onCleared()).
     */
    fun disconnect() = mqttManager.disconnect()
}