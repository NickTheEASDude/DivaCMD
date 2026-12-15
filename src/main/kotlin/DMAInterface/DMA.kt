package com.robert.DMAInterface

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

class DMA(val httpClient: HttpClient) {
    val baseURL = "https://divamodarchive.com/api/v1/ids"

    suspend fun search(query: String): String {
        return this.httpClient.get("$baseURL/pvs?query=$query&offset=0&limit=100").bodyAsText()
    }
}