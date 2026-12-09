package com.example.higherlower

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Button
import com.example.higherlower.model.Constants
import com.example.higherlower.controller.GameActivity
import com.example.higherlower.controller.LeaderboardActivity
import com.example.higherlower.controller.SettingsActivity

class MainActivity : AppCompatActivity() {
    // home screen buttons
    private lateinit var classicButton: Button
    private lateinit var timedButton: Button
    private lateinit var leaderboardButton: Button
    private lateinit var settingsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // instantiate buttons from activity_main
        classicButton = findViewById(R.id.classicButton)
        timedButton = findViewById(R.id.timedButton)
        leaderboardButton = findViewById(R.id.leaderboardButton)
        settingsButton = findViewById(R.id.settingsButton)

        // classic Mode
        classicButton.setOnClickListener {
            startGameMode(Constants.CLASSIC)
        }

        // timed Mode
        timedButton.setOnClickListener {
            startGameMode(Constants.TIMED)
        }

        // open leaderboard
        leaderboardButton.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
        }

        // open settings
        settingsButton.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    // start the selected game mode
    private fun startGameMode(gameMode : String) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra(Constants.GAME_MODE, mode)
        startActivity(intent)
    }
}