package com.robert

import com.robert.dmaInterface.DMA
import com.robert.fileParser.Unzip
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import java.io.File

@ExperimentalSerializationApi
fun main() = runBlocking {
    HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                useAlternativeNames = true
            })
        }
    }.use { client ->
        val dmaInterface = DMA(client)
        dmaInterface.download(161, "UNZIPME_RetroCharts_201.zip")
        val downloadDir = File("src/main/resources/download")
        Unzip.unzip(
            downloadDir.resolve("UNZIPME_RetroCharts_201.zip"),
            downloadDir.resolve("RetroCharts_201")
        )
    }
}
