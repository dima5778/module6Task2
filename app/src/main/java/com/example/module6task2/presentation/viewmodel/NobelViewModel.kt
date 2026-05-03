package com.example.module6task2.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6task2.data.repository.NobelRepositoryImpl
import com.example.module6task2.domain.model.NobelPrize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.* // Важно для combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.emptyList

// Добавь эти состояния в свой класс ViewModel
class NobelViewModel(private val repository: NobelRepositoryImpl) : ViewModel() {

    // Твой текущий стейт для экрана (Loading, Success, Error)
    var state by mutableStateOf<NobelState>(NobelState.Loading)

    // Поле для ввода года (уже есть в твоем коде)
    var yearInput by mutableStateOf("")

    // Список всех категорий
    val categories = listOf("physics", "chemistry", "physiology or medicine", "literature", "peace", "economic sciences")

    // Состояние выбранной категории
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    // Вспомогательный Flow, который берет призы из успешного стейта
    private val allPrizesFlow = snapshotFlow { state }
        .map { if (it is NobelState.Success) it.prizes else emptyList() }

    // Итоговый отфильтрованный список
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

    fun loadData() {
        val yearInt = yearInput.toIntOrNull()

        // Запускаем в IO, чтобы UI не "лагал" (уберет ошибку Davey из логов)
        viewModelScope.launch(Dispatchers.IO) {
            state = NobelState.Loading
            try {
                val response = repository.getPrizes(yearInt, _selectedCategory.value)

                // Возвращаемся в Main только для отрисовки
                withContext(Dispatchers.Main) {
                    state = NobelState.Success(response)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // Если тут вылетает Timeout или Connection Refused — значит нужен VPN
                    state = NobelState.Error("Сетевая ошибка: ${e.localizedMessage}")
                }
            }
        }
    }
}