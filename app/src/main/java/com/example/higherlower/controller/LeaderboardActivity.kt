package com.example.higherlower.controller

import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.higherlower.R
import com.example.higherlower.model.FirebaseModel
import com.example.higherlower.model.GameResult

class LeaderboardActivity : AppCompatActivity() {
    private lateinit var firebaseModel: FirebaseModel

    private lateinit var modeText: TextView
    private lateinit var statusText: TextView
    private lateinit var classicButton: Button
    private lateinit var timedButton: Button
    private lateinit var lowerTimeButton: Button
    private lateinit var higherTimeButton: Button
    private lateinit var homeButton: Button
    private lateinit var grid: GridLayout
    // 11 rows x 4 columns: a header row, then one row per player
    private lateinit var cells: Array<Array<TextView>>

    // which leaderboard is showing
    private var gameMode: String = "classic"
    private var timeLimit: Int = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_leaderboard)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        modeText = findViewById(R.id.modeText)
        statusText = findViewById(R.id.statusText)
        classicButton = findViewById(R.id.classicButton)
        timedButton = findViewById(R.id.timedButton)
        lowerTimeButton = findViewById(R.id.lowerTimeButton)
        higherTimeButton = findViewById(R.id.higherTimeButton)
        homeButton = findViewById(R.id.homeButton)
        grid = findViewById(R.id.leaderboardGrid)

        // create the TextViews and add them to the grid, row by row
        cells = Array<Array<TextView>>(11, { i -> Array<TextView>(4, { j -> TextView(this) }) })
        for (i in 0..10) {
            for (j in 0..3) {
                cells[i][j].textSize = 18f
                grid.addView(cells[i][j])
            }
        }
        cells[0][0].text = "#"
        cells[0][1].text = "Player"
        cells[0][2].text = "Score"
        cells[0][3].text = "Streak"

        classicButton.setOnClickListener {
            gameMode = "classic"
            updateView()
        }

        timedButton.setOnClickListener {
            gameMode = "timed"
            updateView()
        }

        // time limits go from 3 to 15 seconds
        lowerTimeButton.setOnClickListener {
            if (timeLimit > 3) {
                timeLimit--
                updateView()
            }
        }

        higherTimeButton.setOnClickListener {
            if (timeLimit < 15) {
                timeLimit++
                updateView()
            }
        }

        // go back to the main menu
        homeButton.setOnClickListener {
            finish()
        }

        firebaseModel = FirebaseModel()
        firebaseModel.listenForResults(this)
        updateView()
    }

    // redraw the screen using the model's current leaderboard
    // called by the buttons, and by FirebaseModel whenever the data changes
    fun updateView() {
        // the - and + buttons only matter in timed mode
        if (gameMode == "classic") {
            modeText.text = "Classic"
            lowerTimeButton.isEnabled = false
            higherTimeButton.isEnabled = false
        } else {
            modeText.text = "Timed: " + timeLimit + "s"
            lowerTimeButton.isEnabled = true
            higherTimeButton.isEnabled = true
        }

        // classic games are saved with a time limit of 0
        var limit: Int = 0
        if (gameMode == "timed") {
            limit = timeLimit
        }
        var results: Array<GameResult> = firebaseModel.getLeaderboard(gameMode, limit)

        if (!firebaseModel.isLoaded()) {
            statusText.text = "Loading..."
        } else if (results.size == 0) {
            statusText.text = "No games yet"
        } else {
            statusText.text = ""
        }

        // fill rows 1 to 10, and blank out rows with no game
        for (i in 0..9) {
            if (i < results.size) {
                cells[i + 1][0].text = "" + (i + 1)
                cells[i + 1][1].text = results[i].playerName
                cells[i + 1][2].text = "" + results[i].score
                cells[i + 1][3].text = "" + results[i].longestStreak
            } else {
                for (j in 0..3) {
                    cells[i + 1][j].text = ""
                }
            }
        }
    }

    // called by FirebaseModel if reading fails
    fun showError(message: String) {
        statusText.text = "Could not load leaderboard: " + message
    }
}