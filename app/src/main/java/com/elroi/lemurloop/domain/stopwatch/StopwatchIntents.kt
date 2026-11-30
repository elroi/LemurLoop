package com.elroi.lemurloop.domain.stopwatch

data class StopwatchIntentSpec(
    val dataUri: String,
    val action: String,
    val requestCode: Int,
    val componentClassName: String,
    val opensStopwatchTab: Boolean
)

object StopwatchIntents {
    const val SHOW_ACTION = "com.elroi.lemurloop.action.OPEN_STOPWATCH_TAB"
    const val EXTRA_OPEN_STOPWATCH_TAB = "com.elroi.lemurloop.extra.OPEN_STOPWATCH_TAB"
    const val SHOW_COMPONENT = "com.elroi.lemurloop.MainActivity"
    const val REQUEST_CODE = 2230
    private const val DATA_URI = "lemurloop://stopwatch"

    fun show(): StopwatchIntentSpec = StopwatchIntentSpec(
        dataUri = DATA_URI,
        action = SHOW_ACTION,
        requestCode = REQUEST_CODE,
        componentClassName = SHOW_COMPONENT,
        opensStopwatchTab = true
    )

    fun wantsStopwatchTab(action: String?, openStopwatchTabExtra: Boolean): Boolean {
        return action == SHOW_ACTION || openStopwatchTabExtra
    }
}

object StopwatchActionIntents {
    const val ACTION_PAUSE = "com.elroi.lemurloop.action.STOPWATCH_PAUSE"
    const val ACTION_RESUME = "com.elroi.lemurloop.action.STOPWATCH_RESUME"
    const val ACTION_LAP = "com.elroi.lemurloop.action.STOPWATCH_LAP"
    const val ACTION_RESET = "com.elroi.lemurloop.action.STOPWATCH_RESET"
}
