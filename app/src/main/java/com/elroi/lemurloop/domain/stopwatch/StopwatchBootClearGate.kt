package com.elroi.lemurloop.domain.stopwatch

/**
 * Decides whether [android.content.Intent.ACTION_BOOT_COMPLETED] should force-clear
 * the stopwatch. Some OEMs re-deliver BOOT_COMPLETED on process start after force-stop;
 * Soft restore (G2) must not be wiped on the same boot.
 */
object StopwatchBootClearGate {
    /** Uptime below this is treated as a fresh boot when we have no prior handle record. */
    const val FRESH_BOOT_THRESHOLD_MS: Long = 120_000L

    fun shouldClear(
        currentBootCount: Int,
        lastHandledBootCount: Int?,
        elapsedRealtimeMillis: Long,
        freshBootThresholdMillis: Long = FRESH_BOOT_THRESHOLD_MS
    ): Boolean {
        if (lastHandledBootCount != null) {
            return lastHandledBootCount != currentBootCount
        }
        // Never handled on this install: clear only when the device looks freshly booted.
        return elapsedRealtimeMillis < freshBootThresholdMillis
    }
}
