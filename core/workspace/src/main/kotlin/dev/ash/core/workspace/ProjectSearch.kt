// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 wh2tedev

package dev.ash.core.workspace

import java.io.File
import java.util.regex.PatternSyntaxException

/** Text search across a project folder. Blocking: call it from a background dispatcher. */
object ProjectSearch {
    data class Match(val file: File, val line: Int, val text: String)

    data class Result(val matches: List<Match>, val truncated: Boolean = false, val error: String? = null)

    private val skippedFolders = setOf(".git", ".gradle", ".idea", "build", "node_modules", "dist", "out", ".cxx")
    private const val MAX_FILE_BYTES = 2L * 1024 * 1024

    fun search(
        root: File,
        query: String,
        regex: Boolean,
        matchCase: Boolean,
        limit: Int = 500,
        cancelled: () -> Boolean = { false },
    ): Result {
        if (query.isEmpty()) return Result(emptyList())
        val options = if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)
        val pattern = try {
            Regex(if (regex) query else Regex.escape(query), options)
        } catch (error: PatternSyntaxException) {
            return Result(emptyList(), error = error.description)
        }
        val found = ArrayList<Match>()
        for (file in root.walkTopDown().onEnter { it.name !in skippedFolders }) {
            if (cancelled()) break
            if (!file.isFile || file.length() > MAX_FILE_BYTES || isBinary(file)) continue
            runCatching {
                file.bufferedReader().useLines { lines ->
                    lines.forEachIndexed { index, line ->
                        if (pattern.containsMatchIn(line)) {
                            found += Match(file, index + 1, line.trim().take(200))
                            if (found.size >= limit) return Result(found, truncated = true)
                        }
                    }
                }
            }
        }
        return Result(found)
    }

    private fun isBinary(file: File): Boolean = runCatching {
        file.inputStream().use { input ->
            val buffer = ByteArray(8000)
            val count = input.read(buffer)
            (0 until maxOf(count, 0)).any { buffer[it] == 0.toByte() }
        }
    }.getOrDefault(true)
}
