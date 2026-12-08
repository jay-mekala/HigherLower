package com.example.higherlower.model

import android.util.Log
import com.example.higherlower.controller.LeaderboardActivity
import com.google.firebase.database.*

class FirebaseModel {
    private var firebase: FirebaseDatabase = FirebaseDatabase.getInstance()
    // every game read from Firebase, rebuilt each time the data changes
    private var allResults: Array<GameResult> = Array<GameResult>(0, { i -> GameResult() })
    // the leaderboard screen to update when data arrives
    private lateinit var activity: LeaderboardActivity
    // false until the first read from Firebase finishes
    private var loaded: Boolean = false

    // save one completed game under gameResults/<gameId>
    // the gameId is the key, so saving the same game twice overwrites it instead of making a duplicate
    fun saveGameResult(result: GameResult) {
        var reference: DatabaseReference = firebase.getReference("gameResults/" + result.gameId)
        reference.setValue(result)
    }

    // start listening to all saved games and update the given screen when they change
    fun listenForResults(activity: LeaderboardActivity) {
        this.activity = activity
        var reference: DatabaseReference = firebase.getReference("gameResults")
        var listener: DataListener = DataListener()
        reference.addValueEventListener(listener)
    }

    fun isLoaded(): Boolean {
        return loaded
    }

    // the top 10 games for one mode and time limit, highest score first
    // classic games always have a time limit of 0
    fun getLeaderboard(gameMode: String, timeLimit: Int): Array<GameResult> {
        // keep only the games that match
        var matches: Array<GameResult> = Array<GameResult>(0, { i -> GameResult() })
        for (result in allResults) {
            if (result.gameMode == gameMode && result.timeLimit == timeLimit) {
                matches = Array<GameResult>(matches.size + 1, { i -> if (i < matches.size) matches[i] else result })
            }
        }

        // selection sort, highest score first
        for (i in 0..matches.size - 1) {
            var best: Int = i
            for (j in i + 1..matches.size - 1) {
                if (matches[j].score > matches[best].score) {
                    best = j
                }
            }
            var temp: GameResult = matches[i]
            matches[i] = matches[best]
            matches[best] = temp
        }

        // keep at most 10
        var count: Int = matches.size
        if (count > 10) {
            count = 10
        }
        var top: Array<GameResult> = Array<GameResult>(count, { i -> matches[i] })
        return top
    }

    // called once at the start, then again every time gameResults changes
    inner class DataListener : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            // rebuild the array of every game from scratch
            allResults = Array<GameResult>(0, { i -> GameResult() })
            for (game in snapshot.children) {
                var result: GameResult = GameResult(
                    game.child("gameId").value.toString(),
                    game.child("playerName").value.toString(),
                    game.child("score").value.toString().toInt(),
                    game.child("correctGuesses").value.toString().toInt(),
                    game.child("longestStreak").value.toString().toInt(),
                    game.child("gameMode").value.toString(),
                    game.child("timeLimit").value.toString().toInt(),
                    game.child("timestamp").value.toString().toLong()
                )
                allResults = Array<GameResult>(allResults.size + 1, { i -> if (i < allResults.size) allResults[i] else result })
            }

            loaded = true
            activity.updateView()
        }

        override fun onCancelled(error: DatabaseError) {
            Log.w("FirebaseModel", "error: " + error.message)
            activity.showError(error.message)
        }
    }
}