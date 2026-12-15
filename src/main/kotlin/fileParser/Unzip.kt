package com.robert.fileParser

import java.io.File
import java.util.zip.ZipInputStream

object Unzip {
    fun unzip(archive: File, outputDir: File) {
        ZipInputStream(archive.inputStream()).use { zip ->
            var entry = zip.nextEntry
            val root = outputDir.canonicalFile

            while (entry != null) {
                val outFile = File(root, entry.name).canonicalFile

                if (!outFile.toPath().startsWith(root.toPath())) {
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