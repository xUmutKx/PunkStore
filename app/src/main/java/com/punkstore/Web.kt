package com.punkstore

import android.content.Context
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast

/** External links use Android's resolver and the user's default browser. */
object Browser {
    @Volatile var context: Context? = null

    fun open(url: String) {
        val uri = Uri.parse(url.trim())
        if (uri.scheme?.lowercase() !in setOf("https", "http")) return
        val appContext = context ?: return
        try {
            appContext.startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(appContext, t("Bağlantıyı açacak tarayıcı bulunamadı", "No browser is available to open this link"), Toast.LENGTH_LONG).show()
        }
    }
}
