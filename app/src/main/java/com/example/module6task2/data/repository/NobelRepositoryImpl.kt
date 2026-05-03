package com.example.module6task2.data.repository

import com.example.module6task2.data.remote.MY_API_BASE_URL
import com.example.module6task2.data.remote.NobelResponseDto
import com.example.module6task2.data.remote.PrizeDto
import com.example.module6task2.domain.model.Laureate
import com.example.module6task2.domain.model.NobelPrize
import com.example.module6task2.domain.repository.NobelRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText // Добавьте этот импорт
import io.ktor.http.HttpHeaders

class NobelRepositoryImpl(private val client: HttpClient) : NobelRepository {

    override suspend fun getPrizes(token: String?, year: Int?, category: String?): List<NobelPrize> {
        val httpResponse = client.get("$MY_API_BASE_URL/prizes") {
            token?.let { headers.append(HttpHeaders.Authorization, "Bearer $it") }
            year?.let { parameter("year", it) }
            category?.let { parameter("category", it) }
        }

        val rawJson = httpResponse.bodyAsText()
        println("DEBUG_JSON: $rawJson")

        // Пытаемся распарсить как массив напрямую или как объект с nobelPrizes
        val response: List<PrizeDto> = try {
            httpResponse.body()                    // если приходит чистый массив
        } catch (e: Exception) {
            httpResponse.body<NobelResponseDto>().prizes
        }

        return response.flatMap { prizeDto ->
            val prizeYear = prizeDto.year?.toString() ?: "Unknown"
            val prizeCategory = prizeDto.category ?: "Unknown"

            (prizeDto.laureates ?: emptyList()).map { laureate ->
                NobelPrize(
                    year = prizeYear,
                    category = prizeCategory,
                    laureates = listOf(
                        Laureate(
                            id = laureate.id ?: "",
                            fullName = laureate.fullName ?: "Unknown",
                            motivation = laureate.motivation ?: ""
                        )
                    )
                )
            }
        }
    }
}