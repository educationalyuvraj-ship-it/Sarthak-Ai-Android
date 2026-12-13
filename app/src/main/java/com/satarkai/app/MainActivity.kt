package com.satarkai.app

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.satarkai.app.core.AppLanguage
import com.satarkai.app.core.AppTab
import com.satarkai.app.ui.*
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private val viewModel: SatarkViewModel by viewModels()
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tts = TextToSpeech(this, this)
        handleIncomingIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsState()
            SatarkTheme(darkTheme = state.darkTheme) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SatarkTopBar(
                            darkTheme = state.darkTheme,
                            language = state.language,
                            simpleMode = state.simpleSafetyMode,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleTheme = viewModel::toggleTheme,
                            onToggleSimpleMode = viewModel::toggleSimpleMode
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            when (state.activeTab) {
                                AppTab.SCAN -> ScanScreen(
                                    state = state,
                                    onInputChange = viewModel::updateScanInput,
                                    onScan = viewModel::runScan,
                                    onSpeak = { text -> speakText(text, state.language) }
                                )
                                AppTab.URL -> UrlInspectorScreen(
                                    state = state,
                                    onUrlChange = viewModel::updateUrlInput,
                                    onInspect = viewModel::inspectUrl
                                )
                                AppTab.BENCH -> BenchmarkScreen(
                                    state = state,
                                    onRerun = viewModel::rerunBenchmark,
                                    onFilterChange = viewModel::setBenchmarkFilter
                                )
                                AppTab.LEARN -> LearnScreen(
                                    state = state,
                                    onAnswer = viewModel::answerQuiz
                                )
                                AppTab.HELPLINE -> Helpline1930Screen(
                                    state = state,
                                    onUpdateIncident = viewModel::updateIncident,
                                    onBuildReport = viewModel::buildIncidentReportText
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        FloatingBottomDock(
                            activeTab = state.activeTab,
                            language = state.language,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { shared ->
                viewModel.handleSharedIncomingText(shared)
            }
        }
    }

    override fun onInit(status: Int) {
        ttsReady = (status == TextToSpeech.SUCCESS)
    }

    private fun speakText(text: String, language: AppLanguage) {
        if (!ttsReady) return
        val locale = if (language == AppLanguage.HI) Locale("hi", "IN") else Locale("en", "IN")
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "satark_guidance")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
