package com.robert.dmlInterface

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.nio.file.Path
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries

fun JsonElement.toPaths(root: Path): List<File> = when (this) {
    is JsonArray -> flatMap { entry ->
        // Star files just use listDirectoryEntries cause it turns out it already does that
        val name = entry.jsonPrimitive.content
        if ('*' in name) {
            if (root.isDirectory()) root.listDirectoryEntries(name).map { it.toFile() } else emptyList()
        } else {
            listOf(root.resolve(name).toFile())
        }
    }
    is JsonObject -> flatMap { (key, value) ->
        val dir = if (key == ".") root else root.resolve(key)
        value.toPaths(dir)
    }
    else -> error("Unexpected json value: $this")
}
