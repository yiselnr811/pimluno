package com.pimluno.app.domain.learning

import com.pimluno.app.domain.strokes.GuidePath
import com.pimluno.app.domain.strokes.Pt
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class ContentException(message: String) : Exception(message)

/** Lee manifest.json: la lista de paquetes de contenido a cargar, en orden. */
object ContentManifest {
    fun parse(json: String): List<String> {
        try {
            val arr = JSONObject(json).getJSONArray("packs")
            val files = (0 until arr.length()).map { arr.getString(it) }
            for (f in files) {
                if (!f.endsWith(".json") || f.contains("/") || f.contains("\\") || f.contains("..")) {
                    throw ContentException("nombre de paquete no permitido: $f")
                }
            }
            return files
        } catch (e: JSONException) {
            throw ContentException("manifest invalido: ${e.message}")
        }
    }
}

/**
 * Convierte un paquete JSON en elementos aprendibles, VALIDANDO todo:
 * rango de coordenadas, longitud minima, direccion declarada vs real, idiomas, ids unicos.
 * Un paquete invalido lanza ContentException (la app lo omite; las pruebas fallan en CI).
 */
object ContentParser {
    const val VERSION = 1
    const val MIN_STROKE_LENGTH = 0.18f

    private val ID = Regex("[A-Za-z0-9_]+")
    private val FORMS = listOf(
        "upper" to GlyphForm.UPPER,
        "lower" to GlyphForm.LOWER,
        "digit" to GlyphForm.DIGIT,
    )

    private fun fail(message: String): Nothing = throw ContentException(message)

    fun parse(json: String): List<LearningItem> {
        try {
            return parseUnsafe(json)
        } catch (e: ContentException) {
            throw e
        } catch (e: JSONException) {
            throw ContentException("JSON mal formado: ${e.message}")
        } catch (e: IllegalArgumentException) {
            throw ContentException("dato invalido: ${e.message}")
        }
    }

