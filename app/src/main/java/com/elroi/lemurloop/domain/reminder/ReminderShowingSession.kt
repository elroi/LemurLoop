package com.elroi.lemurloop.domain.reminder

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reminder activities register while they are on screen.
 * Dismiss finishes only the registrations for that reminder id.
 * Callbacks run on the caller thread.
 */
@Singleton
class ReminderShowingSession @Inject constructor() {

    class Handle internal constructor(
        internal val reminderId: Long,
        private val onFinish: () -> Unit
    ) {
        internal fun finish() {
            onFinish()
        }
    }

    private val lock = Any()
    private val showing = mutableListOf<Handle>()

    fun register(reminderId: Long, finish: () -> Unit): Handle? {
        if (reminderId < 0L) return null
        val handle = Handle(reminderId, finish)
        synchronized(lock) {
            showing.add(handle)
        }
        return handle
    }

    fun unregister(handle: Handle?) {
        if (handle == null) return
        synchronized(lock) {
            showing.removeAll { it === handle }
        }
    }

    fun finishIfShowing(reminderId: Long) {
        val matches = synchronized(lock) {
            showing.filter { it.reminderId == reminderId }.toList()
        }
        matches.forEach { it.finish() }
    }
}
