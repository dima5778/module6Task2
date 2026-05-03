package com.example.module6task2.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6task2.data.remote.MY_API_BASE_URL
import com.example.module6task2.data.remote.ktorClient
import com.example.module6task2.data.repository.NobelRepositoryImpl
import com.example.module6task2.domain.model.NobelPrize
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NobelViewModel(application: Application) : AndroidViewModel(application) {

    // 1. Объявляем репозиторий (передаем в него наш Ktor клиент)
    private val repository = NobelRepositoryImpl(ktorClient)
    // В вашей ViewModel (например, NobelViewModel.kt)
    private var authToken: String? = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJtb2R1bGU2dGFzazQiLCJhdWQiOiJub2JlbC1hcGktdXNlcnMiLCJzdWIiOiJhZG1pbiIsInVzZXJuYW1lIjoiYWRtaW4iLCJleHAiOjE3Nzc4NDY5ODJ9.6OYvIrMwh0fQbbnt_JzZI9vTNt9DKIPi70rGa7AWcVM"

    var state by mutableStateOf<NobelState>(NobelState.Loading)
    var yearInput by mutableStateOf("")
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()
    val categories = listOf("physics", "chemistry", "medicine", "literature", "peace", "economics")

    init {
        login("admin", "123")
    }

    private val allPrizesFlow = snapshotFlow { state }
        .map { if (it is NobelState.Success) it.prizes else emptyList() }

    val filteredPrizes = combine(allPrizesFlow, _selectedCategory) { prizes, category ->
        if (category == null) {
            prizes
        } else {
            prizes.filter { it.category.equals(category, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    // В файле NobelViewModel.kt измените строку в методе login:

    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                // Добавляем /auth перед /login
                val response = ktorClient.post("$MY_API_BASE_URL/auth/login") {
                    contentType(ContentType.Application.Json)
                    setBody(mapOf("username" to username, "password" to password))
                }.body<Map<String, String>>()

                authToken = response["token"]
                loadData()
            } catch (e: Exception) {
                state = NobelState.Error("Ошибка входа: ${e.localizedMessage}")
            }
        }
    }

    fun loadData() {
        val yearInt = yearInput.toIntOrNull()

        viewModelScope.launch(Dispatchers.IO) {
            state = NobelState.Loading
            try {
                // Передаем сохраненный токен в репозиторий
                val response = repository.getPrizes(authToken, yearInt, _selectedCategory.value)

                withContext(Dispatchers.Main) {
                    state = NobelState.Success(response)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // Если сервер вернул 401, выводим понятную ошибку
                    val msg = if (e.message?.contains("401") == true) "Нужна авторизация" else e.localizedMessage
                    state = NobelState.Error("Сетевая ошибка: $msg")
                }
            }
        }
    }
}