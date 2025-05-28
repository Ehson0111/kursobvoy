
package com.example.kursobvoy.network

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import android.util.Log
import kotlinx.coroutines.delay

@Serializable
data class ClassificationRequest(val description: String)

@Serializable
data class ClassificationResponse(val category: String)


class ClassificationApi {
    private val baseUrl = "http://172.20.10.3:5000"
    private val maxRetries = 3

    suspend fun classifyDescription(description: String): String? {
        // Проверка на пустое описание
        if (description.isBlank()) {
            Log.w("ClassificationApi", "Пустое описание, классификация пропущена")
            return null
        }

        repeat(maxRetries) { attempt -> //цикл с 3 попытками
            try {
                Log.d("ClassificationApi", "Попытка ${attempt + 1}: Отправляем запрос: $description")
                val response = ApiClient.client.post("$baseUrl/classify") {
                    contentType(ContentType.Application.Json)
                    setBody(ClassificationRequest(description))
                }

                if (response.status == HttpStatusCode.OK) {
                    val responseBody: ClassificationResponse = response.body()
                    Log.d("ClassificationApi", "Ответ: ${responseBody.category}")
                    return responseBody.category
                } else {
                    Log.e("ClassificationApi", "Ошибка сервера: ${response.status}")
                }
            } catch (e: Exception) {
                Log.e("ClassificationApi", "Ошибка на попытке ${attempt + 1}: ${e.message}", e)
            }
            delay(1000)
        }
        Log.e("ClassificationApi", "Не удалось классифицировать описание после $maxRetries попыток")
        return null
    }
}