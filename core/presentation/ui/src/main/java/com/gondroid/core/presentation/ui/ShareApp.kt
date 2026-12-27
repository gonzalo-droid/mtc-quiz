package com.gondroid.core.presentation.ui

import android.content.Context
import android.content.Intent

/** Opens the App Store on an iPhone and Google Play on Android, whatever the sender uses. */
private const val DOWNLOAD_LINK = "https://nekodojo.app/apps/mtcquiz/download"

/** Shares [message] followed by the link to install the app. */
fun Context.shareApp(message: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "$message $DOWNLOAD_LINK")
    }
    startActivity(Intent.createChooser(sendIntent, "Compartir Simulacro MTC"))
}
