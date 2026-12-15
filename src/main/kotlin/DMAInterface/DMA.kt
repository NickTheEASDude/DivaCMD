package com.robert.DMAInterface

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

class DMA(val httpClient: HttpClient) {
    val baseURL = "https://divamodarchive.com/api/v1/ids"

    suspend fun search(query: String): PvSearch {
        return this.httpClient.get("$baseURL/pvs?query=$query&offset=0&limit=100").body()
    }
}