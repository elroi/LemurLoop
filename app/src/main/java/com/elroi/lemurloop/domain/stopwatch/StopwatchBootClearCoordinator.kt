package com.elroi.lemurloop.domain.stopwatch

/** Narrow controller surface for boot clear (keeps BootReceiver free of Room details). */
fun interface StopwatchBootClearActions {
    suspend fun forceClear()
}

interface StopwatchBootClearStore {
    suspend fun getLastHandledBootCount(): Int?
    suspend fun setLastHandledBootCount(bootCount: Int)
}

/**
 * BOOT_COMPLETED path: clear at most once per [android.provider.Settings.Global.BOOT_COUNT],
 * and skip same-boot redelivery (including first delivery days into a boot).
 */
class StopwatchBootClearCoordinator(
    private val actions: StopwatchBootClearActions,
    private val store: StopwatchBootClearStore
) {
    /**
     * @return true if [StopwatchBootClearActions.forceClear] ran.
     */
    suspend fun handleBootCompleted(
        currentBootCount: Int,
        elapsedRealtimeMillis: Long
    ): Boolean {
        val last = store.getLastHandledBootCount()
        if (!StopwatchBootClearGate.shouldClear(currentBootCount, last, elapsedRealtimeMillis)) {
            if (last != currentBootCount) {
                store.setLastHandledBootCount(currentBootCount)
            }
            return false
        }
        actions.forceClear()
        store.setLastHandledBootCount(currentBootCount)
        return true
    }
}
