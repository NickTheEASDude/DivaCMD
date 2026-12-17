package com.robert.dmlInterface

import com.akuleshov7.ktoml.Toml
import com.robert.fileParser.FileParser
import com.robert.fileParser.ModConfig
import com.robert.fileParser.Node
import java.io.File
import java.nio.file.Files
import java.nio.file.FileAlreadyExistsException
import java.util.Stack
import kotlinx.serialization.decodeFromString

class DML(
    val tomlReader: Toml,
    val gameDir: File = File("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus"),
) {

    val modDir: File = gameDir.resolve("mods")

    fun installMod(file: File) {
        var newFile = file
        if (file.listFiles()?.size == 1)
            newFile = file.listFiles()?.get(0) ?: file
        try {
            Files.move(newFile.toPath(), gameDir.toPath().resolve(newFile.name))
        }
        catch (e: FileAlreadyExistsException) {
            println("File already in install directory! Skipping")
        }

        // If original folder did not get deleted (one of its subfolders was moved) delete the original
        if (file.exists()) {
            file.deleteRecursively()
        }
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

                val songName = ((node as Node.Branch).children["song_name"] as Node.Leaf).value
                val songNameEn = ((node as Node.Branch).children["song_name_en"] as Node.Leaf).value

                songs.add(SongInfoDisp(
                    key.split("_").last().toLong(),
                    songName,
                    songNameEn,
                    modConfig.enabled,
                    currentFolder.name
                ))
            }
        }
        return songs
    }
}

data class SongInfoDisp (
    val id: Long,
    val songName: String,
    val songNameEn: String,
    val enabled: Boolean,
    val modName: String
) {
    override fun toString(): String {
        return "$id | $songName | $songNameEn | $enabled | $modName"
    }
}
