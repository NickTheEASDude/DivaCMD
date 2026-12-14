package com.robert.FileParser

import kotlin.collections.iterator

public sealed interface Node {
    public data class Leaf(val value: String) : Node {
        override fun toString(): String {
            return value
        }
    }
    public data class Branch(val children: MutableMap<String, Node> = mutableMapOf()) : Node {
        override fun toString(): String = lines("").joinToString("\n")

        private fun lines(prefix: String): Sequence<String> = sequence {
            for ((key, node) in children) {
                val path = if (prefix.isEmpty()) key else "$prefix.$key"
                when (node) {
                    is Leaf -> yield("$path=${node}")
                    is Branch -> yieldAll(node.lines(path))
                }
            }
        }
    }
}

fun Node.Branch.put(path: List<String>, value: String) {
    var current = this
    for (key in path.dropLast(1)) {
        current = current.children.getOrPut(key) { Node.Branch() } as? Node.Branch ?:
        error("($key) already holds a value!")
    }
    current.children[path.last()] = Node.Leaf(value)
}
