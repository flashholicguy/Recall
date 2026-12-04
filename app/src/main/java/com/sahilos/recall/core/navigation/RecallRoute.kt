package com.sahilos.recall.core.navigation
sealed class RecallRoute(val route: String, val label: String) {
    data object Home : RecallRoute("home", "Home")
    data object Tasks : RecallRoute("tasks", "Tasks")
    data object Brain : RecallRoute("brain", "Brain")
    data object Backup : RecallRoute("backup", "Backup")
}
