package com.pimluno.app.domain

import androidx.annotation.StringRes
import com.pimluno.app.R

data class LearningActivity(
    val id: String,
    @StringRes val titleRes: Int,
    val glyph: String,
    val color: Long,
)

/** Catalogo de actividades. Las fases futuras anaden entradas aqui. */
object ActivityCatalog {
    val all: List<LearningActivity> = listOf(
        LearningActivity("strokes", R.string.act_strokes, "| ○ ~", 0xFF3B6FD4),
        LearningActivity("letters", R.string.act_letters, "ABC", 0xFF6C4BD1),
        LearningActivity("numbers", R.string.act_numbers, "123", 0xFF2F8F83),
        LearningActivity("caterpillar", R.string.act_caterpillar, "o-o-o", 0xFF4C9A2A),
        LearningActivity("rocket", R.string.act_rocket, "A ↑", 0xFF2B3A8C),
        LearningActivity("pim", R.string.act_pim, "★", 0xFFC98A00),
        LearningActivity("colors", R.string.act_colors, "●●●", 0xFFD94A5A),
        LearningActivity("shapes", R.string.act_shapes, "▲■●", 0xFFC9702B),
    )
}
