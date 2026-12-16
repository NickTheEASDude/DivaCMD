package com.robert.dmlInterface

import java.io.File
import java.nio.file.Files
import java.nio.file.FileAlreadyExistsException

class DML(
    val gameDir: File = File("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus\\mods")
) {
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

    
}