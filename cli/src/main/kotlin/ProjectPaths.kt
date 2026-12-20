package com.robert

import java.io.File
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.io.path.toPath

object ProjectPaths : IProjectPath {
    override val home: Path = run {
        val codeLocation = javaClass.protectionDomain.codeSource.location.toURI().toPath()
        when {
            !codeLocation.isRegularFile() -> Path.of("").toAbsolutePath()
            codeLocation.parent.name == "lib" -> codeLocation.parent.parent
            else -> codeLocation.parent
        }
    }

    override val downloads: Path = home.resolve("downloads")

    override val staging: Path = home.resolve("staging")

    override val gameDir : Path = Path.of("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus")

    override val modDir: Path = gameDir.resolve("mods")

    override val dataFile: File = home.resolve("data.json").toFile()
}