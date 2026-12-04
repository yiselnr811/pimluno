package com.pimluno.app.core.locale

/** Idiomas soportados: "es", "en" o "system" (segun el telefono). */
object AppLanguage {
    const val SYSTEM = "system"
    private val supported = setOf("es", "en")

    fun normalize(code: String?): String =
        if (code != null && code in supported) code else SYSTEM

    /** Idioma real en uso (siempre "es" o "en"). */
    fun effective(stored: String, systemLang: String): String =
        when {
            stored in supported -> stored
            systemLang == "es" -> "es"
            else -> "en"
        }

    fun toggle(stored: String, systemLang: String): String =
        if (effective(stored, systemLang) == "es") "en" else "es"
}
