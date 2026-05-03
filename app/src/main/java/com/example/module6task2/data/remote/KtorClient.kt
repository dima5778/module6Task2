package com.example.module6task2.data.remote

import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

// Создаем клиент как синглтон или через переменную
val ktorClient = HttpClient(Android) {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        })
    }
    install(Logging) { level = LogLevel.INFO }
    var authToken: String? = null
    // Логирование запросов в Logcat
    install(Logging) {
        level = LogLevel.INFO
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 5000 // 5 секунд и выдаем ошибку
        connectTimeoutMillis = 5000
    }
}

const val MY_API_BASE_URL = "http://10.0.2.2:8080"