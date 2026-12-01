package com.elroi.lemurloop.domain.manager

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Sends an SMS body. Throws on synchronous failure (e.g. missing SEND_SMS). */
fun interface SmsSender {
    fun send(phoneNumber: String, message: String)
}

/** Posts work onto the main looper. Used so Toast never runs on an IO thread (BUG-5). */
fun interface MainThreadPoster {
    fun post(action: () -> Unit)
}

@Singleton
class AndroidSmsSender @Inject constructor(
    @ApplicationContext private val context: Context
) : SmsSender {
    override fun send(phoneNumber: String, message: String) {
        val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val subId = SubscriptionManager.getDefaultSmsSubscriptionId()
            context.getSystemService(SmsManager::class.java).createForSubscriptionId(subId)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }

        val parts = smsManager.divideMessage(message)
        if (parts.size == 1) {
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
        } else {
            smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null)
        }
    }
}

@Singleton
class HandlerMainThreadPoster @Inject constructor() : MainThreadPoster {
    override fun post(action: () -> Unit) {
        Handler(Looper.getMainLooper()).post(action)
    }
}
