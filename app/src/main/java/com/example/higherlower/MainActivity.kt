package com.example.higherlower

import android.R.attr.mode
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
import com.example.higherlower.controller.ResultsActivity
import android.widget.LinearLayout
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {
    // home screen buttons
    private lateinit var classicButton: Button
    private lateinit var timedButton: Button
    private lateinit var leaderboardButton: Button
    private lateinit var settingsButton: Button

    // ad
    private lateinit var adView: AdView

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

        // ad logic
        // initialize google mobile ad SDK
        MobileAds.initialize(this) {}

        // create AdView
        adView = AdView(this)

        // set banner size
        var adSize: AdSize = AdSize.BANNER
        adView.setAdSize(adSize)

        // Set the test ad unit ID
        var adUnitId: String = "ca-app-pub-3940256099942544/6300978111"
        adView.adUnitId = adUnitId

        // create ad request
        var builder: AdRequest.Builder = AdRequest.Builder()
        var request: AdRequest = builder.build()

        // add AdView to layout
        var adLayout: LinearLayout = findViewById<LinearLayout>(R.id.ad_view)
        adLayout.addView(adView)

        // request ad from Google
        adView.loadAd(request)
    }

    // ad view lifecycle
    override fun onResume() {
        super.onResume()
        adView.resume()
    }

    override fun onPause() {
        adView.pause()
        super.onPause()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }

    // start the selected game mode
    private fun startGameMode(gameMode : String) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra(Constants.GAME_MODE, gameMode)
        startActivity(intent)
    }
}