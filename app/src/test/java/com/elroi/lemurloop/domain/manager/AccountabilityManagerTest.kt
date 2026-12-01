package com.elroi.lemurloop.domain.manager

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.elroi.lemurloop.R
import io.mockk.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

/**
 * BUG-5: sendSms catch must not call Toast on the calling (often IO) thread.
 * Failure UI is posted through [MainThreadPoster] (production: Handler(main looper)).
 */
class AccountabilityManagerTest {

    private val context = mockk<Context>(relaxed = true)
    private val settingsManager = mockk<SettingsManager>(relaxed = true)

    @Before
    fun setUp() {
        every { context.getString(R.string.buddy_confirm_sms) } returns "Thanks for confirming"
        every { context.getString(R.string.buddy_sms_trust_footer) } returns ""
        every {
            context.getString(eq(R.string.toast_sms_failed), *anyVararg())
        } answers {
            val formatArgs = invocation.args.drop(1)
            val first = formatArgs.firstOrNull()
            val detail = when (first) {
                is Array<*> -> first.firstOrNull()?.toString().orEmpty()
                else -> first?.toString().orEmpty()
            }
            "Accountability SMS failed: $detail"
        }
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        mockkStatic(Toast::class)
    }

    @After
    fun tearDown() {
        unmockkStatic(Toast::class)
        unmockkStatic(Log::class)
    }

    @Test
    fun sendBuddyConfirmationSuccess_smsThrows_postsToastWorkToMainThread_notSynchronously() {
        val smsSender = SmsSender { _, _ -> throw SecurityException("boom") }
        var postedAction: (() -> Unit)? = null
        val mainThreadPoster = MainThreadPoster { action ->
            postedAction = action
            // Do not run yet — Toast must not execute on the caller thread.
        }

        val manager = AccountabilityManager(
            context = context,
            settingsManager = settingsManager,
            smsSender = smsSender,
            mainThreadPoster = mainThreadPoster
        )

        manager.sendBuddyConfirmationSuccess("+15551212")

        assertNotNull("catch must post failure UI to the main-thread poster", postedAction)
        verify(exactly = 0) { Toast.makeText(any(), any<CharSequence>(), any()) }

        val toast = mockk<Toast>(relaxed = true)
        every { Toast.makeText(any(), any<CharSequence>(), any()) } returns toast

        postedAction!!.invoke()

        verify(exactly = 1) {
            Toast.makeText(context, "Accountability SMS failed: boom", Toast.LENGTH_LONG)
        }
        verify(exactly = 1) { toast.show() }
    }

    @Test
    fun sendBuddyConfirmationSuccess_smsSucceeds_doesNotPostFailureUi() {
        val smsSender = SmsSender { _, _ -> /* ok */ }
        var postedCount = 0
        val mainThreadPoster = MainThreadPoster { postedCount++ }

        val manager = AccountabilityManager(
            context = context,
            settingsManager = settingsManager,
            smsSender = smsSender,
            mainThreadPoster = mainThreadPoster
        )

        manager.sendBuddyConfirmationSuccess("+15551212")

        assertEquals(0, postedCount)
        verify(exactly = 0) { Toast.makeText(any(), any<CharSequence>(), any()) }
    }
}
