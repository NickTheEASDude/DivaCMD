package com.robert.dmaInterface

import com.robert.ProjectPaths
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.http.contentLength
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.core.remaining
import io.ktor.utils.io.exhausted
import io.ktor.utils.io.readBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.asSink
import kotlinx.serialization.ExperimentalSerializationApi
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createFile
import kotlin.io.path.exists

class DMA(
    val httpClient: HttpClient,
    val downloadDir: Path = ProjectPaths.downloads
) {
    val baseURL = "https://divamodarchive.com/api/v1"

    @ExperimentalSerializationApi
    suspend fun search(query: String): PvSearch =
        httpClient.get("$baseURL/ids/pvs?query=$query&offset=0&limit=100").body<PvSearch>()

    suspend fun download(postId: Int, fileName: String, fileNum: Int) {
        val saveSpot = downloadDir.resolve(fileName)
        // If file is already downloaded, no need to download it again
        if (saveSpot.exists()) {
            println("File $fileName already exists! Skipping download")
            return
        }

        val save = saveSpot.createFile().toFile()

        val file = withContext(Dispatchers.IO) {
            downloadDir.createDirectories()
            Files.createTempFile(downloadDir, fileName, "part").toFile()
        }

        val stream = file.outputStream().asSink()
        val bufferSize: Long = 1024 * 1024

        println("Downloading to ${file.path}")

        httpClient.prepareGet("$baseURL/posts/$postId/download/$fileNum") {
            timeout {
                requestTimeoutMillis = null
            }
        }.execute { httpResponse ->
            val channel: ByteReadChannel = httpResponse.body()
            var count = 0L
            stream.use {
                while (!channel.exhausted()) {
                    val chunk = channel.readBuffer(bufferSize)
                    count += chunk.remaining

                    chunk.transferTo(stream)
                    println("Received $count bytes from ${httpResponse.contentLength()}")
                }
            }
        }

        withContext(Dispatchers.IO) {
            Files.move(file.toPath(), saveSpot, StandardCopyOption.REPLACE_EXISTING)
        }

        println("File saved to ${save.path}")
    }
}