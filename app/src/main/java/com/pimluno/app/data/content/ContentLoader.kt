package com.pimluno.app.data.content

import android.content.Context
import android.content.res.AssetManager
import android.util.Log
import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.ContentManifest
import com.pimluno.app.domain.learning.ContentParser
import com.pimluno.app.domain.learning.LearningItem

/**
 * Carga el contenido offline desde assets/content. Un paquete danado se OMITE (se registra en
 * logcat) en lugar de tumbar la app; las pruebas unitarias validan los paquetes enviados.
 */
object ContentLoader {
    private const val DIR = "content"
    private const val TAG = "PIMLUNO"

    fun load(context: Context): ContentLibrary {
        val assets = context.assets
        val files = try {
            ContentManifest.parse(read(assets, "$DIR/manifest.json"))
        } catch (e: Exception) {
            Log.w(TAG, "manifest no disponible: ${e.message}")
            return ContentLibrary(emptyList())
        }
        val all = mutableListOf<LearningItem>()
        for (f in files) {
            try {
                all += ContentParser.parse(read(assets, "$DIR/$f"))
            } catch (e: Exception) {
                Log.w(TAG, "paquete $f omitido: ${e.message}")
            }
        }
        return ContentLibrary(all)
    }

    private fun read(assets: AssetManager, path: String): String =
        assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
