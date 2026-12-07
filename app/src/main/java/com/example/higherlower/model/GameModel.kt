package com.example.higherlower.model

import java.util.UUID

class GameModel {

    // curr random number
    private var currentNumber = (1..100).random()
    // curr score
    private var score = 0
    // set the lives to 3
    private var lives = 3
    // num correct guess
    private var correctGuesses = 0
    // correct guesses in a row
    private var currentStreak = 0
    // longest streak of correct guesses
    private var longestStreak = 0

    // diff game mode
    private var gameMode = "classic"
    private var timeLimit = 0

    private var gameId = UUID.randomUUID().toString()
    private var completedResult: GameResult? = null

    // getters
    fun getCurrentNumber(): Int {
        return currentNumber
    }

    fun getScore(): Int {
        return score
    }

    fun getLives(): Int {
        return lives
    }

    fun getCorrectGuesses(): Int {
        return correctGuesses
    }

    fun getCurrentStreak(): Int {
        return currentStreak
    }

    fun getLongestStreak(): Int {
        return longestStreak
    }

    fun getGameMode(): String {
        return gameMode
    }

    fun getTimeLimit(): Int {
        return timeLimit
    }

    // generate new num different from curr num
    private fun generateNextNumber(): Int {
        var nextNumber = (1..100).random()

        while (nextNumber == currentNumber) {
            nextNumber = (1..100).random()
        }

        return nextNumber
    }

    // check players guess
    fun makeGuess(higher: Boolean): Boolean {

        // only continue if player has lives
        if (isGameOver()) {
            return false
        }

        val nextNumber = generateNextNumber()

        val correct = if (higher) {
            nextNumber > currentNumber
        } else {
            nextNumber < currentNumber
        }

        // increase score, correct guesses, and streak
        if (correct) {
            score += 100
            correctGuesses++
            currentStreak++

            // check if longest streak is updated
            if (currentStreak > longestStreak) {
                longestStreak = currentStreak
            }
            // incorrect guess
        } else {
            lives--
            currentStreak = 0
        }

        currentNumber = nextNumber
        return correct
    }

    // check if player lost all lives (game over)
    fun isGameOver(): Boolean {
        return lives == 0
    }

    // reset all vars for a new game
    fun resetGame() {
        currentNumber = (1..100).random()
        score = 0
        lives = 3
        correctGuesses = 0
        currentStreak = 0
        longestStreak = 0
        gameId = UUID.randomUUID().toString()
        completedResult = null
    }

    // start a new game with the selected of the two modes
    fun startGame(mode: String, seconds: Int = 10) {
        resetGame()

        gameMode = mode

        if (mode == "timed") {
            timeLimit = seconds
        } else {
            timeLimit = 0
        }
    }

    // when player runs out of time
    fun handleTimeout() {
        if (isGameOver() || gameMode != "timed") {
            return
        }

        lives--
        currentStreak = 0
        currentNumber = generateNextNumber()
    }

    // return results of a completed game
    fun getGameResult(playerName: String = "Player"): GameResult {
        // check if game is completed
        check(isGameOver())

        if (completedResult == null) {
            completedResult = GameResult(
                gameId = gameId,
                playerName = playerName,
                score = score,
                correctGuesses = correctGuesses,
                longestStreak = longestStreak,
                gameMode = gameMode,
                timeLimit = timeLimit,
                timestamp = System.currentTimeMillis()
            )
        }

        return completedResult!!
    }
}