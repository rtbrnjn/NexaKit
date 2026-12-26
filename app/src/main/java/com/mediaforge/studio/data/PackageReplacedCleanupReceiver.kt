package com.mediaforge.studio.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Triggered immediately by Android (`ACTION_MY_PACKAGE_REPLACED`) after DocPix finishes installing
 * an in-app update, purging the downloaded installer APK and any `.part` temp files from storage.
 */
class PackageReplacedCleanupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                UpdateChecker.cleanupUpdateArtifacts(
                    context = appCtx,
                    forceDeleteAll = true
                )
            } finally {
                pending.finish()
            }
        }.start()
    }
}
