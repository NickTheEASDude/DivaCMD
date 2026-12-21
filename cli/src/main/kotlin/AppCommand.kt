package com.robert

import com.github.ajalt.clikt.command.SuspendingCliktCommand
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.requireObject

abstract class AppCommand(name: String, val help: String) : CliktCommand(name) {
    override fun help(context: Context): String = help
    val app by requireObject<App>()
    override fun run() = Unit
}

abstract class SuspendingAppCommand(name: String, val help: String) : SuspendingCliktCommand(name) {
    override fun help(context: Context): String = help
    val app by requireObject<App>()
    override suspend fun run() = Unit
}