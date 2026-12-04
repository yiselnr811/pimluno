package com.pimluno.app.domain.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ContentParserTest {

    private fun letter(
        direction: String = "down",
        points: String = "[[0.5,0.15],[0.5,0.85]]",
        version: Int = 1,
        words: String = """"words":{"es":{"emoji":"X","word":"x","speech":"x"},"en":{"emoji":"X","word":"x","speech":"x"}},""",
        extraItem: String = "",
    ) = """
        {"version":$version,"pack":"t","kind":"letter","items":[
        {"id":"x","speech":{"es":"x","en":"x"},$words
         "forms":{"upper":{"glyph":"X","strokes":[{"direction":"$direction","segments":[{"type":"line","points":$points}]}]}}}
        $extraItem]}
    """.trimIndent()

    private fun expectError(json: String) {
        try {
            ContentParser.parse(json)
            fail("Deberia haber fallado")
        } catch (e: ContentException) {
            assertTrue(e.message!!.isNotBlank())
        }
    }

    @Test fun validMinimalLetter_parses() {
        val items = ContentParser.parse(letter())
        assertEquals(1, items.size)
        assertEquals("letter_x_upper", items[0].key)
        assertEquals(GlyphForm.UPPER, items[0].form)
        assertEquals(1, items[0].strokes.size)
    }

    @Test fun unsupportedVersion_isRejected() = expectError(letter(version = 2))

    @Test fun declaredDirectionMustMatchGeometry() {
        expectError(letter(direction = "up")) // el trazo baja
        expectError(letter(direction = "right"))
        ContentParser.parse(letter(direction = "down"))
    }

    @Test fun unknownDirectionLabel_isRejected() = expectError(letter(direction = "sideways"))

    @Test fun pointsOutsideCanvas_areRejected() =
        expectError(letter(points = "[[0.5,0.15],[0.5,1.4]]"))

    @Test fun strokeTooShort_isRejected() =
        expectError(letter(points = "[[0.5,0.5],[0.5,0.6]]"))

    @Test fun lettersNeedWordsInBothLanguages() {
        expectError(letter(words = ""))
        expectError(letter(words = """"words":{"es":{"emoji":"X","word":"x","speech":"x"}},"""))
    }

    @Test fun unknownSegmentType_isRejected() {
        expectError(letter().replace("\"line\"", "\"spline\""))
    }

    @Test fun duplicateIds_areRejected() {
        val second = """,{"id":"x","speech":{"es":"x","en":"x"},
            "words":{"es":{"emoji":"X","word":"x","speech":"x"},"en":{"emoji":"X","word":"x","speech":"x"}},
            "forms":{"upper":{"glyph":"X","strokes":[{"direction":"down","segments":[{"type":"line","points":[[0.5,0.15],[0.5,0.85]]}]}]}}}"""
        expectError(letter(extraItem = second))
    }

    @Test fun malformedJson_isRejected() = expectError("{ not json")

    @Test fun numberGlyphMustMatchValue() {
        val json = """{"version":1,"pack":"n","kind":"number","items":[
            {"id":"5","value":4,"speech":{"es":"cinco","en":"five"},
             "object":{"emoji":"X","name":{"es":"x","en":"x"}},
             "forms":{"digit":{"glyph":"5","strokes":[{"direction":"down","segments":[{"type":"line","points":[[0.5,0.15],[0.5,0.85]]}]}]}}}]}"""
        expectError(json)
    }

    @Test fun arcClosedCounterClockwise_isAcceptedAsCcw_andRejectedAsCw() {
        fun circle(dir: String) = """{"version":1,"pack":"t","kind":"letter","items":[
            {"id":"o","speech":{"es":"o","en":"oh"},
             "words":{"es":{"emoji":"X","word":"x","speech":"x"},"en":{"emoji":"X","word":"x","speech":"x"}},
             "forms":{"upper":{"glyph":"O","strokes":[{"direction":"$dir","segments":[
               {"type":"arc","cx":0.5,"cy":0.5,"rx":0.3,"ry":0.3,"from":-90,"to":-450}]}]}}}]}"""
        ContentParser.parse(circle("ccw"))
        expectError(circle("cw"))
    }

    @Test fun manifest_rejectsPathTricks() {
        assertEquals(listOf("a.json"), ContentManifest.parse("""{"packs":["a.json"]}"""))
        try {
            ContentManifest.parse("""{"packs":["../evil.json"]}""")
            fail("Deberia fallar")
        } catch (e: ContentException) {
            // esperado
        }
    }
}
