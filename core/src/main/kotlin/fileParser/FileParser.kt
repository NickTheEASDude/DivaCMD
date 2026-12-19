package com.robert.fileParser

import java.io.File


class FileParser(val file: File) {
    companion object {
        fun parseFile(file: File): Node.Branch {
            val parser = FileParser(file)
            return parser.parseToMap()
        }

        fun parsePath(path: String): Node.Branch = parseFile(File(path))
    }

    constructor(path: String) : this(File(path))

    fun parseToMap(): Node.Branch {
        val root = Node.Branch()
        file.useLines { lines ->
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