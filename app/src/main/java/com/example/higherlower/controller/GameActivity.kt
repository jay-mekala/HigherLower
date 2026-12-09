package com.example.higherlower.controller

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.higherlower.R
import com.example.higherlower.model.GameModel
import android.os.CountDownTimer
import android.view.View
import android.util.Log
import com.example.higherlower.model.FirebaseModel
import com.example.higherlower.model.Constants

class GameActivity : AppCompatActivity() {

    private val model = GameModel()
    private var firebaseModel: FirebaseModel = FirebaseModel()

    private lateinit var numberText: TextView
    private lateinit var scoreText: TextView
    private lateinit var livesText: TextView
    private lateinit var streakText: TextView
    private lateinit var bestStreakText: TextView
    private lateinit var feedbackText: TextView

    private lateinit var higherButton: Button
    private lateinit var lowerButton: Button
    private lateinit var voiceButton: Button

    private lateinit var livesProgressBar: ProgressBar

    private lateinit var modeText: TextView
    private lateinit var timerText: TextView
    private lateinit var timerProgressBar: ProgressBar
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        // variables for xml connection
        numberText = findViewById(R.id.numberText)
        scoreText = findViewById(R.id.scoreText)
        livesText = findViewById(R.id.livesText)
        streakText = findViewById(R.id.streakText)
        bestStreakText = findViewById(R.id.bestStreakText)
        feedbackText = findViewById(R.id.feedbackText)

        higherButton = findViewById(R.id.higherButton)
        lowerButton = findViewById(R.id.lowerButton)
        voiceButton = findViewById(R.id.voiceButton)

        livesProgressBar = findViewById(R.id.livesProgressBar)
        modeText = findViewById(R.id.modeText)
        timerText = findViewById(R.id.timerText)
        timerProgressBar = findViewById(R.id.timerProgressBar)

        // Get the selected game mode
        val mode = intent.getStringExtra("GAME_MODE") ?: "classic"

        model.startGame(mode, 10)

        // Set up timed mode
        if (model.getGameMode() == "timed") {
            modeText.text = "Timed Mode"
            timerText.visibility = View.VISIBLE
            timerProgressBar.visibility = View.VISIBLE
            startTimer()
        } else {
            modeText.text = "Classic Mode"
        }

        // show initial game values
        updateView()

        // for handling button clicks
        higherButton.setOnClickListener {
            handleGuess(true)
        }

        lowerButton.setOnClickListener {
            handleGuess(false)
        }

        // voice recognition will be connected by another person
        voiceButton.isEnabled = false
    }

    // start new countdown for each guess
    private fun startTimer() {
        timer?.cancel()

        val seconds = model.getTimeLimit()

        timerProgressBar.max = seconds
        timerProgressBar.progress = seconds
        timerText.text = "Time: ${seconds}s"

        timer = object : CountDownTimer(seconds * 1000L, 1000L) {

            override fun onTick(millisUntilFinished: Long) {
                val timeLeft = ((millisUntilFinished + 999) / 1000).toInt()

                timerText.text = "Time: ${timeLeft}s"
                timerProgressBar.progress = timeLeft
            }

            override fun onFinish() {
                timerText.text = "Time: 0s"
                timerProgressBar.progress = 0

                model.handleTimeout()

                feedbackText.text = "Time's up! You suck and lost a life."

                updateView()

                if (model.isGameOver()) {
                    endGame()
                } else {
                    startTimer()
                }
            }
        }

        timer?.start()
    }

    // handle the players guess
    private fun handleGuess(higher: Boolean) {

        if (model.isGameOver()) {
            return
        }

        timer?.cancel()

        val correct = model.makeGuess(higher)

        if (correct) {
            feedbackText.text = "Correct! +100 points"
        } else {
            feedbackText.text = "WRONG! You lost a life."
        }

        updateView()

        if (model.isGameOver()) {
            endGame()
        } else if (model.getGameMode() == "timed") {
            startTimer()
        }
    }

    // display curr values from the model
    private fun updateView() {
        numberText.text = model.getCurrentNumber().toString()
        scoreText.text = "Score: ${model.getScore()}"
        livesText.text = "Lives: ${model.getLives()}"
        streakText.text = "Streak: ${model.getCurrentStreak()}"
        bestStreakText.text = "Best: ${model.getLongestStreak()}"

        livesProgressBar.progress = model.getLives()
    }

    // disable guessing when game ends
    private fun endGame() {
        timer?.cancel()

        feedbackText.text = "Game Over. Your Final Score is: ${model.getScore()}"

        higherButton.isEnabled = false
        lowerButton.isEnabled = false
        voiceButton.isEnabled = false

        val result = model.getGameResult()
        Log.d("GameResult", result.toString())

        firebaseModel.saveGameResult(result)

        // send results to ResultsActivity
        val intent = Intent(this, ResultsActivity::class.java)

        intent.putExtra(Constants.SCORE, result.score)
        intent.putExtra(Constants.CORRECT_GUESSES, result.correctGuesses)
        intent.putExtra(Constants.LONGEST_STREAK, result.longestStreak)
        intent.putExtra(Constants.GAME_MODE, result.gameMode)

        startActivity(intent)
        finish()
    }

    // cleanup timer when gameplay activity destroyed
    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}