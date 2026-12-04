package com.pimluno.app.domain.strokes

/** Mensajes de la sesion: todos positivos o neutros. No existe un estado de "error". */
enum class Feedback {
    START, PROGRESS, ALMOST, CONTINUE, HINT, STROKE_DONE, DONE_MASTERED, DONE_COMPLETED
}

data class SessionResult(val completed: Boolean, val mastered: Boolean)

/** Orquesta uno o varios trazos (p. ej. la cruz tiene dos) para un ejercicio. */
class TraceSession(val strokes: List<GuidePath>, val difficulty: Difficulty) {
    init {
        require(strokes.isNotEmpty()) { "Un ejercicio necesita al menos un trazo" }
    }

    private val trackers = strokes.map { StrokeTracker(it, difficulty) }
    private val results = mutableListOf<StrokeResult>()

    var index: Int = 0
        private set
    var finished: Boolean = false
        private set
    var feedback: Feedback = Feedback.START
        private set
    var outcome: SessionResult? = null
        private set

    val tracker: StrokeTracker
        get() = trackers[index]

    fun down(p: Pt) {
        if (finished) return
        tracker.down(p)
        afterInput()
    }

    fun move(p: Pt) {
        if (finished) return
        val t = tracker
        if (!t.inGesture) return
        t.move(p)
        afterInput()
    }

    fun up() {
        if (finished) return
        val t = tracker
        t.up()
        if (t.started && !t.completed && feedback != Feedback.HINT) feedback = Feedback.CONTINUE
    }

    private fun afterInput() {
        val t = tracker
        if (t.completed) {
            results.add(t.result())
            if (index < trackers.lastIndex) {
                index++
                feedback = Feedback.STROKE_DONE
            } else {
                finished = true
                val mastered = results.all { it.mastered }
                outcome = SessionResult(completed = true, mastered = mastered)
                feedback = if (mastered) Feedback.DONE_MASTERED else Feedback.DONE_COMPLETED
            }
            return
        }
        feedback = when {
            t.needsHint -> Feedback.HINT
            !t.started -> Feedback.START
            t.maxReach >= 0.8f -> Feedback.ALMOST
            else -> Feedback.PROGRESS
        }
    }
}
