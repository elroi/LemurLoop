package com.elroi.lemurloop.ui.screen.reminder

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.reminder.ReminderIcon

internal fun reminderIconVector(icon: ReminderIcon): ImageVector = when (icon) {
    ReminderIcon.STAR -> Icons.Filled.Star
    ReminderIcon.HEART -> Icons.Filled.Favorite
    ReminderIcon.ENVELOPE -> Icons.Filled.Mail
    ReminderIcon.BELL -> Icons.Filled.Notifications
    ReminderIcon.CHECKLIST -> Icons.Filled.Checklist
}

internal fun reminderIconLabelRes(icon: ReminderIcon): Int = when (icon) {
    ReminderIcon.STAR -> R.string.reminder_icon_star
    ReminderIcon.HEART -> R.string.reminder_icon_heart
    ReminderIcon.ENVELOPE -> R.string.reminder_icon_envelope
    ReminderIcon.BELL -> R.string.reminder_icon_bell
    ReminderIcon.CHECKLIST -> R.string.reminder_icon_checklist
}

@Composable
internal fun RefreshNotificationsOnResume(onResume: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, onResume) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) onResume()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}
