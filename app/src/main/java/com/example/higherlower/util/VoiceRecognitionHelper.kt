package com.example.higherlower.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

// Listens for the player saying "higher" or "lower" (Person 3).
// This class only turns speech into true/false. It has NO game logic:
// GameActivity decides what to do with the guess.
//
// onGuess(true)  = player said "higher"
// onGuess(false) = player said "lower"
// onError(message) = something went wrong, message is safe to show the player
class VoiceRecognitionHelper(
    private val context: Context,
    private val onGuess: (Boolean) -> Unit,
    private val onError: (String) -> Unit
) {

    private var recognizer: SpeechRecognizer? = null

    // true while we are waiting for the player to speak,
    // so pressing the mic button twice doesn't start two sessions
    private var listening = false

    // start listening for one word. The result comes back through onGuess or onError.
    // the caller must already have the RECORD_AUDIO permission.
    fun startListening() {
        if (listening) {
            return
        }

        // some devices/emulators have no speech recognition service installed
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition is not available on this device")
            return
        }

        // create the recognizer the first time only, then reuse it
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer?.setRecognitionListener(VoiceListener())
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        // "higher" and "lower" are English words, so ask for English results
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
        // ask for several guesses of what was said, in case the first one is wrong
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        intent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)

        listening = true
        recognizer?.startListening(intent)
    }

    // free the recognizer. Call this from the activity's onDestroy().
    fun destroy() {
        recognizer?.destroy()
        recognizer = null
        listening = false
    }

    // look through every possible transcription for "higher"/"high" or "lower"/"low"
    private fun handleResults(candidates: ArrayList<String>?) {
        if (candidates != null) {
            for (candidate in candidates) {
                // split into separate words so "allow" or "highlight" don't count
                val words = candidate.lowercase().split(" ")

                var saidHigher = false
                var saidLower = false
                for (word in words) {
                    // remove punctuation like "higher." or "low!"
                    val cleanWord = word.filter { it.isLetter() }
                    if (cleanWord == "higher" || cleanWord == "high") {
                        saidHigher = true
                    } else if (cleanWord == "lower" || cleanWord == "low") {
                        saidLower = true
                    }
                }

                // only accept a candidate if it clearly means one or the other
                if (saidHigher && !saidLower) {
                    onGuess(true)
                    return
                } else if (saidLower && !saidHigher) {
                    onGuess(false)
                    return
                }
            }
        }

        onError("Say 'higher' or 'lower'")
    }

    // turn SpeechRecognizer's error codes into messages a player can understand
    private fun getErrorMessage(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Say 'higher' or 'lower'"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard. Tap the mic and try again"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed for voice guesses"
            SpeechRecognizer.ERROR_AUDIO -> "Problem recording audio from the microphone"
            SpeechRecognizer.ERROR_NETWORK -> "Network error. Check your internet connection"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timed out. Try again"
            SpeechRecognizer.ERROR_SERVER -> "Speech service error. Try again"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognition is busy. Try again in a moment"
            SpeechRecognizer.ERROR_CLIENT -> "Speech recognition was interrupted. Try again"
            else -> "Voice recognition failed. Try again"
        }
    }

    // receives events from the SpeechRecognizer
    inner class VoiceListener : RecognitionListener {

        override fun onResults(results: Bundle?) {
            listening = false
            val candidates = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            handleResults(candidates)
        }

        override fun onError(error: Int) {
            listening = false
            // "this@VoiceRecognitionHelper" means the onError callback passed into the
            // constructor, not this onError(Int) function of the listener
            this@VoiceRecognitionHelper.onError(getErrorMessage(error))
        }

        // the rest are required by RecognitionListener but we don't need them
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
