package com.robert

import com.akuleshov7.ktoml.Toml
import com.robert.dmaInterface.DMA
import com.robert.dmaInterface.Post
import com.robert.dmlInterface.DML
import com.robert.fileParser.FileParser
import com.robert.fileParser.unzip
import io.ktor.client.HttpClient
import kotlinx.serialization.ExperimentalSerializationApi
import java.nio.file.Path
import kotlin.io.path.deleteRecursively
import kotlin.io.path.moveTo
import kotlin.io.path.name

class ModManager(
    val dmaInterface: DMA,
    val dmlInterface: DML,
    val paths: IProjectPath
) {
    constructor(httpClient: HttpClient, tomlReader: Toml, projectPaths: IProjectPath) : this(
        DMA(httpClient, projectPaths.downloads),
        DML(tomlReader, projectPaths.modDir),
        projectPaths
    )

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun searchSong(songName: String, offset: Int = 0, limit: Int = 100) =
        dmaInterface.searchSong(songName, offset, limit)

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun searchMod(modName: String, limit: Int = 40): List<Post> =
        dmaInterface.searchMod(modName, limit)

    suspend fun installMod(modId: String, modName: String, fileNum: Int = 0): Path {
        val modZip = dmaInterface.download(modId, modName, fileNum)
        val modPath = modZip.unzip(paths.downloads.resolve(modName))
        val installPath = dmlInterface.installMod(modPath)
        return installPath
    }

    suspend fun installSong(songId: String, modId: String, fileName: String, fileNum: Int = 0): Path {
        val modZip = dmaInterface.download(modId, fileName, fileNum)
        val extracted = modZip.unzip(paths.downloads.resolve(fileName.split(".").first()))
        val modPath = dmlInterface.findModRoot(extracted)
        val modName = modPath.name

        val modFiles = dmlInterface.getModFiles(modPath)
        val songFiles = dmlInterface.getSongFiles(songId, modPath)
        val allFiles = listOf(modFiles, songFiles).flatten()

        val pvDbFile = allFiles.find { it.name.contains("pv_db") }

        pvDbFile?.writeText(FileParser.parseFile(pvDbFile).trim(songId).toString())

        paths.staging.toFile().mkdirs()

        val installFiles = allFiles.zip(allFiles.map { paths.staging
            .toFile()
            .resolve(modName)
            .resolve(it.relativeTo(modPath.toFile()))
        })

        installFiles.forEach { (from, to) ->
            to.parentFile.mkdirs()
            from.toPath().moveTo(to.toPath(), true)
        }

        extracted.toFile().deleteRecursively()

        return dmlInterface.installMod(paths.staging.resolve(modName))
    }

    fun uninstallMod(modPath: Path): Unit = TODO()

    fun uninstallSong(songId: String, modPath: Path): Unit = TODO()

    fun enableMod(modFolder: Path): Unit = TODO()

    fun enableSong(songID: String, modFolder: Path): Unit = TODO()

    fun disableMod(modFolder: Path): Unit = TODO()

    fun disableSong(songID: String, modFolder: Path): Unit = TODO()

    fun getInstalledSongs(): String = TODO()
}
