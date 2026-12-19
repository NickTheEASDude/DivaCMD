package com.robert

import java.nio.file.Path


interface IProjectPath {
    val home: Path

    val downloads: Path

    val staging: Path

    val gameDir : Path

    val modDir: Path
}