package com.cricketzone.performance.util

object Role {
    const val ADMIN = "head_admin"
    const val CONTRIBUTOR = "contributor"
    const val VIEWER = "viewer"
}

object Col {
    const val USERS = "users"
    const val PLAYERS = "players"
    const val GROUNDS = "grounds"
    const val PERF = "performances"
    const val NOTIFICATIONS = "notifications"
}

object AppData {
    val COUNTRIES = listOf(
        "India", "Bangladesh", "Sri Lanka", "Afghanistan", "Pakistan",
        "Australia", "New Zealand", "South Africa", "England", "West Indies"
    )
    
    val BATTING_STYLES = listOf("Right-hand bat", "Left-hand bat")
    val BOWLING_STYLES = listOf(
        "Right-arm fast", "Left-arm fast", "Right-arm fast-medium", 
        "Left-arm fast-medium", "Right-arm off-break", "Right-arm leg-break", 
        "Left-arm spin", "Wicket-keeper"
    )
    val PITCH_TYPES = listOf("Batting Paradise", "Helps Spinners", "Seam Friendly", "Balanced")
    val MATCH_FORMATS = listOf("Test", "ODI", "T20")
}
