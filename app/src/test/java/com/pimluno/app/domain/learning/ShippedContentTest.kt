package com.pimluno.app.domain.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShippedContentTest {

    @Test fun everyListedPack_parsesAndValidates() {
        val packs = ShippedContent.packs()
        assertTrue(packs.isNotEmpty())
        packs.forEach { (file, items) -> assertTrue("$file vacio", items.isNotEmpty()) }
    }

    @Test fun manifest_listsEveryJsonFileInTheFolder() {
        val onDisk = ShippedContent.dir.listFiles { f -> f.name.endsWith(".json") && f.name != "manifest.json" }!!
            .map { it.name }.toSet()
        assertEquals("Todo paquete debe estar en manifest.json", onDisk, ShippedContent.manifest().toSet())
    }

    @Test fun keys_areUniqueAcrossPacks() {
        val all = ShippedContent.packs().values.flatten()
        assertEquals(all.size, all.map { it.key }.toSet().size)
    }

    @Test fun vowels_existInBothCases() {
        val lib = ShippedContent.library()
        for (v in "aeiou") {
            assertNotNull("falta ${v} mayuscula", lib.find("letter_${v}_upper"))
            assertNotNull("falta ${v} minuscula", lib.find("letter_${v}_lower"))
            assertEquals(v.uppercaseChar().toString(), lib.find("letter_${v}_upper")!!.glyph)
            assertEquals(v.toString(), lib.find("letter_${v}_lower")!!.glyph)
        }
    }

    @Test fun digits_zeroToNine_existWithMatchingValues() {
        val lib = ShippedContent.library()
        for (n in 0..9) {
            val item = lib.number(n)
            assertNotNull("falta el numero $n", item)
            assertEquals(n.toString(), item!!.glyph)
            assertNotNull(item.countObject)
        }
    }

    @Test fun everyItem_hasPronunciationAndAssociationsInBothLanguages() {
        for (item in ShippedContent.library().items) {
            assertTrue("${item.key} es", item.speech.es.isNotBlank())
            assertTrue("${item.key} en", item.speech.en.isNotBlank())
            if (item.kind == ItemKind.LETTER) {
                item.languages.forEach { assertNotNull("${item.key} words $it", item.words[it]) }
            }
        }
    }

    @Test fun alphabets_areCompleteAndSeparatedByLanguage() {
        val lib = ShippedContent.library()
        for ((lang, alphabet) in listOf("es" to "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ", "en" to "ABCDEFGHIJKLMNOPQRSTUVWXYZ")) {
            val l = lib.forLanguage(lang)
            assertEquals(alphabet, l.byKind(ItemKind.LETTER, GlyphForm.UPPER).joinToString("") { it.glyph })
            assertEquals(alphabet.lowercase(), l.byKind(ItemKind.LETTER, GlyphForm.LOWER).joinToString("") { it.glyph })
            assertEquals(10, l.byKind(ItemKind.NUMBER).size)
        }
    }

    @Test fun library_nextWalksTheListInOrder() {
        val lib = ShippedContent.library()
        val a = lib.find("letter_a_upper")!!
        assertEquals("letter_b_upper", lib.next(a)!!.key)
        val u = lib.find("letter_u_upper")!!
        assertEquals("letter_v_upper", lib.next(u)!!.key)
        assertEquals(null, lib.next(lib.find("letter_z_upper")!!)) // no salta a minusculas
        assertEquals("num_1", lib.next(lib.number(0)!!)!!.key)
    }
}
