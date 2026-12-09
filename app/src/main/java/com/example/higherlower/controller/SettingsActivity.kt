package com.example.higherlower.controller

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.higherlower.R
import com.example.higherlower.model.GameSettings
import com.example.higherlower.model.SettingsModel

// Controller for the settings screen (Person 3).
// Reads and writes settings only through SettingsModel, never SharedPreferences directly.
class SettingsActivity : AppCompatActivity() {

    private lateinit var settingsModel: SettingsModel

    private lateinit var usernameEditText: EditText
    private lateinit var modeRadioGroup: RadioGroup
    private lateinit var classicRadioButton: RadioButton
    private lateinit var timedRadioButton: RadioButton
    private lateinit var timeLimitText: TextView
    private lateinit var timeLimitSeekBar: SeekBar
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        settingsModel = SettingsModel(this)

        usernameEditText = findViewById(R.id.usernameEditText)
        modeRadioGroup = findViewById(R.id.modeRadioGroup)
        classicRadioButton = findViewById(R.id.classicRadioButton)
        timedRadioButton = findViewById(R.id.timedRadioButton)
        timeLimitText = findViewById(R.id.timeLimitText)
        timeLimitSeekBar = findViewById(R.id.timeLimitSeekBar)
        backButton = findViewById(R.id.backButton)

        // fill the views with the saved settings
        // (this happens BEFORE the listeners are attached, so filling the views doesn't trigger a save)
        val settings = settingsModel.loadSettings()

        usernameEditText.setText(settings.playerName)

        // TODO: switch to Constants.TIMED once Person 4 adds Constants.kt
        if (settings.preferredMode == "timed") {
            timedRadioButton.isChecked = true
        } else {
            classicRadioButton.isChecked = true
        }

        // the SeekBar goes from 0 to 12, so subtract the minimum (3) to get its position
        timeLimitSeekBar.progress = settings.timeLimit - SettingsModel.MIN_TIME_LIMIT
        updateTimeLimitLabel(settings.timeLimit)

        // SeekBar listener: update the label and save the new time limit every time it moves
        timeLimitSeekBar.setOnSeekBarChangeListener(TimeLimitListener())

        // save the preferred mode as soon as a radio button is chosen
        modeRadioGroup.setOnCheckedChangeListener { _, _ ->
            saveSettingsFromViews()
        }

        // save (this also saves the username) and go back to the previous screen
        backButton.setOnClickListener {
            saveSettingsFromViews()
            finish()
        }
    }

    // also save when the user leaves the screen another way (system back, home button, etc.)
    override fun onPause() {
        super.onPause()
        saveSettingsFromViews()
    }

    // convert the SeekBar position (0 to 12) into seconds (3 to 15)
    private fun getSelectedTimeLimit(): Int {
        return timeLimitSeekBar.progress + SettingsModel.MIN_TIME_LIMIT
    }

    private fun updateTimeLimitLabel(seconds: Int) {
        timeLimitText.text = "Time limit: $seconds s"
    }

    // read what is currently shown on screen and save it through the Model
    private fun saveSettingsFromViews() {
        // TODO: switch to Constants.TIMED / Constants.CLASSIC once Person 4 adds Constants.kt
        var mode = "classic"
        if (timedRadioButton.isChecked) {
            mode = "timed"
        }

        val settings = GameSettings(
            usernameEditText.text.toString(),
            mode,
            getSelectedTimeLimit()
        )
        settingsModel.saveSettings(settings)
    }

    // event listener for the time limit SeekBar
    inner class TimeLimitListener : SeekBar.OnSeekBarChangeListener {

        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            val seconds = progress + SettingsModel.MIN_TIME_LIMIT
            updateTimeLimitLabel(seconds)
            saveSettingsFromViews()
        }

        override fun onStartTrackingTouch(seekBar: SeekBar?) {
            // not needed
        }

        override fun onStopTrackingTouch(seekBar: SeekBar?) {
            // not needed
        }
    }
}
