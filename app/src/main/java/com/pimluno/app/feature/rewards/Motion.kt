package com.pimluno.app.feature.rewards

import android.content.Context
import android.provider.Settings
import androidx.annotation.StringRes
import com.pimluno.app.R
import com.pimluno.app.domain.rewards.World

/** Respeta el ajuste del sistema "quitar animaciones" (accesibilidad / sensibilidad al movimiento). */
fun animationsEnabled(context: Context): Boolean = try {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
} catch (e: Exception) {
    true
}

@StringRes
fun World.nameRes(): Int = when (id) {
    "garden" -> R.string.world_garden
    "forest" -> R.string.world_forest
    "space" -> R.string.world_space
    else -> R.string.world_ocean
}

@StringRes
fun accessoryNameRes(id: String): Int = when (id) {
    "hat" -> R.string.acc_hat
    "antenna" -> R.string.acc_antenna
    "goggles" -> R.string.acc_goggles
    else -> R.string.acc_none
}
