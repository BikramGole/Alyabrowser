package com.alya.browser

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.alya.browser.browser.BrowserAction
import com.alya.browser.browser.BrowserActionParser
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.ui.BrowserScreen
import com.alya.browser.ui.theme.AlyaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlyaTheme {
                AlyaBrowser(activity = this)
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun AlyaBrowser(activity: Activity) {
    val browser = remember(activity) { BrowserSessionHost(activity) }
    var voiceStatus by remember { mutableStateOf("Ready when you are") }
    var isListening by remember { mutableStateOf(false) }
    val onRecognizedSpeech by rememberUpdatedState<(String) -> Unit> { phrase ->
        isListening = false
        voiceStatus = "Heard: $phrase"
        when (val action = BrowserActionParser.parse(phrase)) {
            is BrowserAction.Back -> browser.activeTabId.let(browser::goBack)
            is BrowserAction.Forward -> browser.activeTabId.let(browser::goForward)
            is BrowserAction.Reload -> browser.activeTabId.let(browser::reload)
            is BrowserAction.NewTab -> browser.openTab()
            is BrowserAction.CloseTab -> browser.closeTab(browser.activeTabId)
            is BrowserAction.Navigate -> browser.navigate(browser.activeTabId, action.destination)
        }
    }
    val onRecognitionFailure by rememberUpdatedState<(String) -> Unit> { message ->
        isListening = false
        voiceStatus = message
    }
    val recognizer = remember(activity) {
        if (SpeechRecognizer.isRecognitionAvailable(activity)) {
            SpeechRecognizer.createSpeechRecognizer(activity)
        } else {
            null
        }
    }

    DisposableEffect(browser) {
        onDispose { browser.destroy() }
    }
    DisposableEffect(recognizer) {
        if (recognizer != null) {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    voiceStatus = "Listening… Speak now"
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    voiceStatus = "Processing speech…"
                }

                override fun onError(error: Int) {
                    onRecognitionFailure("Voice input ended. Tap the microphone to try again.")
                }

                override fun onResults(results: Bundle?) {
                    val phrase = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (phrase.isNullOrBlank()) onRecognitionFailure("No speech heard. Try again.")
                    else onRecognizedSpeech(phrase)
                }

                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
        onDispose { recognizer?.destroy() }
    }

    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) startRecognition(activity, recognizer, onRecognitionFailure) {
            isListening = true
            voiceStatus = "Starting voice input…"
        } else {
            voiceStatus = "Microphone permission is needed for voice input"
        }
    }

    val startVoice = {
        if (recognizer == null) {
            voiceStatus = "No speech recognition service is available on this device"
        } else if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            startRecognition(activity, recognizer, onRecognitionFailure) {
                isListening = true
                voiceStatus = "Starting voice input…"
            }
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    BackHandler(enabled = browser.activeTab?.canGoBack == true) {
        browser.activeTabId.let(browser::goBack)
    }

    BrowserScreen(
        browser = browser,
        voiceStatus = voiceStatus,
        isListening = isListening,
        onVoiceClick = {
            if (isListening) {
                recognizer?.cancel()
                isListening = false
                voiceStatus = "Voice input stopped"
            } else {
                startVoice()
            }
        },
        onSubmit = { input ->
            voiceStatus = "Ready when you are"
            when (val action = BrowserActionParser.parse(input)) {
                is BrowserAction.Back -> browser.activeTabId.let(browser::goBack)
                is BrowserAction.Forward -> browser.activeTabId.let(browser::goForward)
                is BrowserAction.Reload -> browser.activeTabId.let(browser::reload)
                is BrowserAction.NewTab -> browser.openTab()
                is BrowserAction.CloseTab -> browser.closeTab(browser.activeTabId)
                is BrowserAction.Navigate -> browser.navigate(browser.activeTabId, action.destination)
            }
        },
    )
}

private fun startRecognition(
    activity: Activity,
    recognizer: SpeechRecognizer?,
    onFailure: (String) -> Unit,
    onStarted: () -> Unit,
) {
    if (recognizer == null) {
        onFailure("No speech recognition service is available on this device")
        return
    }
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
    }
    runCatching {
        onStarted()
        recognizer.startListening(intent)
    }.onFailure {
        onFailure("Could not start voice input on this device")
    }
}
