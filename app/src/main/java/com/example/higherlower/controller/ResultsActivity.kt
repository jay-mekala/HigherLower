package com.example.higherlower.controller

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.higherlower.R
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.higherlower.model.Constants
import android.content.Intent

class ResultsActivity : AppCompatActivity() {
    private lateinit var modeText: TextView
    private lateinit var finalScoreText: TextView
    private lateinit var correctGuessesText: TextView
    private lateinit var longestStreakText: TextView
    private lateinit var uploadStatusText: TextView

    private lateinit var playAgainButton: Button
    private lateinit var leaderboardButton: Button
    private lateinit var shareButton: Button
    private lateinit var homeButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_results)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // instantiate buttons from activity_results
        modeText = findViewById(R.id.modeText)
        finalScoreText = findViewById(R.id.finalScoreText)
        correctGuessesText = findViewById(R.id.correctGuessesText)
        longestStreakText = findViewById(R.id.longestStreakText)
        uploadStatusText = findViewById(R.id.uploadStatusText)

        // instantiate buttons
        playAgainButton = findViewById(R.id.playAgainButton)
        leaderboardButton = findViewById(R.id.leaderboardButton)
        shareButton = findViewById(R.id.shareButton)
        homeButton = findViewById(R.id.homeButton)

        // get results from the game
        val score = intent.getIntExtra(Constants.SCORE, 0)
        val correctGuesses = intent.getIntExtra(Constants.CORRECT_GUESSES, 0)
        val longestStreak = intent.getIntExtra(Constants.LONGEST_STREAK, 0)
        val gameMode = intent.getStringExtra(Constants.GAME_MODE) ?: Constants.CLASSIC

        // show game results
        finalScoreText.text = score.toString()
        correctGuessesText.text = correctGuesses.toString()
        longestStreakText.text = longestStreak.toString()

        if (gameMode == Constants.TIMED) {
            modeText.text = "Timed Mode"
        } else {
            modeText.text = "Classic Mode"
        }

        // firebase upload status
        if (intent.hasExtra(Constants.UPLOAD_SUCCESS)) {
            val uploadSuccess = intent.getBooleanExtra(Constants.UPLOAD_SUCCESS, false)

            if (uploadSuccess) {
                uploadStatusText.text = "Score uploaded successfully!"
            } else {
                uploadStatusText.text = "Could not upload score."
            }
        } else {
            uploadStatusText.text = "Score upload unavailable"
        }

        // for starting a new game in the same mode
        playAgainButton.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra(Constants.GAME_MODE, gameMode)
            startActivity(intent)
            finish()
        }

        // open leaderboard
        leaderboardButton.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
            finish()
        }

        // share score
        shareButton.setOnClickListener {
            val message = "I scored $score points in HighLow " +
                    "with a streak of $longestStreak! " +
                    "Can you beat my score?"

            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, message)
            startActivity(Intent.createChooser(intent, "Share your score"))
        }

        // go to main menu
        homeButton.setOnClickListener {
            finish()
        }
    }
}