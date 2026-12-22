package com.elroi.lemurloop.domain.briefing

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

data class PreparedBriefing(
    val script: String,
    val personaId: String
)

internal object BriefingPersonaSelection {
    private val concretePersonas = listOf("COACH", "COMEDIAN", "ZEN", "HYPEMAN")

    fun requestedPersona(
        alarmOverride: String?,
        globalDefault: String,
        globalSurprise: Boolean
    ): String = alarmOverride ?: if (globalSurprise) "SURPRISE" else globalDefault

    fun resolve(
        requestedPersona: String,
        surprisePicker: () -> String = { concretePersonas.random() }
    ): String = if (requestedPersona == "SURPRISE") {
        surprisePicker().takeIf(concretePersonas::contains) ?: "COACH"
    } else {
        requestedPersona
    }
}

enum class BriefingPlaybackOutcome(val storageValue: String) {
    PENDING("pending"),
    CLOUD("cloud"),
    ON_DEVICE("on_device"),
    FAILED("fail");

    companion object {
        fun fromStorage(value: String?): BriefingPlaybackOutcome =
            entries.firstOrNull { it.storageValue == value } ?: PENDING
    }
}

interface BriefingPlaybackStatusRecorder {
    suspend fun startBriefingPlayback(runId: String)
    suspend fun finishBriefingPlayback(runId: String, outcome: BriefingPlaybackOutcome)
}

internal data class BriefingPlaybackRecord(
    val runId: String? = null,
    val outcome: BriefingPlaybackOutcome = BriefingPlaybackOutcome.PENDING
) {
    fun started(newRunId: String): BriefingPlaybackRecord =
        BriefingPlaybackRecord(newRunId, BriefingPlaybackOutcome.PENDING)

    fun finished(
        completedRunId: String,
        completedOutcome: BriefingPlaybackOutcome
    ): BriefingPlaybackRecord = if (runId == completedRunId) {
        copy(outcome = completedOutcome)
    } else {
        this
    }
}

object FullBriefingPlayback {
    suspend fun play(
        prepared: PreparedBriefing,
        runId: String,
        statusRecorder: BriefingPlaybackStatusRecorder,
        playCloud: suspend (PreparedBriefing) -> Boolean,
        playOnDevice: suspend (PreparedBriefing) -> Boolean
    ): BriefingPlaybackOutcome {
        statusRecorder.startBriefingPlayback(runId)
        return try {
            val outcome = when {
                attempt { playCloud(prepared) } -> BriefingPlaybackOutcome.CLOUD
                attempt { playOnDevice(prepared) } -> BriefingPlaybackOutcome.ON_DEVICE
                else -> BriefingPlaybackOutcome.FAILED
            }
            statusRecorder.finishBriefingPlayback(runId, outcome)
            outcome
        } catch (cancellation: CancellationException) {
            withContext(NonCancellable) {
                statusRecorder.finishBriefingPlayback(runId, BriefingPlaybackOutcome.FAILED)
            }
            throw cancellation
        }
    }

    private suspend fun attempt(block: suspend () -> Boolean): Boolean = try {
        block()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        false
    }
}
