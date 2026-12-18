package com.robert

import com.robert.dmaInterface.DMA
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.toPath

object ProjectPaths {
    val home: Path = run {
        val codeLocation = javaClass.protectionDomain.codeSource.location.toURI().toPath()
        if (codeLocation.isRegularFile()) codeLocation.parent
        else Path.of("").toAbsolutePath()
    }

    val downloads: Path = home.resolve("downloads")
}