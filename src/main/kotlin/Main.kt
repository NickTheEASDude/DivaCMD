package com.robert

import com.robert.DMAInterface.DMA
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

fun main() = runBlocking {
    HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                useAlternativeNames = true
            })
        }
    }.use { client ->
        val dmaInterface = DMA(client)
        println(dmaInterface.search("mesmerizer"))
    }
}

//fun main() {
//    val parsed = FileParser.parsePath("src/main/resources/mod_pv_db.txt")
//    println(parsed)
//}
