package com.robert

import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.io.path.toPath

object ProjectPaths {
    val home: Path = run {
        val codeLocation = javaClass.protectionDomain.codeSource.location.toURI().toPath()
        when {
            !codeLocation.isRegularFile() -> Path.of("").toAbsolutePath()
            codeLocation.parent.name == "lib" -> codeLocation.parent.parent
            else -> codeLocation.parent
        }
    }

    val downloads: Path = home.resolve("downloads")

    val staging: Path = home.resolve("staging")

    val gameDir : Path = Path.of("C:\\Program Files (x86)\\Steam\\steamapps\\common\\Hatsune Miku Project DIVA Mega Mix Plus")

    val modDir: Path = gameDir.resolve("mods")
}