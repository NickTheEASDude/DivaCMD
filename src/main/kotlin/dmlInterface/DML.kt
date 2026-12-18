package com.robert.dmlInterface

import com.akuleshov7.ktoml.Toml
import com.robert.fileParser.FileParser
import com.robert.fileParser.ModConfig
import com.robert.fileParser.Node
import java.io.File
import java.nio.file.Files
import java.nio.file.FileAlreadyExistsException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class DML(
    val tomlReader: Toml,
    val gameDir: File = File("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus"),
) {

    val modDir: File = gameDir.resolve("mods")

    fun installMod(file: File): File {
        var newFile = file
        if (file.listFiles()?.size == 1)
            newFile = file.listFiles()?.get(0) ?: file

        val newPath: File = gameDir.resolve(newFile.name)

        try {
            Files.move(newFile.toPath(), newPath.toPath())
        } catch (_: FileAlreadyExistsException) {
            println("File already in install directory! Skipping")
        }

        // If original folder did not get deleted (one of its subfolders was moved) delete the original
        if (file.exists()) {
            file.deleteRecursively()
        }
        return newPath
    }

    fun getAllInstalledSongs(): List<SongInfoDisp> {
        val songs = mutableListOf<SongInfoDisp>()
        val modFolders = requireNotNull(modDir.listFiles())

        for (currentFolder in modFolders) {
            val configToml = currentFolder.resolve("config.toml")
            // If config.toml does not exist, this directory definitely is not a song mod, skip it
            if (!configToml.exists()) continue

            val modConfig = tomlReader.decodeFromString<ModConfig>(configToml.readText())
            // I'm only gonna consider songs with one include at the root and hope that works for everything
            if (modConfig.include.size != 1 && modConfig.include[0] != ".") continue

            val modPvDb = currentFolder.resolve("rom").resolve("mod_pv_db.txt")
            // If mod_pv_db.txt does not exist, there's not any songs in here, so skip it
            if (!modPvDb.exists()) continue

            val parsedDb = FileParser.parseFile(modPvDb)
            for ((key, node) in parsedDb.children) {
                // If it doesn't start with pv, it isn't a song, so skip it
                if (!key.startsWith("pv")) continue

                node as Node.Branch
                val songName = (node.children["song_name"] as Node.Leaf).value
                val songNameEn = (node.children["song_name_en"] as Node.Leaf).value

                songs.add(
                    SongInfoDisp(
                        key.removePrefix("pv_"),
                        songName,
                        songNameEn,
                        modConfig.enabled,
                        currentFolder.name
                    )
                )
            }
        }
        return songs
    }

    /*
    I'm only gonna call this in the final install song method to use less disc operations,
    so know that before you use the other methods.
    */
    fun ensurePaths(songId: String, folder: File) {
        val configToml = folder.resolve("config.toml")
        require(configToml.exists())

        val modConfig = tomlReader.decodeFromString<ModConfig>(configToml.readText())
        require(modConfig.include.size == 1 && modConfig.include[0] == ".")

        val romFolder = folder.resolve("rom")
        require(romFolder.exists())

        val modPvDb = romFolder.resolve("mod_pv_db.txt")
        require(modPvDb.exists())

        val parsedDb = FileParser.parseFile(modPvDb)
        val songPrefix = "pv_$songId"
        require(parsedDb.children.containsKey(songPrefix))
    }

    fun getSongFiles(songId: String, modFolder: File): List<File> {
        val folder = if (modFolder.parentFile != modDir) modDir.resolve(modFolder)
        else modFolder.canonicalFile

        val text = (object {}.javaClass.getResource("/requiredFiles/2dRequiredFilesSong.json")?.readText()
            ?: error("2dRequiredFilesMod.json not found on classpath"))
            .replace("%pvId", songId)

        val paths = Json.parseToJsonElement(text)
            .toPaths(folder)
            .filter { it.exists() }

        return paths
    }

    fun getModFiles(modFolder: File): List<File> {
        val folder = if (modFolder.parentFile != modDir) modDir.resolve(modFolder)
        else modFolder.canonicalFile

        val text = (object {}.javaClass.getResource("/requiredFiles/2dRequiredFilesMod.json")?.readText()
            ?: error("2dRequiredFilesMod.json not found on classpath"))

        val paths = Json.parseToJsonElement(text)
            .toPaths(folder)
            // If file contains a star, search in the parent directory for a file that matches before and after the
            // star. If it can't find it, returns the star file instead
            .map { starFile ->
                if (starFile.name.contains("*")) {
                    starFile.parentFile.listFiles()?.firstOrNull { file ->
                        file.name.startsWith(starFile.name.split("*").first())
                                && file.name.endsWith(starFile.name.split("*").last())
                    } ?: starFile
                } else {
                    starFile
                }
            }
            .filter { it.exists() }
            .toMutableList()

        // Some mods include additional dlls / other stuff in the root and rom files,
        // so we should make sure to include that as well

        paths.addAll(folder.listFiles()?.filter { !it.isDirectory } ?: listOf())
        paths.addAll(folder.resolve("rom").listFiles()?.filter { !it.isDirectory } ?: listOf())

        return paths
    }

    fun trimPvDb(songId: String, pvDb: Node.Branch) =
        Node.Branch(mutableMapOf("pv_$songId" to pvDb.children["pv_$songId"] as Node.Branch))

    fun trimPvDb(songId: String, pvDb: File): Node.Branch {
        val parsedDb = FileParser.parseFile(pvDb)
        return trimPvDb(songId, parsedDb)
    }

    fun trimPvDb(songIds: List<String>, pvDb: File): Node.Branch {
        val parsedDb = FileParser.parseFile(pvDb)
        val root = Node.Branch()
        root.children.putAll(
            songIds.map { "pv_$it" to trimPvDb(it, parsedDb) }
        )
        return root
    }
}

data class SongInfoDisp(
    val id: String,
    val songName: String,
    val songNameEn: String,
    val enabled: Boolean,
    val modName: String
) {
    override fun toString(): String {
        return "$id | $songName | $songNameEn | $enabled | $modName"
    }
}
