package com.fieldwise.app.data.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Wraps Android's on-device [SpeechRecognizer] and exposes recognized phrases
 * as a [Flow<String>].
 *
 * Uses [RecognizerIntent.EXTRA_PREFER_OFFLINE] = true so the app works in the
 * field without internet connectivity, consistent with FIELDWISE's offline positioning.
 *
 * Usage:
 * ```kotlin
 * val manager = VoiceInputManager(context)
 * manager.startListening()
 * manager.recognizedPhrases.collect { phrase ->
 *     if (VoiceTrigger.isConfirmation(phrase)) { ... }
 * }
 * // When done:
 * manager.release()
 * ```
 *
 * Call [release] from the ViewModel's [onCleared] to avoid memory leaks.
 */
class VoiceInputManager(private val context: Context) {

    private val _recognizedPhrases = Channel<String>(capacity = Channel.BUFFERED)

    /** Collect this flow to receive recognized speech phrases. */
    val recognizedPhrases: Flow<String> = _recognizedPhrases.receiveAsFlow()

    private var recognizer: SpeechRecognizer? = null

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
            // On error, silently stop — the user can tap the button manually
            // Common error codes: 6 = no match, 7 = no recognition service, 8 = server error
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            matches?.firstOrNull()?.let { phrase ->
                _recognizedPhrases.trySend(phrase)
            }
            // Re-start listening after receiving a result so it stays active
            startListening()
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            partial?.firstOrNull()?.let { phrase ->
                // Also fire on partial results for faster response
                if (VoiceTrigger.isConfirmation(phrase)) {
                    _recognizedPhrases.trySend(phrase)
                }
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    /**
     * Starts continuous listening. Safe to call multiple times — restarts if already active.
     * Requires [android.Manifest.permission.RECORD_AUDIO] to be granted.
     */
    fun startListening() {
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(listener)
            }
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer?.startListening(intent)
    }

    /** Stops listening and releases the recognizer. Call from ViewModel.onCleared(). */
    fun release() {
        recognizer?.destroy()
        recognizer = null
        _recognizedPhrases.close()
    }
}
