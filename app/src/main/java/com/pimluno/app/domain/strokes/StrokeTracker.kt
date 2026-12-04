package com.pimluno.app.domain.strokes

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

data class StrokeResult(
    val completed: Boolean,
    val mastered: Boolean,
    val coverage: Float,
    val direction: Float,
    val efficiency: Float,
    val closeRatio: Float,
    val gestures: Int,
)

/**
 * Evalua UN trazo guiado. Nunca reinicia ni penaliza: el progreso solo crece.
 *
 * Reglas:
 *  1. Solo se empieza tocando el punto de inicio (grande).
 *  2. El progreso solo cuenta en una ventana alrededor del primer segmento sin cubrir
 *     [contiguous - BACK_SLACK, contiguous + maxJump]: ensena direccion y orden sin castigar.
 *  3. Levantar el dedo conserva el progreso; se continua desde el punto brillante.
 *  4. Salirse de la franja o ir hacia atras se ignora (no resta). Mucho movimiento ignorado
 *     solo activa una AYUDA (needsHint).
 *  5. "Terminado" = cobertura + alcanzar el final. "Dominio" = ademas direccion, economia de
 *     movimiento, cercania a la linea y pocos levantamientos.
 */
class StrokeTracker(val path: GuidePath, val difficulty: Difficulty) {
    companion object {
        const val SEGMENTS = 12
        const val MAX_STEP = 0.02f
        const val BACK_SLACK = 0.10f
        const val WIDE_BACK = 0.60f
        const val CLOSE_FACTOR = 0.6f
        const val HINT_AFTER = 30
    }

    private val covered = BooleanArray(SEGMENTS)
    private val stepSize: Float = min(MAX_STEP, path.length / (SEGMENTS * 2f))

    var started: Boolean = false
        private set
    var maxReach: Float = 0f
        private set
    var ignoredRun: Int = 0
        private set
    var inGesture: Boolean = false
        private set

    private var gestures = 0
    private var gestureHasProgress = false
    private var lastRaw: Pt? = null
    private var lastSample: Pt? = null
    private var prevS: Float? = null
    private var forward = 0f
    private var backward = 0f
    private var drawn = 0f
    private var accepted = 0
    private var close = 0

    fun isCovered(index: Int): Boolean = covered[index]

    val coveredFraction: Float
        get() = covered.count { it } / SEGMENTS.toFloat()

    /** Arco hasta el primer segmento sin cubrir: donde se muestra el punto de continuacion. */
    val contiguous: Float
        get() {
            val i = covered.indexOfFirst { !it }
            return if (i < 0) 1f else i / SEGMENTS.toFloat()
        }

    val needsHint: Boolean
        get() = ignoredRun >= HINT_AFTER

    val completed: Boolean
        get() = started && coveredFraction >= difficulty.coverage && maxReach >= difficulty.completeAt

    fun down(p: Pt) {
        inGesture = true
        gestureHasProgress = false
        lastSample = null
        prevS = null
        sample(p)
        lastRaw = p
    }

    fun move(p: Pt) {
        if (!inGesture) return
        val a = lastRaw
        if (a == null) {
            sample(p)
            lastRaw = p
            return
        }
        // Densifica: un dedo rapido no deja huecos en la evaluacion.
        val steps = max(1, ceil(dist(a, p) / stepSize).toInt())
        for (k in 1..steps) sample(lerp(a, p, k / steps.toFloat()))
        lastRaw = p
    }

    fun up() {
        inGesture = false
        lastRaw = null
        lastSample = null
        prevS = null
    }

    private fun sample(p: Pt) {
        if (completed) return
        val d = difficulty
        val c = contiguous

        if (!started) {
            if (dist(p, path.points.first()) > d.startRadius) {
                ignoredRun++
                return
            }
            started = true
        }

        lastSample?.let { drawn += dist(it, p) }
        lastSample = p

        val hi = min(1f, c + d.maxJump)
        val wide = path.project(p, max(0f, c - WIDE_BACK), hi)
        if (wide.dist > d.tolerance) {
            ignoredRun++
            prevS = null
            return
        }

        prevS?.let { ps ->
            val delta = wide.s - ps
            if (delta >= 0f) forward += delta else backward -= delta
        }
        prevS = wide.s

        if (wide.s >= c - BACK_SLACK) {
            accepted++
            if (wide.dist <= d.tolerance * CLOSE_FACTOR) close++
            val seg = min(SEGMENTS - 1, (wide.s * SEGMENTS).toInt())
            if (!covered[seg]) {
                covered[seg] = true
                ignoredRun = 0
            }
            if (wide.s > maxReach) maxReach = wide.s
            if (!gestureHasProgress) {
                gestureHasProgress = true
                gestures++
            }
        } else {
            ignoredRun++
        }
    }

    fun result(): StrokeResult {
        val d = difficulty
        val total = forward + backward
        val direction = if (total <= 0f) 1f else forward / total
        val ideal = maxReach * path.length
        val efficiency = if (drawn <= 0f) 0f else min(1f, ideal / drawn)
        val closeRatio = if (accepted == 0) 0f else close / accepted.toFloat()
        val done = completed
        val mastered = done &&
            coveredFraction >= d.masteryCoverage &&
            direction >= d.minDirection &&
            efficiency >= d.minEfficiency &&
            closeRatio >= d.minClose &&
            gestures <= d.maxGestures
        return StrokeResult(done, mastered, coveredFraction, direction, efficiency, closeRatio, gestures)
    }
}
