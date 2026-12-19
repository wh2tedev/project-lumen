// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 wh2tedev

package dev.ash.core.designsystem

import android.content.Context

/** Maps file extensions to the Devicon logo fetched at build time (`lang_<name>` drawables). */
object FileIcons {
    private val byExtension = buildMap {
        fun add(name: String, vararg extensions: String) = extensions.forEach { put(it, name) }
        add("kotlin", "kt", "kts")
        add("java", "java")
        add("python", "py", "pyw")
        add("javascript", "js", "mjs", "cjs")
        add("typescript", "ts")
        add("react", "jsx", "tsx")
        add("html5", "html", "htm")
        add("css3", "css")
        add("sass", "scss", "sass")
        add("markdown", "md", "markdown")
        add("lua", "lua")
        add("rust", "rs")
        add("go", "go")
        add("c", "c", "h")
        add("cplusplus", "cpp", "cc", "cxx", "hpp")
        add("csharp", "cs")
        add("php", "php")
        add("ruby", "rb")
        add("swift", "swift")
        add("dart", "dart")
        add("bash", "sh", "bash")
        add("yaml", "yml", "yaml")
        add("gradle", "gradle")
        add("vuejs", "vue")
        add("perl", "pl")
        add("haskell", "hs")
        add("scala", "scala")
        add("elixir", "ex", "exs")
        add("r", "r")
        add("julia", "jl")
        add("groovy", "groovy")
        add("powershell", "ps1")
        add("json", "json")
    }
    private val cache = HashMap<String, Int>()

    /** Returns the drawable id for [extension], or 0 when there is no logo (the badge is used then). */
    fun resource(context: Context, extension: String): Int = synchronized(cache) {
        cache.getOrPut(extension.lowercase()) {
            byExtension[extension.lowercase()]
                ?.let { context.resources.getIdentifier("lang_$it", "drawable", context.packageName) } ?: 0
        }
    }
}
