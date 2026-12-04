package com.pimluno.app.core.navigation

object Routes {
    const val HOME = "home"
    const val ACTIVITIES = "activities"
    const val ACTIVITY = "activity/{id}"
    fun activity(id: String) = "activity/$id"
}
