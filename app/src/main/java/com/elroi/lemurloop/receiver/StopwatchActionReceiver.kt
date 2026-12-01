package com.elroi.lemurloop.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.elroi.lemurloop.domain.stopwatch.StopwatchActionIntents
import com.elroi.lemurloop.domain.stopwatch.StopwatchController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StopwatchActionReceiver : BroadcastReceiver() {

    @Inject lateinit var controller: StopwatchController

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val id = StopwatchActionIntents.parseId(
            dataUri = intent.dataString,
            extraId = intent.getLongExtra(StopwatchActionIntents.EXTRA_STOPWATCH_ID, 0L)
        ) ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    StopwatchActionIntents.ACTION_PAUSE -> controller.pause(id)
                    StopwatchActionIntents.ACTION_RESUME -> controller.play(id)
                    StopwatchActionIntents.ACTION_LAP -> controller.lap(id)
                    StopwatchActionIntents.ACTION_RESET -> controller.reset(id)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
