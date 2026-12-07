package com.pimluno.app.domain.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test fun everyItem_hasPronunciationAndAssociationsInSupportedLanguages() {
        for (item in ShippedContent.library().items) {
            assertTrue("${item.key} es", item.speech.es.isNotBlank())
            if (item.kind == ItemKind.LETTER) {
                assertNotNull("${item.key} words es", item.words["es"])
                if (item.key.startsWith("letter_enye_")) {
                    assertTrue("${item.key} no debe tener pronunciacion inglesa", item.speech.en.isBlank())
                    assertEquals(null, item.words["en"])
                } else {
                    assertTrue("${item.key} en", item.speech.en.isNotBlank())
                    assertNotNull("${item.key} words en", item.words["en"])
                }
            } else {
                assertTrue("${item.key} en", item.speech.en.isNotBlank())
            }
        }
    }

    @Test fun spanishAlphabet_hasAllTwentySevenLettersInBothCases() {
        val lib = ShippedContent.library()
        for (letter in "abcdefghijklmnñopqrstuvwxyz") {
            val id = if (letter == 'ñ') "enye" else letter.toString()
            assertNotNull("falta ${letter.uppercaseChar()}", lib.find("letter_${id}_upper"))
            assertNotNull("falta $letter", lib.find("letter_${id}_lower"))
        }
    }

    @Test fun englishAlphabet_hasAllTwentySixLettersInBothCases() {
        val lib = ShippedContent.library()
        for (letter in "abcdefghijklmnopqrstuvwxyz") {
            assertNotNull("falta ${letter.uppercaseChar()}", lib.find("letter_${letter}_upper"))
            assertNotNull("falta $letter", lib.find("letter_${letter}_lower"))
        }
    }

    @Test fun library_nextWalksTheListInOrder() {
        val lib = ShippedContent.library()
        val a = lib.find("letter_a_upper")!!
        assertEquals("letter_b_upper", lib.next(a)!!.key)
        val n = lib.find("letter_n_upper")!!
        assertEquals("letter_enye_upper", lib.next(n)!!.key)

        val enye = lib.find("letter_enye_upper")!!
        assertEquals("letter_o_upper", lib.next(enye)!!.key)

        val u = lib.find("letter_u_upper")!!
        assertEquals("letter_v_upper", lib.next(u)!!.key)

        assertEquals("num_1", lib.next(lib.number(0)!!)!!.key)
    }
}
