package com.robert

import java.io.File
import java.nio.charset.Charset


class FileParser(val file: File) {
    companion object {
        fun parseFile(file: File): Node.Branch {
            val parser = FileParser(file)
            return parser.parseToMap()
        }

        fun parsePath(path: String): Node.Branch = FileParser.parseFile(File(path))
    }

    constructor(path: String) : this(File(path))

    fun parseToMap(): Node.Branch {
        val root = Node.Branch()
        file.useLines(Charset.forName("UTF_8")) { lines ->
            lines.forEach{ line ->
                val parts = line.split("=", limit = 2)
                if (parts.size != 2)
                    return@forEach
                val (key, value) = parts
                val path = key.split(".")
                root.put(path, value)
            }
        }

        return root
    }
}