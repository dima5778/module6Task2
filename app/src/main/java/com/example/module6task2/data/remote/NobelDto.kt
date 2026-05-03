package com.example.module6task2.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class NobelResponseDto(
    val nobelPrizes: List<PrizeDto>? = null   // на случай, если обёрнуто
) {
    // Для поддержки обоих вариантов (массив сверху или внутри объекта)
    val prizes: List<PrizeDto>
        get() = nobelPrizes ?: emptyList()
}

// Основная модель приза
@Serializable
data class PrizeDto(
    val year: Int? = null,
    val category: String? = null,
    val laureates: List<LaureateDto>? = null
)

@Serializable
data class LaureateDto(
    val id: String? = null,
    val fullName: String? = null,
    val motivation: String? = null
    // share, birthCountry и т.д. можно добавить позже, если нужно
)