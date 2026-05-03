package com.example.module6task2.domain.repository

import com.example.module6task2.domain.model.NobelPrize

interface NobelRepository {
    suspend fun getPrizes(year: Int?, category: String?): List<NobelPrize>
}