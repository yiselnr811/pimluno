package com.pimluno.app.core.navigation

object Routes {
    const val HOME = "home"
    const val ACTIVITIES = "activities"
    const val ACTIVITY = "activity/{id}"
    const val STROKES = "strokes"
    const val TRACE = "trace/{exerciseId}/{difficulty}"
    const val FREE = "free"

    fun activity(id: String) = "activity/$id"
    fun trace(exerciseId: String, difficulty: String) = "trace/$exerciseId/$difficulty"
}
