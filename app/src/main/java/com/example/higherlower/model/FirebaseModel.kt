package com.example.higherlower.model

import com.google.firebase.database.*

class FirebaseModel {
    private var firebase: FirebaseDatabase = FirebaseDatabase.getInstance()

    // save one completed game under gameResults/<gameId>
    // the gameId is the key, so saving the same game twice overwrites it instead of making a duplicate
    fun saveGameResult(result: GameResult) {
        var reference: DatabaseReference = firebase.getReference("gameResults/" + result.gameId)
        reference.setValue(result)
    }
}