    private fun parseUnsafe(json: String): List<LearningItem> {
        val root = JSONObject(json)
        if (root.optInt("version", -1) != VERSION) fail("version no soportada (se espera $VERSION)")
        val pack = root.optString("pack", "")
        if (!ID.matches(pack)) fail("pack invalido: '$pack'")
        val kind = when (root.optString("kind", "")) {
            "letter" -> ItemKind.LETTER
            "number" -> ItemKind.NUMBER
            else -> fail("kind debe ser 'letter' o 'number'")
        }
        val arr = root.optJSONArray("items") ?: fail("falta 'items'")
        if (arr.length() == 0) fail("'items' esta vacio")

        val out = mutableListOf<LearningItem>()
        val ids = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.getString("id")
            if (!ID.matches(id)) fail("id invalido: '$id'")
            if (!ids.add(id)) fail("id duplicado: '$id'")
            out += parseItem(pack, kind, id, o)
        }
        return out
    }

    private fun parseItem(pack: String, kind: ItemKind, id: String, o: JSONObject): List<LearningItem> {
        val speech = localized(o.getJSONObject("speech"), "speech de '$id'")
        val words = parseWords(o.optJSONObject("words"), id)
        val declared = o.optJSONArray("languages")
        val languages = if (declared == null) {
            setOf("es", "en")
        } else {
            (0 until declared.length()).map { declared.getString(it) }.toSet()
        }
        if (languages.isEmpty() || !setOf("es", "en").containsAll(languages)) fail("'$id': languages invalido")

        var value: Int? = null
        var countObject: CountObject? = null
        if (kind == ItemKind.LETTER) {
            if (languages.any { words[it] == null }) fail("'$id': faltan words para sus idiomas")
        } else {
            val v = o.getInt("value")
            if (v < 0 || v > 99) fail("'$id': value fuera de rango")
            value = v
            val obj = o.getJSONObject("object")
            val emoji = obj.getString("emoji")
            if (emoji.isBlank()) fail("'$id': object.emoji vacio")
            countObject = CountObject(emoji, localized(obj.getJSONObject("name"), "object.name de '$id'"))
        }

        val forms = o.getJSONObject("forms")
        val allowed = if (kind == ItemKind.LETTER) setOf("upper", "lower") else setOf("digit")
        val names = forms.keys()
        while (names.hasNext()) {
            val n = names.next()
            if (n !in allowed) fail("'$id': forma no permitida '$n'")
        }

        val items = mutableListOf<LearningItem>()
        for ((name, form) in FORMS) {
            if (!forms.has(name)) continue
            val f = forms.getJSONObject(name)
            val glyph = f.getString("glyph")
            if (glyph.isBlank()) fail("'$id/$name': glyph vacio")
            if (kind == ItemKind.NUMBER && glyph != value.toString()) {
                fail("'$id': el glyph '$glyph' no coincide con value $value")
            }
            val key = if (kind == ItemKind.LETTER) "letter_${id}_$name" else "num_$id"
            val strokes = parseStrokes(key, f.getJSONArray("strokes"))
            items += LearningItem(key, pack, kind, form, glyph, strokes, speech, words, value, countObject, languages)
        }
        if (items.isEmpty()) fail("'$id': sin formas")
        return items
    }

    private fun parseStrokes(key: String, arr: JSONArray): List<StrokeDef> {
        if (arr.length() == 0) fail("'$key': sin trazos")
        val out = mutableListOf<StrokeDef>()
        for (i in 0 until arr.length()) {
            val where = "'$key' trazo ${i + 1}"
            val so = arr.getJSONObject(i)
            val direction = so.getString("direction")
            if (direction !in DirectionCheck.labels) fail("$where: direccion desconocida '$direction'")
            val segsJson = so.getJSONArray("segments")
            if (segsJson.length() == 0) fail("$where: sin segmentos")
            val segments = (0 until segsJson.length()).map { parseSegment(segsJson.getJSONObject(it), where) }
            val pts = StrokeBuilder.build(segments)
            if (pts.size < 2) fail("$where: menos de 2 puntos")
            if (pts.any { it.x < 0f || it.x > 1f || it.y < 0f || it.y > 1f }) {
                fail("$where: hay puntos fuera del lienzo [0,1]")
            }
            val path = GuidePath(pts)
            if (path.length < MIN_STROKE_LENGTH) {
                fail("$where: demasiado corto (${path.length}); minimo $MIN_STROKE_LENGTH")
            }
            DirectionCheck.check(direction, path)?.let { fail("$where: $it") }
            out += StrokeDef(direction, path)
        }
        return out
    }

    private fun parseSegment(s: JSONObject, where: String): Segment = when (val type = s.getString("type")) {
        "line" -> {
            val arr = s.getJSONArray("points")
            if (arr.length() < 2) fail("$where: una linea necesita al menos 2 puntos")
            Segment.Line(
                (0 until arr.length()).map {
                    val p = arr.getJSONArray(it)
                    Pt(p.getDouble(0).toFloat(), p.getDouble(1).toFloat())
                },
            )
        }
        "arc" -> {
            val arc = Segment.Arc(
                cx = s.getDouble("cx").toFloat(),
                cy = s.getDouble("cy").toFloat(),
                rx = s.getDouble("rx").toFloat(),
                ry = s.getDouble("ry").toFloat(),
                from = s.getDouble("from").toFloat(),
                to = s.getDouble("to").toFloat(),
            )
            val sweep = kotlin.math.abs(arc.to - arc.from)
            if (arc.rx <= 0f || arc.ry <= 0f) fail("$where: radios del arco deben ser positivos")
            if (sweep <= 0f || sweep > 720f) fail("$where: barrido del arco fuera de rango")
            arc
        }
        else -> fail("$where: tipo de segmento desconocido '$type'")
    }

    private fun localized(o: JSONObject, what: String): LocalizedText {
        val es = o.getString("es")
        val en = o.getString("en")
        if (es.isBlank() || en.isBlank()) fail("$what: texto vacio")
        return LocalizedText(es, en)
    }

    private fun parseWords(o: JSONObject?, id: String): Map<String, WordCard> {
        if (o == null) return emptyMap()
        val out = linkedMapOf<String, WordCard>()
        for (lang in listOf("es", "en")) {
            if (!o.has(lang)) continue
            val c = o.getJSONObject(lang)
            val emoji = c.getString("emoji")
            val word = c.getString("word")
            val speech = c.getString("speech")
            if (emoji.isBlank() || word.isBlank() || speech.isBlank()) fail("'$id': words.$lang incompleto")
            out[lang] = WordCard(emoji, word, speech)
        }
        return out
    }
}
