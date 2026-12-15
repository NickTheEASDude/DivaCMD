package com.robert.fileParser

import org.apache.commons.compress.archivers.sevenz.SevenZFile
import java.io.File
import java.nio.file.Path
import java.util.zip.ZipInputStream

// Extension function that unzips a file based on its ending. If not compatible, just returns the file.
fun File.unzip(outputDir: File) = when (this.name.split(".").last()) {
    "zip" -> Unzip.unzip(this, outputDir)
    "7z" -> Unzip.un7z(this, outputDir)
    else -> this
}

object Unzip {
    fun unzip(archive: File, outputDir: File): File {
        ZipInputStream(archive.inputStream()).use { zip ->
            outputDir.mkdirs()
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
        return outputDir.canonicalFile
    }

    fun un7z(archive: File, outputDir: File): File {
        SevenZFile.builder().setFile(archive).get().use { zip ->
            outputDir.mkdirs()
            val root = outputDir.canonicalFile
            var entry = zip.nextEntry

            while (entry != null) {
                val outFile = File(root, entry.name).canonicalFile

                if (!outFile.toPath().startsWith(root.toPath())) {
                    throw SecurityException("Block unsafe 7z entry: ${entry.name}")
                }

                if (entry.isDirectory) {
                    outFile.mkdirs()
                }
                else {
                    outFile.parentFile.mkdirs()
                    outFile.outputStream().use { out ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val n = zip.read(buffer)
                            if (n == -1) break
                            out.write(buffer, 0, n)
                        }
                    }
                }
                entry = zip.nextEntry
            }
        }
        println("Done! Files in ${outputDir.absolutePath}")
        return outputDir.canonicalFile
    }
}