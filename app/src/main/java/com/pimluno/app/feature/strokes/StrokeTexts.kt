package com.pimluno.app.feature.strokes

import androidx.annotation.StringRes
import com.pimluno.app.R
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.Feedback
import com.pimluno.app.domain.strokes.GestureKind

@StringRes
fun Feedback.textRes(): Int = when (this) {
    Feedback.START -> R.string.fb_start
    Feedback.PROGRESS -> R.string.fb_progress
    Feedback.ALMOST -> R.string.fb_almost
    Feedback.CONTINUE -> R.string.fb_continue
    Feedback.HINT -> R.string.fb_hint
    Feedback.STROKE_DONE -> R.string.fb_stroke_done
    Feedback.DONE_MASTERED -> R.string.fb_done_mastered
    Feedback.DONE_COMPLETED -> R.string.fb_done_completed
}

@StringRes
fun GestureKind.textRes(): Int = when (this) {
    GestureKind.DOT -> R.string.g_dot
    GestureKind.VERTICAL -> R.string.g_vertical
    GestureKind.HORIZONTAL -> R.string.g_horizontal
    GestureKind.DIAGONAL -> R.string.g_diagonal
    GestureKind.CIRCLE -> R.string.g_circle
    GestureKind.ZIGZAG -> R.string.g_zigzag
    GestureKind.WAVE -> R.string.g_wave
    GestureKind.CURVE -> R.string.g_curve
    GestureKind.SCRIBBLE -> R.string.g_scribble
    GestureKind.FREE -> R.string.g_free
}

@StringRes
fun Difficulty.labelRes(): Int = when (this) {
    Difficulty.EASY -> R.string.diff_easy
    Difficulty.MEDIUM -> R.string.diff_medium
    Difficulty.HARD -> R.string.diff_hard
}
