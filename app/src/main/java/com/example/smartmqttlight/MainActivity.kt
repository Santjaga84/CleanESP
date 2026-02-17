package com.example.smartmqttlight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.smartmqttlight.ui.MainScreen
import com.example.smartmqttlight.ui.theme.SmartMqttLightTheme
import com.example.smartmqttlight.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    //private val brokerUrl = "tcp://broker.mqtt-dashboard.com:1883"
    //private val topic = "esp/test"

    //private lateinit var mqttClient: MqttClient
    private val viewModel = MainViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Генерация ID клиента
        //  val clientId = MqttClient.generateClientId()

        // Создаем обычный MQTT клиент с памятью в памяти
        //  mqttClient = MqttClient(brokerUrl, clientId, MemoryPersistence())

        setContent {
            SmartMqttLightTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(viewModel)
                }
            }
        }
    }
}
