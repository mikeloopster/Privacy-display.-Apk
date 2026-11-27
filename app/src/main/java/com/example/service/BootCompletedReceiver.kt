package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.data.PrivacySettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != "android.intent.action.QUICKBOOT_POWERON" &&
            action != "com.htc.intent.action.QUICKBOOT_POWERON"
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = PrivacySettingsRepository(appContext)
                val settings = repo.getCurrentSettings()
                if (settings.autoStartOnBoot &&
                    settings.isProtectionEnabled &&
                    Settings.canDrawOverlays(appContext)
                ) {
                    PrivacyDisplayService.start(appContext)
                }
            } catch (_: Exception) {
                // Gracefully avoid crash if OEM restricts background FGS start
            } finally {
                pendingResult.finish()
            }
        }
    }
}
