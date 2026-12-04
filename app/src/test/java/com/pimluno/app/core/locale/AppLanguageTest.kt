package com.pimluno.app.core.locale

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test fun normalize_unknownFallsBackToSystem() {
        assertEquals("system", AppLanguage.normalize("fr"))
        assertEquals("system", AppLanguage.normalize(null))
        assertEquals("es", AppLanguage.normalize("es"))
    }

    @Test fun effective_usesSystemOnlyForSpanishOrEnglish() {
        assertEquals("es", AppLanguage.effective("system", "es"))
        assertEquals("en", AppLanguage.effective("system", "fr"))
        assertEquals("en", AppLanguage.effective("en", "es"))
    }

    @Test fun toggle_switchesBetweenLanguages() {
        assertEquals("en", AppLanguage.toggle("es", "es"))
        assertEquals("es", AppLanguage.toggle("en", "en"))
        assertEquals("en", AppLanguage.toggle("system", "es"))
    }
}
