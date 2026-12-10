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
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.higherlower.model.GameSettings
import com.example.higherlower.model.SettingsModel
import com.example.higherlower.util.VoiceRecognitionHelper

class GameActivity : AppCompatActivity() {

    private val model = GameModel()
    private var firebaseModel: FirebaseModel = FirebaseModel()

    // saved settings (username + time limit) and voice helper
    private lateinit var settings: GameSettings
    private var voiceHelper: VoiceRecognitionHelper? = null

    // if they allow it, start listening; if not, explain why voice won't work.
    private val micPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startVoiceListening()
            } else {
                feedbackText.text = "Microphone permission is needed to guess with your voice"
            }
        }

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

        // get the selected game mode
        val mode = intent.getStringExtra(Constants.GAME_MODE) ?: Constants.CLASSIC

        // use saved time limit
        settings = SettingsModel(this).loadSettings()
        model.startGame(mode, settings.timeLimit)

        // set up timed mode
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

        // voice guesses are only offered in classic mode
        if (model.getGameMode() == "timed") {
            voiceButton.visibility = View.GONE
        } else {
            voiceHelper = VoiceRecognitionHelper(
                this,
                { higher ->
                    // ignore late voice results once the game is over
                    if (!model.isGameOver()) {
                        // same function the Higher/Lower buttons use, so scoring stays in GameModel
                        handleGuess(higher)
                    }
                },
                { message ->
                    feedbackText.text = message
                }
            )

            voiceButton.setOnClickListener {
                onVoiceButtonPressed()
            }
        }
    }

    // mic button pressed, check permission first, then listen
    private fun onVoiceButtonPressed() {
        if (model.isGameOver()) {
            return
        }

        val permission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
        if (permission == PackageManager.PERMISSION_GRANTED) {
            startVoiceListening()
        } else {
            // shows the system "Allow microphone?" dialog, the answer goes to micPermissionLauncher
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // start listening for "higher" or "lower"
    private fun startVoiceListening() {
        feedbackText.text = "Listening, say 'higher' or 'lower'"
        voiceHelper?.startListening()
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

        feedbackText.text = "Game Over. Score: ${model.getScore()}"

        higherButton.isEnabled = false
        lowerButton.isEnabled = false
        voiceButton.isEnabled = false

        // save the result under the player's saved username
        val result = model.getGameResult(settings.playerName)
        Log.d("GameResult", result.toString())

        firebaseModel.saveGameResult(result)

        // send results to ResultsActivity
        val intent = Intent(this, ResultsActivity::class.java)

        // passing persistent data like score, longest streak, etc. to results screen to use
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
        // release the speech recognizer
        voiceHelper?.destroy()
        super.onDestroy()
    }
}