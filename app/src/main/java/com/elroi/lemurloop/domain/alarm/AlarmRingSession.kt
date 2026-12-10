package com.elroi.lemurloop.domain.alarm

/**
 * True while [com.elroi.lemurloop.service.AlarmService] is in a wake-up ring.
 * Reminders must not start their own ring over this session.
 */
object AlarmRingSession {
    private val running = java.util.concurrent.atomic.AtomicBoolean(false)

    fun isRunning(): Boolean = running.get()

    fun setRunning(value: Boolean) {
        running.set(value)
    }
}
