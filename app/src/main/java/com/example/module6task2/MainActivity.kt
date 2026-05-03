package com.example.module6task2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.module6task2.data.repository.NobelRepositoryImpl
import com.example.module6task2.presentation.ui.NobelListScreen
import com.example.module6task2.presentation.viewmodel.NobelViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.module6task2.data.remote.ktorClient
import com.example.module6task2.navigation.AppNavigation


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = NobelRepositoryImpl(ktorClient)
        val viewModel = NobelViewModel(repository)

        setContent {

            // Ошибка обычно тут, если не импортирована тема или Surface
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Вызываем наш файл навигации
                    AppNavigation(viewModel)
                }
            }
        }
    }
}