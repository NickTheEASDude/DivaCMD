package com.robert

import com.akuleshov7.ktoml.Toml
import com.akuleshov7.ktoml.TomlInputConfig
import com.robert.dmaInterface.DMA
import com.robert.dmlInterface.DML
import com.robert.fileParser.FileParser
import com.robert.fileParser.unzip
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import java.io.File

@ExperimentalSerializationApi
fun main(): Unit = runBlocking {
    HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                useAlternativeNames = true
            })
        }
    }.use { client ->
        val toml = Toml(
            inputConfig = TomlInputConfig(ignoreUnknownNames = true)
        )
        val dmaInterface = DMA(client)
        val dmlInterface = DML(toml)

//        dmaInterface.download(200, "mm_restorecutsongs_v245.7z", 0)
//
//        val downloadDir = File("src/main/resources/download")
//        val modFile = downloadDir.resolve("mm_restorecutsongs_v245.7z")
//            .unzip(downloadDir.resolve("mm_restorecutsongs_v245"))
//
//        dmlInterface.installMod(modFile)

//        for (file in dmlInterface.getSongFiles("875", File("lavverso Song Pack")))
//            println(file)

//        for (file in dmlInterface.getModFiles(File("lavverso Song Pack")))
//            println(file)

//        println(dmlInterface.trimPvDb("875",File("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus\\mods\\lavverso Song Pack\\rom\\mod_pv_db.txt")))

        println(FileParser.parseFile(File("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus\\mods\\lavverso Song Pack\\rom\\mod_pv_db.txt"))
            .trim(listOf("875", "876", "887")))

//        for (line in dmlInterface.getAllInstalledSongs().sortedBy { it.id.toIntOrNull() ?: Int.MAX_VALUE })
//            println(line)
    }
}
