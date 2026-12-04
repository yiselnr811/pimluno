package com.pimluno.app.domain.learning

import java.io.File

/** Acceso a los JSON REALES que se empaquetan en la app (las pruebas corren con cwd = app/). */
internal object ShippedContent {
    val dir = File("src/main/assets/content")

    fun manifest(): List<String> {
        check(dir.exists()) { "No existe ${dir.absolutePath}" }
        return ContentManifest.parse(File(dir, "manifest.json").readText())
    }

    fun packs(): Map<String, List<LearningItem>> =
        manifest().associateWith { ContentParser.parse(File(dir, it).readText()) }

    fun library(): ContentLibrary = ContentLibrary(packs().values.flatten())
}
