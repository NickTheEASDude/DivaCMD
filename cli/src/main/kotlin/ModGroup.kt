package com.robert

import com.github.ajalt.clikt.command.SuspendingCliktCommand
import com.github.ajalt.clikt.core.Context

class ModGroup : SuspendingCliktCommand(name = "mod") {
    override fun help(context: Context): String = "Manage individual mods"
    override suspend fun run() = Unit
}
