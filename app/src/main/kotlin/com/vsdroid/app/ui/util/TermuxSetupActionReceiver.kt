package com.vsdroid.app.ui.util

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat

/** Handles actions from Termux setup notifications. */
class TermuxSetupActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_COPY_COMMANDS -> handleCopy(context, intent)
        }
    }

    private fun handleCopy(context: Context, intent: Intent) {
        val text = intent.getStringExtra(EXTRA_COPY_TEXT).orEmpty()
        if (text.isNotBlank()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("termux_setup_commands", text))
            Toast.makeText(context, "Comandos copiados", Toast.LENGTH_SHORT).show()
        }

        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        if (notificationId != -1) {
            NotificationManagerCompat.from(context).cancel(notificationId)
        }
    }

    companion object {
        const val ACTION_COPY_COMMANDS = "com.vsdroid.app.action.COPY_TERMUX_COMMANDS"
        const val EXTRA_COPY_TEXT = "extra_copy_text"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
