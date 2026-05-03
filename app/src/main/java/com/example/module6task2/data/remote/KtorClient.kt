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
    // Настройка JSON сериализации
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            isLenient = true
            encodeDefaults = true
        })
    }
    // Логирование запросов в Logcat
    install(Logging) {
        level = LogLevel.INFO
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 5000 // 5 секунд и выдаем ошибку
        connectTimeoutMillis = 5000
    }
}