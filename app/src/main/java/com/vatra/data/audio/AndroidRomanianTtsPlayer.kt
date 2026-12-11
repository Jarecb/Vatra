package com.vatra.data.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.vatra.domain.audio.SpeechAvailabilityObserver
import com.vatra.domain.audio.SpeechLifecycleObserver
import com.vatra.domain.audio.SpeechPlayer
import com.vatra.domain.audio.SpeechSpeedController
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class AndroidRomanianTtsPlayer internal constructor(
    private val engineFactory: TtsEngineFactory,
    private val lifecycleObserver: SpeechLifecycleObserver = NoOpSpeechLifecycleObserver
) : SpeechPlayer, SpeechSpeedController, SpeechAvailabilityObserver, AutoCloseable {
    constructor(
        context: Context,
        lifecycleObserver: SpeechLifecycleObserver = NoOpSpeechLifecycleObserver
    ) : this(AndroidTtsEngineFactory(context.applicationContext), lifecycleObserver)

    private val lock = Any()
    private val utteranceIds = AtomicLong()
    private var engine: TtsEngine? = null
    private var pendingInitializationStatus: Int? = null
    private var isClosed = false
    private var isInitialized = false
    private var available = false
    private var currentSpeed = NORMAL_SPEED
    private var currentUtteranceId: String? = null

    init {
        val createdEngine = engineFactory.create(
            onInitialized = ::onEngineInitialized,
            onUtteranceEvent = ::onUtteranceEvent
        )
        val shouldShutDown: Boolean
        val initializationStatus: Int?
        synchronized(lock) {
            shouldShutDown = isClosed
            if (!shouldShutDown && engine == null) {
                engine = createdEngine
            }
            initializationStatus = pendingInitializationStatus
            pendingInitializationStatus = null
        }

        if (shouldShutDown) {
            createdEngine.shutdown()
        } else if (initializationStatus != null) {
            initializeEngine(createdEngine, initializationStatus)
        }
    }

    override val speed: Float
        get() = synchronized(lock) { currentSpeed }

    override val isAvailable: Boolean
        get() = synchronized(lock) { available && !isClosed }

    override val activeUtteranceId: String?
        get() = synchronized(lock) { currentUtteranceId }

    override fun setSpeed(speed: Float) {
        require(speed == NORMAL_SPEED || speed == SLOW_SPEED) {
            "Speech speed must be normal (1.0x) or slow (0.75x)."
        }
        synchronized(lock) {
            currentSpeed = speed
            if (!isClosed && available && engine?.setSpeechRate(speed) == TtsEngine.ERROR) {
                available = false
            }
        }
    }

    override fun speak(text: String) {
        val utteranceId: String
        val speakResult: Int
        synchronized(lock) {
            val currentEngine = engine
            if (isClosed || !available || currentEngine == null || text.isBlank()) {
                return
            }
            utteranceId = "romanian-${utteranceIds.incrementAndGet()}"
            currentUtteranceId = utteranceId
            speakResult = currentEngine.speak(text, utteranceId)
            if (speakResult == TtsEngine.ERROR && currentUtteranceId == utteranceId) {
                currentUtteranceId = null
            }
        }
        if (speakResult == TtsEngine.ERROR) {
            lifecycleObserver.onUtteranceError(utteranceId)
        }
    }

    override fun stop() {
        val stoppedUtterance: String?
        synchronized(lock) {
            stoppedUtterance = currentUtteranceId
            currentUtteranceId = null
            if (!isClosed) engine?.stop()
        }
        stoppedUtterance?.let(lifecycleObserver::onUtteranceStopped)
    }

    fun shutdown() {
        val engineToClose: TtsEngine?
        val stoppedUtterance: String?
        synchronized(lock) {
            if (isClosed) return
            isClosed = true
            available = false
            stoppedUtterance = currentUtteranceId
            currentUtteranceId = null
            engineToClose = engine
        }
        engineToClose?.let {
            try {
                it.stop()
            } finally {
                it.shutdown()
            }
        }
        stoppedUtterance?.let(lifecycleObserver::onUtteranceStopped)
    }

    override fun close() = shutdown()

    private fun onEngineInitialized(status: Int) {
        val currentEngine = synchronized(lock) {
            val current = engine
            if (current == null) {
                pendingInitializationStatus = status
            }
            current
        } ?: return
        initializeEngine(currentEngine, status)
    }

    private fun initializeEngine(currentEngine: TtsEngine, status: Int) {
        synchronized(lock) {
            if (isClosed || engine !== currentEngine || isInitialized) return
            isInitialized = true
            if (status != TtsEngine.SUCCESS) return

            val languageStatus = currentEngine.setLanguage(ROMANIAN_LOCALE)
            if (!languageStatus.isRomanianVoiceAvailable()) return
            available = currentEngine.setSpeechRate(currentSpeed) != TtsEngine.ERROR
        }
    }

    private fun onUtteranceEvent(utteranceId: String, event: UtteranceEvent) {
        val isCurrentUtterance = synchronized(lock) {
            if (currentUtteranceId != utteranceId) {
                false
            } else {
                if (event != UtteranceEvent.STARTED) {
                    currentUtteranceId = null
                }
                true
            }
        }
        if (!isCurrentUtterance) return

        when (event) {
            UtteranceEvent.STARTED -> lifecycleObserver.onUtteranceStarted(utteranceId)
            UtteranceEvent.COMPLETED -> lifecycleObserver.onUtteranceCompleted(utteranceId)
            UtteranceEvent.ERROR -> lifecycleObserver.onUtteranceError(utteranceId)
            UtteranceEvent.STOPPED -> lifecycleObserver.onUtteranceStopped(utteranceId)
        }
    }

    private fun Int.isRomanianVoiceAvailable(): Boolean =
        this == TtsEngine.LANGUAGE_AVAILABLE ||
            this == TtsEngine.LANGUAGE_COUNTRY_AVAILABLE ||
            this == TtsEngine.LANGUAGE_COUNTRY_VARIANT_AVAILABLE

    private companion object {
        const val NORMAL_SPEED = 1.0f
        const val SLOW_SPEED = 0.75f
        val ROMANIAN_LOCALE = Locale("ro", "RO")
    }
}

