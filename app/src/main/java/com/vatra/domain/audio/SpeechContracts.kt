package com.vatra.domain.audio

interface SpeechPlayer {
    fun speak(text: String)

    fun stop()
}

interface SpeechSpeedController {
    val speed: Float

    fun setSpeed(speed: Float)
}

interface SpeechAvailabilityObserver {
    val isAvailable: Boolean

    val activeUtteranceId: String?
}

interface SpeechLifecycleObserver {
    fun onUtteranceStarted(utteranceId: String)

    fun onUtteranceCompleted(utteranceId: String)

    fun onUtteranceError(utteranceId: String)

    fun onUtteranceStopped(utteranceId: String)
}
