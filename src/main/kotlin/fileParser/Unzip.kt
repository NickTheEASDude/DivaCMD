package com.robert.fileParser

import java.io.File
import java.util.zip.ZipInputStream

object Unzip {
    fun unzip(zipFile: File, outputDir: File) {
        ZipInputStream(zipFile.inputStream()).use { zip ->
            var entry = zip.nextEntry

            while (entry != null) {
                val outFile = File(outputDir, entry.name).canonicalFile

                if (!outFile.toPath().startsWith(outputDir.toPath())) {
                    throw SecurityException("Blocked unsafe zip entry: ${entry.name}")
                }

                if (entry.isDirectory) {
                    outFile.mkdirs()
                }
                else {
                    outFile.parentFile.mkdirs()
                    outFile.outputStream().use { out ->
                        zip.copyTo(out)
                    }
                }
                entry = zip.nextEntry
            }
        }

        println("Done! Files in ${outputDir.absolutePath}")
    }
}