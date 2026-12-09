package com.example.higherlower.model

import android.content.Context
import android.content.SharedPreferences

// Model for the player's local settings.
// All reads and writes of SharedPreferences go through this class,
// so activities never touch SharedPreferences directly (MVC).
class SettingsModel(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(context.packageName + "_preferences", Context.MODE_PRIVATE)

    // read all three settings, falling back to the defaults if nothing is saved yet
    fun loadSettings(): GameSettings {
        val defaults = GameSettings()

        val name = prefs.getString(KEY_PLAYER_NAME, defaults.playerName) ?: defaults.playerName
        var mode = prefs.getString(KEY_PREFERRED_MODE, defaults.preferredMode) ?: defaults.preferredMode
        val seconds = prefs.getInt(KEY_TIME_LIMIT, defaults.timeLimit)

        // only "classic" and "timed" are valid modes
        if (mode != MODE_CLASSIC && mode != MODE_TIMED) {
            mode = MODE_CLASSIC
        }

        return GameSettings(name, mode, clampTimeLimit(seconds))
    }

    // save all three settings at once
    fun saveSettings(settings: GameSettings) {
        // don't save an empty username, use the default instead
        var name = settings.playerName.trim()
        if (name.isEmpty()) {
            name = GameSettings().playerName
        }

        var mode = settings.preferredMode
        if (mode != MODE_CLASSIC && mode != MODE_TIMED) {
            mode = MODE_CLASSIC
        }

        val editor = prefs.edit()
        editor.putString(KEY_PLAYER_NAME, name)
        editor.putString(KEY_PREFERRED_MODE, mode)
        editor.putInt(KEY_TIME_LIMIT, clampTimeLimit(settings.timeLimit))
        editor.commit()
    }

    // convenience getters (suggested in the project spec)
    fun getUsername(): String {
        return loadSettings().playerName
    }

    fun getPreferredMode(): String {
        return loadSettings().preferredMode
    }

    fun getTimeLimit(): Int {
        return loadSettings().timeLimit
    }

    // keep the time limit between 3 and 15 seconds
    private fun clampTimeLimit(seconds: Int): Int {
        if (seconds < MIN_TIME_LIMIT) {
            return MIN_TIME_LIMIT
        } else if (seconds > MAX_TIME_LIMIT) {
            return MAX_TIME_LIMIT
        }
        return seconds
    }

    companion object {
        // SharedPreferences key names
        private const val KEY_PLAYER_NAME = "player_name"
        private const val KEY_PREFERRED_MODE = "preferred_mode"
        private const val KEY_TIME_LIMIT = "time_limit"

        // TODO: switch to Constants.CLASSIC / Constants.TIMED once Person 4 adds Constants.kt
        private const val MODE_CLASSIC = "classic"
        private const val MODE_TIMED = "timed"

        // allowed time limit range, public so SettingsActivity can use it for the SeekBar
        const val MIN_TIME_LIMIT = 3
        const val MAX_TIME_LIMIT = 15
    }
}
