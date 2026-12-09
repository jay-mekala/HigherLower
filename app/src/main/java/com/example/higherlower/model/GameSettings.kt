package com.example.higherlower.model

// the player's saved preferences (owned by Person 3)
// these defaults are used the first time the app runs, before anything is saved
data class GameSettings(
    // username shown on the leaderboard
    val playerName: String = "Player",
    // "classic" or "timed", which mode the main menu selects by default
    val preferredMode: String = "classic",
    // seconds per guess in Timed Mode (3 to 15)
    val timeLimit: Int = 10
)
