package com.example.module6task2.domain.repository

import com.example.module6task2.domain.model.NobelPrize

// com.example.module6task2.domain.repository.NobelRepository.kt
interface NobelRepository {
    suspend fun getPrizes(token: String?, year: Int?, category: String?): List<NobelPrize>
}