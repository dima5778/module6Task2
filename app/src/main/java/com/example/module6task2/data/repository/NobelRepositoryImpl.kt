package com.example.module6task2.data.repository

import com.example.module6task2.data.remote.NobelResponseDto
import com.example.module6task2.domain.model.Laureate
import com.example.module6task2.domain.model.NobelPrize
import com.example.module6task2.domain.repository.NobelRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class NobelRepositoryImpl(private val client: HttpClient) : NobelRepository {
    override suspend fun getPrizes(year: Int?, category: String?): List<NobelPrize> {
        val response = client.get("https://api.nobelprize.org/2.1/nobelPrizes") {
            parameter("limit", 25)
            year?.let { parameter("nobelPrizeYear", it) }
            category?.let { parameter("nobelPrizeCategory", it) }
        }.body<NobelResponseDto>()

        return response.nobelPrizes.map { dto ->
            NobelPrize(
                year = dto.awardYear,
                category = dto.category.en,
                laureates = dto.laureates?.map {
                    Laureate(
                        it.id,
                        it.fullName?.en ?: "Unknown",
                        it.motivation?.en ?: "No motivation"
                    )
                } ?: emptyList()
            )
        }
    }
}