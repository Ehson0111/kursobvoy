package com.example.kursobvoy.network

import android.net.http.HttpResponseCache.install
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object ApiClient {
    val client = HttpClient(CIO) {  //эксм CIo — это движок клиента

        install(ContentNegotiation) {  //Настраивается обработка JSON:
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }
}