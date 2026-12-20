package com.robert.fileParser

import kotlinx.serialization.Serializable

@Serializable
data class ModConfig(
    var enabled: Boolean,
    val name: String,
    val author: String,
    val version: String,
    val include: List<String>,
    val date: String? = null,
    val description: String? = null,
    val dll: List<String> = emptyList(),
)