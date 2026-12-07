package com.example.higherlower.model

data class GameResult(
    // identifier for each completed game
    val gameId: String = "",
    // username
    val playerName: String = "",
    // final score
    val score: Int = 0,
    // total num of correct guesses
    val correctGuesses: Int = 0,
    // longest sequence of correct guesses
    val longestStreak: Int = 0,
    // classic or timed
    val gameMode: String = "classic",
    // countdown duration or 0 for classic
    val timeLimit: Int = 0,
    // when the game was completed
    val timestamp: Long = 0L
)
