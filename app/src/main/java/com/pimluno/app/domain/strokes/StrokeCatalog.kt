package com.pimluno.app.domain.strokes

import androidx.annotation.StringRes
import com.pimluno.app.R

data class StrokeExercise(
    val id: String,
    @StringRes val titleRes: Int,
    val strokes: List<GuidePath>,
)

/** Ejercicios de pre-escritura, de movimientos simples a combinados. */
object StrokeCatalog {
    val all: List<StrokeExercise> = listOf(
        StrokeExercise("vertical", R.string.ex_vertical, Shapes.vertical()),
        StrokeExercise("horizontal", R.string.ex_horizontal, Shapes.horizontal()),
        StrokeExercise("slope_right", R.string.ex_slope_right, Shapes.slopeRight()),
        StrokeExercise("slope_left", R.string.ex_slope_left, Shapes.slopeLeft()),
        StrokeExercise("circle", R.string.ex_circle, Shapes.circle()),
        StrokeExercise("cross", R.string.ex_cross, Shapes.cross()),
        StrokeExercise("zigzag", R.string.ex_zigzag, Shapes.zigzag()),
        StrokeExercise("wave", R.string.ex_wave, Shapes.wave()),
    )

    fun find(id: String?): StrokeExercise? = all.firstOrNull { it.id == id }
}
