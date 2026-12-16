package com.elroi.lemurloop.ui.screen.alarm

/**
 * Name line on an alarm list card. A missing or blank label uses the default
 * title so every card has a name above the time.
 */
object AlarmListTitle {

    fun text(label: String?, defaultTitle: String): String =
        label?.takeIf { it.isNotBlank() } ?: defaultTitle
}
