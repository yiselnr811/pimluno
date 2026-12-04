package com.pimluno.app.domain.strokes

enum class ArrowMode { ALWAYS, START_ONLY, HINT_ONLY }

/**
 * Todas las medidas estan en fracciones del lado del lienzo (o del largo del camino).
 *
 * Dos niveles de exigencia, siempre positivos:
 *  - TERMINAR (coverage, completeAt, tolerance): amplio, para que el nino siempre pueda acabar.
 *  - DOMINIO (masteryCoverage, minDirection, minEfficiency, minClose, maxGestures): mide la calidad
 *    del movimiento. No cumplirlo nunca muestra un error: solo no suma la estrella de dominio.
 */
enum class Difficulty(
    val tolerance: Float,
    val startRadius: Float,
    val maxJump: Float,
    val coverage: Float,
    val completeAt: Float,
    val masteryCoverage: Float,
    val minDirection: Float,
    val minEfficiency: Float,
    val minClose: Float,
    val maxGestures: Int,
    val guideAlpha: Float,
    val arrowMode: ArrowMode,
) {
    EASY(0.15f, 0.12f, 0.30f, 0.75f, 0.90f, 0.90f, 0.80f, 0.50f, 0.55f, 4, 1.0f, ArrowMode.ALWAYS),
    MEDIUM(0.11f, 0.10f, 0.22f, 0.85f, 0.93f, 0.92f, 0.85f, 0.60f, 0.65f, 3, 0.8f, ArrowMode.START_ONLY),
    HARD(0.08f, 0.08f, 0.15f, 0.90f, 0.95f, 0.95f, 0.90f, 0.70f, 0.70f, 2, 0.5f, ArrowMode.HINT_ONLY);

    companion object {
        fun fromName(name: String?): Difficulty = entries.firstOrNull { it.name == name } ?: EASY
    }
}
