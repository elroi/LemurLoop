package com.elroi.lemurloop.domain.briefing

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FullBriefingPlaybackTest {

    @Test
    fun play_preparedSurprise_carriesScriptPersonaToCloudPlayback() = runTest {
        val prepared = PreparedBriefing(
            script = "Good morning. Calm is a perfectly respectable speed.",
            personaId = BriefingPersonaSelection.resolve("SURPRISE") { "ZEN" }
        )
        val recorder = RecordingPlaybackStatus()
        var cloudInput: PreparedBriefing? = null
        var onDeviceCalled = false

        val outcome = FullBriefingPlayback.play(
            prepared = prepared,
            runId = "run-surprise",
            statusRecorder = recorder,
            playCloud = {
                cloudInput = it
                true
            },
            playOnDevice = {
                onDeviceCalled = true
                true
            }
        )

        assertEquals("ZEN", cloudInput?.personaId)
        assertEquals(prepared.script, cloudInput?.script)
        assertFalse(onDeviceCalled)
        assertEquals(BriefingPlaybackOutcome.CLOUD, outcome)
        assertEquals(listOf("run-surprise"), recorder.startedRuns)
        assertEquals(listOf("run-surprise" to BriefingPlaybackOutcome.CLOUD), recorder.finishedRuns)
    }

    @Test
    fun play_cloudFailureThenOnDeviceCompletion_reportsOnDevice() = runTest {
        val prepared = PreparedBriefing("Coach script", "COACH")
        val attemptedPersonas = mutableListOf<String>()
        val recorder = RecordingPlaybackStatus()

        val outcome = FullBriefingPlayback.play(
            prepared = prepared,
            runId = "run-fallback",
            statusRecorder = recorder,
            playCloud = {
                attemptedPersonas += it.personaId
                false
            },
            playOnDevice = {
                attemptedPersonas += it.personaId
                true
            }
        )

        assertEquals(listOf("COACH", "COACH"), attemptedPersonas)
        assertEquals(BriefingPlaybackOutcome.ON_DEVICE, outcome)
        assertEquals(listOf("run-fallback" to BriefingPlaybackOutcome.ON_DEVICE), recorder.finishedRuns)
    }

    @Test
    fun play_neitherEngineCompletes_reportsFailure() = runTest {
        val recorder = RecordingPlaybackStatus()

        val outcome = FullBriefingPlayback.play(
            prepared = PreparedBriefing("No audio", "HYPEMAN"),
            runId = "run-failed",
            statusRecorder = recorder,
            playCloud = { false },
            playOnDevice = { false }
        )

        assertEquals(BriefingPlaybackOutcome.FAILED, outcome)
        assertEquals(listOf("run-failed" to BriefingPlaybackOutcome.FAILED), recorder.finishedRuns)
    }

    @Test
    fun finish_staleEarlierRun_doesNotReplaceLatestRunStatus() {
        val latest = BriefingPlaybackRecord()
            .started("older")
            .started("latest")
            .finished("older", BriefingPlaybackOutcome.CLOUD)

        assertEquals("latest", latest.runId)
        assertEquals(BriefingPlaybackOutcome.PENDING, latest.outcome)
        assertEquals(
            BriefingPlaybackOutcome.ON_DEVICE,
            latest.finished("latest", BriefingPlaybackOutcome.ON_DEVICE).outcome
        )
    }

    private class RecordingPlaybackStatus : BriefingPlaybackStatusRecorder {
        val startedRuns = mutableListOf<String>()
        val finishedRuns = mutableListOf<Pair<String, BriefingPlaybackOutcome>>()

        override suspend fun startBriefingPlayback(runId: String) {
            startedRuns += runId
        }

        override suspend fun finishBriefingPlayback(
            runId: String,
            outcome: BriefingPlaybackOutcome
        ) {
            finishedRuns += runId to outcome
        }
    }
}
