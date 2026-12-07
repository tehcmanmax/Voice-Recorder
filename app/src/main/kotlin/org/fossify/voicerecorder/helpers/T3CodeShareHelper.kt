package org.fossify.voicerecorder.helpers

import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import org.fossify.commons.extensions.getMimeType
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.helpers.isTiramisuPlus
import org.fossify.voicerecorder.BuildConfig
import org.fossify.voicerecorder.R
import java.io.File

object T3CodeShareHelper {
    const val MAX_ATTACHMENTS = 8
    private const val AUDIO_WILDCARD_MIME = "audio/*"

    private val T3_CODE_PACKAGES = listOf(
        "com.t3tools.t3code",
        "com.t3tools.t3code.preview",
        "com.t3tools.t3code.dev"
    )

    fun sharePaths(activity: Activity, paths: List<String>) {
        if (paths.isEmpty()) {
            return
        }

        if (paths.size > MAX_ATTACHMENTS) {
            activity.toast(activity.getString(R.string.t3_code_max_attachments, MAX_ATTACHMENTS))
            return
        }

        ensureBackgroundThread {
            val resolved = paths.mapNotNull { path ->
                resolveUri(activity, path)?.let { uri -> path to uri }
            }
            if (resolved.isEmpty()) {
                activity.toast(org.fossify.commons.R.string.unknown_error_occurred)
                return@ensureBackgroundThread
            }

            val uris = resolved.map { it.second }
            val mimeType = if (resolved.size == 1) {
                resolveMimeType(activity, resolved.first().first, resolved.first().second)
            } else {
                AUDIO_WILDCARD_MIME
            }

            activity.runOnUiThread {
                shareUris(activity, uris, mimeType, newTask = false)
            }
        }
    }

    fun shareUris(
        context: Context,
        uris: List<Uri>,
        mimeType: String = AUDIO_WILDCARD_MIME,
        newTask: Boolean = false
    ) {
        if (uris.isEmpty()) {
            return
        }

        if (uris.size > MAX_ATTACHMENTS) {
            context.toast(context.getString(R.string.t3_code_max_attachments, MAX_ATTACHMENTS))
            return
        }

        val action = if (uris.size == 1) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE
        val installedPackages = findInstalledPackages(context, action, mimeType)
        val launchIntent = buildLaunchIntent(context, uris, mimeType, installedPackages, newTask)

        if (installedPackages.isEmpty()) {
            context.toast(R.string.t3_code_not_installed_fallback)
        }

        try {
            context.startActivity(launchIntent)
        } catch (e: ActivityNotFoundException) {
            context.showErrorToast(e)
        } catch (e: SecurityException) {
            context.showErrorToast(e)
        }
    }

    fun buildNotificationPendingIntent(
        context: Context,
        uri: Uri,
        path: String,
        requestCode: Int
    ): PendingIntent {
        val mimeType = resolveMimeType(context, path, uri)
        val installedPackages = findInstalledPackages(context, Intent.ACTION_SEND, mimeType)
        val intent = buildLaunchIntent(context, listOf(uri), mimeType, installedPackages, newTask = true)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildLaunchIntent(
        context: Context,
        uris: List<Uri>,
        mimeType: String,
        installedPackages: List<String>,
        newTask: Boolean
    ): Intent {
        val title = context.getString(R.string.send_to_t3_code)
        val intent = when (installedPackages.size) {
            0 -> Intent.createChooser(buildShareIntent(uris, mimeType, targetPackage = null), title)
            1 -> buildShareIntent(uris, mimeType, targetPackage = installedPackages.first())
            else -> {
                val primary = buildShareIntent(uris, mimeType, targetPackage = installedPackages.first())
                val extras = installedPackages.drop(1)
                    .map { buildShareIntent(uris, mimeType, targetPackage = it) }
                    .toTypedArray()
                Intent.createChooser(primary, title).apply {
                    putExtra(Intent.EXTRA_INITIAL_INTENTS, extras)
                }
            }
        }

        if (newTask) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return intent
    }

    private fun buildShareIntent(uris: List<Uri>, mimeType: String, targetPackage: String?): Intent {
        val isSingle = uris.size == 1
        return Intent(if (isSingle) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE).apply {
            type = mimeType
            if (isSingle) {
                putExtra(Intent.EXTRA_STREAM, uris.first())
            } else {
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            }

            val clip = ClipData.newRawUri(null, uris.first())
            uris.drop(1).forEach { clip.addItem(ClipData.Item(it)) }
            clipData = clip

            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }
    }

    private fun findInstalledPackages(context: Context, action: String, mimeType: String): List<String> {
        val pm = context.packageManager
        return T3_CODE_PACKAGES.filter { pkg ->
            val probe = Intent(action).apply {
                type = mimeType
                setPackage(pkg)
            }
            val matches = if (isTiramisuPlus()) {
                pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(probe, 0)
            }
            matches.isNotEmpty()
        }
    }

    private fun resolveUri(context: Context, path: String): Uri? {
        return if (path.startsWith("content://")) {
            path.toUri()
        } else {
            val file = File(path)
            if (!file.exists()) {
                null
            } else {
                try {
                    FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.provider", file)
                } catch (@Suppress("SwallowedException") e: IllegalArgumentException) {
                    null
                }
            }
        }
    }

    private fun resolveMimeType(context: Context, path: String, uri: Uri): String {
        val resolverType = try {
            context.contentResolver.getType(uri)
        } catch (@Suppress("SwallowedException") e: SecurityException) {
            null
        }
        val pathType = path.getMimeType()
        return when {
            !resolverType.isNullOrBlank() && resolverType.startsWith("audio/") -> resolverType
            pathType.startsWith("audio/") -> pathType
            else -> AUDIO_WILDCARD_MIME
        }
    }
}