internal enum class UtteranceEvent {
    STARTED,
    COMPLETED,
    ERROR,
    STOPPED
}

internal interface TtsEngine {
    fun setLanguage(locale: Locale): Int

    fun setSpeechRate(rate: Float): Int

    fun speak(text: String, utteranceId: String): Int

    fun stop()

    fun shutdown()

    companion object {
        const val SUCCESS = 0
        const val ERROR = -1
        const val LANGUAGE_AVAILABLE = 0
        const val LANGUAGE_COUNTRY_AVAILABLE = 1
        const val LANGUAGE_COUNTRY_VARIANT_AVAILABLE = 2
        const val LANGUAGE_MISSING_DATA = -1
        const val LANGUAGE_NOT_SUPPORTED = -2
    }
}

internal fun interface TtsEngineFactory {
    fun create(
        onInitialized: (Int) -> Unit,
        onUtteranceEvent: (String, UtteranceEvent) -> Unit
    ): TtsEngine
}

private object NoOpSpeechLifecycleObserver : SpeechLifecycleObserver {
    override fun onUtteranceStarted(utteranceId: String) = Unit

    override fun onUtteranceCompleted(utteranceId: String) = Unit

    override fun onUtteranceError(utteranceId: String) = Unit

    override fun onUtteranceStopped(utteranceId: String) = Unit
}

private class AndroidTtsEngineFactory(
    private val context: Context
) : TtsEngineFactory {
    override fun create(
        onInitialized: (Int) -> Unit,
        onUtteranceEvent: (String, UtteranceEvent) -> Unit
    ): TtsEngine {
        val lock = Any()
        var engine: AndroidTtsEngine? = null
        var pendingStatus: Int? = null
        val textToSpeech = TextToSpeech(context, TextToSpeech.OnInitListener { status ->
            val initializedEngine = synchronized(lock) {
                engine ?: run {
                    pendingStatus = status
                    null
                }
            }
            if (initializedEngine != null) onInitialized(status)
        })
        val createdEngine = AndroidTtsEngine(textToSpeech, onUtteranceEvent)
        val status = synchronized(lock) {
            engine = createdEngine
            pendingStatus.also { pendingStatus = null }
        }
        status?.let(onInitialized)
        return createdEngine
    }
}

private class AndroidTtsEngine(
    private val textToSpeech: TextToSpeech,
    private val onUtteranceEvent: (String, UtteranceEvent) -> Unit
) : TtsEngine {
    init {
        textToSpeech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                onUtteranceEvent(utteranceId, UtteranceEvent.STARTED)
            }

            override fun onDone(utteranceId: String) {
                onUtteranceEvent(utteranceId, UtteranceEvent.COMPLETED)
            }

            override fun onError(utteranceId: String) {
                onUtteranceEvent(utteranceId, UtteranceEvent.ERROR)
            }

            override fun onStop(utteranceId: String, interrupted: Boolean) {
                onUtteranceEvent(utteranceId, UtteranceEvent.STOPPED)
            }
        })
    }

    override fun setLanguage(locale: Locale): Int = textToSpeech.setLanguage(locale)

    override fun setSpeechRate(rate: Float): Int = textToSpeech.setSpeechRate(rate)

    override fun speak(text: String, utteranceId: String): Int =
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), utteranceId)

    override fun stop() {
        textToSpeech.stop()
    }

    override fun shutdown() {
        textToSpeech.shutdown()
    }
}
