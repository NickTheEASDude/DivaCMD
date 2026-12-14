package com.robert

import com.robert.FileParser.FileParser

fun main() {
    val parsed = FileParser.parsePath("src/main/resources/mod_pv_db.txt")
    println(parsed)
}
