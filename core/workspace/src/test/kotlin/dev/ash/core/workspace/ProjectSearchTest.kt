// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 wh2tedev

package dev.ash.core.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProjectSearchTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun findsLinesAndSkipsIgnoredAndBinaryFiles() {
        temp.newFile("a.kt").writeText("fun main() {\n    println(\"Hello\")\n}\n")
        temp.newFolder(".git").resolve("config").writeText("hello")
        temp.newFile("blob.bin").writeBytes(byteArrayOf(104, 101, 108, 108, 111, 0, 1))
        val result = ProjectSearch.search(temp.root, "hello", regex = false, matchCase = false)
        assertEquals(listOf(2), result.matches.map { it.line })
        assertEquals("a.kt", result.matches.single().file.name)
    }

    @Test
    fun honorsCaseAndRegex() {
        temp.newFile("a.txt").writeText("Foo\nfoo\nfo0\n")
        assertEquals(1, ProjectSearch.search(temp.root, "Foo", regex = false, matchCase = true).matches.size)
        assertEquals(3, ProjectSearch.search(temp.root, "fo[o0]", regex = true, matchCase = false).matches.size)
    }

    @Test
    fun reportsInvalidRegexAndTruncates() {
        assertNotNull(ProjectSearch.search(temp.root, "(", regex = true, matchCase = false).error)
        temp.newFile("many.txt").writeText("x\n".repeat(10))
        assertTrue(ProjectSearch.search(temp.root, "x", regex = false, matchCase = false, limit = 3).truncated)
    }
}
