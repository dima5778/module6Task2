package com.example.module6task2.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class NobelResponseDto(val nobelPrizes: List<PrizeDto>)

@Serializable
data class PrizeDto(
    val awardYear: String,
    val category: CategoryDto,
    val laureates: List<LaureateDto>? = null
)

@Serializable
data class CategoryDto(val en: String)

@Serializable
data class LaureateDto(
    val id: String,
    val fullName: NameDto? = null,
    val motivation: NameDto? = null
)

@Serializable
data class NameDto(val en: String)