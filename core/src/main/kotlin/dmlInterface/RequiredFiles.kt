package com.robert.dmlInterface

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.nio.file.Path

fun JsonElement.toPaths(root: Path): List<File> = when (this) {
    is JsonArray -> map { root.resolve(it.jsonPrimitive.content).toFile() }
    is JsonObject -> flatMap { (key, value) ->
        val dir = if (key == ".") root else root.resolve(key)
        value.toPaths(dir)
    }
    else -> error("Unexpected json value: $this")
}
