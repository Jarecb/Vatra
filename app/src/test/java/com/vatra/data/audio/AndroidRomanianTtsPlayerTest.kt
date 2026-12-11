package com.vatra.data.audio

import com.vatra.domain.audio.SpeechLifecycleObserver
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidRomanianTtsPlayerTest {
    @Test
    fun initializesRomanianVoiceAndAppliesNormalAndSlowRates() {
        val factory = FakeTtsEngineFactory(languageStatus = TtsEngine.LANGUAGE_COUNTRY_AVAILABLE)
        val player = AndroidRomanianTtsPlayer(factory)

        factory.initialize(TtsEngine.SUCCESS)

        assertTrue(player.isAvailable)
        assertEquals(Locale("ro", "RO"), factory.engine.locales.single())
        assertEquals(1.0f, factory.engine.speechRates.single())

        player.setSpeed(0.75f)

        assertEquals(listOf(1.0f, 0.75f), factory.engine.speechRates)
        assertEquals(0.75f, player.speed)
    }

    @Test
    fun tracksUtteranceLifecycleAndClearsActiveIdAfterCompletion() {
        val observer = RecordingLifecycleObserver()
        val factory = FakeTtsEngineFactory(languageStatus = TtsEngine.LANGUAGE_AVAILABLE)
        val player = AndroidRomanianTtsPlayer(factory, observer)
        factory.initialize(TtsEngine.SUCCESS)

        player.speak("Bună ziua")
        val utteranceId = requireNotNull(player.activeUtteranceId)
        factory.emit(utteranceId, UtteranceEvent.STARTED)
        factory.emit(utteranceId, UtteranceEvent.COMPLETED)

        assertEquals(listOf("started:$utteranceId", "completed:$utteranceId"), observer.events)
        assertNull(player.activeUtteranceId)
    }

    @Test
    fun clearsUtteranceAfterErrorAndStop() {
        val observer = RecordingLifecycleObserver()
        val factory = FakeTtsEngineFactory(languageStatus = TtsEngine.LANGUAGE_AVAILABLE)
        val player = AndroidRomanianTtsPlayer(factory, observer)
        factory.initialize(TtsEngine.SUCCESS)

        player.speak("Salut")
        val failedId = requireNotNull(player.activeUtteranceId)
        factory.emit(failedId, UtteranceEvent.ERROR)
        player.speak("La revedere")
        val stoppedId = requireNotNull(player.activeUtteranceId)
        player.stop()

        assertEquals(listOf("error:$failedId", "stopped:$stoppedId"), observer.events)
        assertNull(player.activeUtteranceId)
        assertEquals(1, factory.engine.stopCalls)
    }

    @Test
    fun missingOrUnsupportedRomanianVoiceDisablesPlayback() {
        listOf(TtsEngine.LANGUAGE_MISSING_DATA, TtsEngine.LANGUAGE_NOT_SUPPORTED).forEach { status ->
            val factory = FakeTtsEngineFactory(languageStatus = status)
            val player = AndroidRomanianTtsPlayer(factory)
            factory.initialize(TtsEngine.SUCCESS)

            assertFalse(player.isAvailable)
            player.speak("Bună")
            assertTrue(factory.engine.spokenTexts.isEmpty())
            assertNull(player.activeUtteranceId)
        }
    }

    @Test
    fun shutdownReleasesEngineAndIgnoresLateInitialization() {
        val factory = FakeTtsEngineFactory(languageStatus = TtsEngine.LANGUAGE_COUNTRY_AVAILABLE)
        val player = AndroidRomanianTtsPlayer(factory)

        player.shutdown()
        factory.initialize(TtsEngine.SUCCESS)

        assertTrue(factory.engine.shutdownCalls == 1)
        assertFalse(player.isAvailable)
        assertNull(player.activeUtteranceId)
    }

    private class FakeTtsEngineFactory(
        private val languageStatus: Int
    ) : TtsEngineFactory {
        val engine = FakeTtsEngine(languageStatus)
        private lateinit var initialized: (Int) -> Unit
        private lateinit var utteranceEvent: (String, UtteranceEvent) -> Unit

        override fun create(
            onInitialized: (Int) -> Unit,
            onUtteranceEvent: (String, UtteranceEvent) -> Unit
        ): TtsEngine {
            initialized = onInitialized
            utteranceEvent = onUtteranceEvent
            return engine
        }

        fun initialize(status: Int) = initialized(status)

        fun emit(id: String, event: UtteranceEvent) = utteranceEvent(id, event)
    }

    private class FakeTtsEngine(
        private val languageStatus: Int
    ) : TtsEngine {
        val locales = mutableListOf<Locale>()
        val speechRates = mutableListOf<Float>()
        val spokenTexts = mutableListOf<String>()
        var stopCalls = 0
        var shutdownCalls = 0

        override fun setLanguage(locale: Locale): Int {
            locales += locale
            return languageStatus
        }

        override fun setSpeechRate(rate: Float): Int {
            speechRates += rate
            return TtsEngine.SUCCESS
        }

        override fun speak(text: String, utteranceId: String): Int {
            spokenTexts += text
            return TtsEngine.SUCCESS
        }

        override fun stop() {
            stopCalls += 1
        }

        override fun shutdown() {
            shutdownCalls += 1
        }
    }

    private class RecordingLifecycleObserver : SpeechLifecycleObserver {
        val events = mutableListOf<String>()

        override fun onUtteranceStarted(utteranceId: String) {
            events += "started:$utteranceId"
        }

        override fun onUtteranceCompleted(utteranceId: String) {
            events += "completed:$utteranceId"
        }

        override fun onUtteranceError(utteranceId: String) {
            events += "error:$utteranceId"
        }

        override fun onUtteranceStopped(utteranceId: String) {
            events += "stopped:$utteranceId"
        }
    }
}
