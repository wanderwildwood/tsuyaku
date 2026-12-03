package com.wanderwildwood.tsuyaku

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Which camera app takes a photo for this one. Android 11 and later send a request that names
 * no app only to the camera the phone came with, and MuditaOS 2.0's own camera takes none: the
 * request then found nothing, though Lens or another camera app was right there. So the phone's
 * own camera is asked first, as before, and when it does not answer, each installed camera app
 * is asked by name, Lens first.
 */
internal object Cameras {

    private const val LENS = "com.wanderwildwood.shashinki"

    /** The app to address; "" for the phone's own camera, null when no camera app takes a photo. */
    fun target(context: Context): String? {
        val pm = context.packageManager
        val photo = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (runCatching { pm.resolveActivity(photo, PackageManager.MATCH_DEFAULT_ONLY) }.getOrNull() != null) return ""
        @Suppress("DEPRECATION")
        val byName = runCatching { pm.getInstalledPackages(0) }.getOrDefault(emptyList())
            .map { it.packageName }
            .filter { name ->
                name != context.packageName &&
                    runCatching { pm.queryIntentActivities(Intent(photo).setPackage(name), 0) }.getOrDefault(emptyList()).isNotEmpty()
            }
        return byName.firstOrNull { it == LENS } ?: byName.firstOrNull()
    }

    /** Android's own "take a picture", sent to the app [target] finds. */
    class TakePicture : ActivityResultContracts.TakePicture() {
        override fun createIntent(context: Context, input: Uri): Intent {
            val intent = super.createIntent(context, input)
            target(context)?.takeIf { it.isNotEmpty() }?.let { intent.setPackage(it) }
            return intent
        }
    }
}
