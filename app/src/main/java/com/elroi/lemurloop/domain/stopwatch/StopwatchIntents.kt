package com.elroi.lemurloop.domain.stopwatch

data class StopwatchIntentSpec(
    val dataUri: String,
    val action: String,
    val requestCode: Int,
    val componentClassName: String,
    val opensStopwatchTab: Boolean,
    val stopwatchId: Long? = null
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
    const val EXTRA_STOPWATCH_ID = "com.elroi.lemurloop.extra.STOPWATCH_ID"
    const val ACTION_COMPONENT = "com.elroi.lemurloop.receiver.StopwatchActionReceiver"

    private const val URI_PREFIX = "lemurloop://stopwatch/action"

    fun pause(id: Long): StopwatchIntentSpec = actionSpec("pause", ACTION_PAUSE, id, 2231)
    fun resume(id: Long): StopwatchIntentSpec = actionSpec("resume", ACTION_RESUME, id, 2233)
    fun lap(id: Long): StopwatchIntentSpec = actionSpec("lap", ACTION_LAP, id, 2232)
    fun reset(id: Long): StopwatchIntentSpec = actionSpec("reset", ACTION_RESET, id, 2234)

    fun parseId(dataUri: String?, extraId: Long): Long? {
        if (extraId > 0L) return extraId
        if (dataUri.isNullOrBlank()) return null
        val suffix = dataUri.substringAfterLast('/', missingDelimiterValue = "")
        return suffix.toLongOrNull()?.takeIf { it > 0L }
    }

    private fun actionSpec(
        path: String,
        action: String,
        id: Long,
        baseRequestCode: Int
    ): StopwatchIntentSpec {
        require(id > 0L) { "action target id must be persisted" }
        // Mix base + id so request codes stay distinct even if a platform ignores data URI.
        val requestCode = baseRequestCode * 31 + id.toInt()
        return StopwatchIntentSpec(
            dataUri = "$URI_PREFIX/$path/$id",
            action = action,
            requestCode = requestCode,
            componentClassName = ACTION_COMPONENT,
            opensStopwatchTab = false,
            stopwatchId = id
        )
    }
}
