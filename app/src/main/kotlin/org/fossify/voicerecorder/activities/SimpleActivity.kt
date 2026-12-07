package org.fossify.voicerecorder.activities

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.toast
import org.fossify.voicerecorder.R
import org.fossify.voicerecorder.helpers.REPOSITORY_NAME

open class SimpleActivity : BaseSimpleActivity() {
    private var folderPickerCallback: ((Uri?) -> Unit)? = null

    private val folderPickerLauncher = registerForActivityResult(OpenFolderContract()) { uri ->
        val callback = folderPickerCallback
        folderPickerCallback = null
        callback?.invoke(uri)
    }

    /**
     * Opens the system folder picker. Unlike the built-in file browser it doesn't need any storage
     * permission, so it also works on Android 11+ and hardened ROMs like GrapheneOS.
     */
    fun launchSystemFolderPicker(initialUri: Uri?, callback: (Uri?) -> Unit) {
        folderPickerCallback = callback
        try {
            folderPickerLauncher.launch(initialUri)
        } catch (@Suppress("SwallowedException") e: ActivityNotFoundException) {
            folderPickerCallback = null
            toast(org.fossify.commons.R.string.system_service_disabled)
            callback(null)
        }
    }

    private class OpenFolderContract : ActivityResultContracts.OpenDocumentTree() {
        override fun createIntent(context: Context, input: Uri?): Intent {
            return super.createIntent(context, input)
                .putExtra("android.content.extra.SHOW_ADVANCED", true)
        }
    }
    override fun getAppIconIDs() = arrayListOf(
        R.mipmap.ic_launcher_red,
        R.mipmap.ic_launcher_pink,
        R.mipmap.ic_launcher_purple,
        R.mipmap.ic_launcher_deep_purple,
        R.mipmap.ic_launcher_indigo,
        R.mipmap.ic_launcher_blue,
        R.mipmap.ic_launcher_light_blue,
        R.mipmap.ic_launcher_cyan,
        R.mipmap.ic_launcher_teal,
        R.mipmap.ic_launcher,
        R.mipmap.ic_launcher_light_green,
        R.mipmap.ic_launcher_lime,
        R.mipmap.ic_launcher_yellow,
        R.mipmap.ic_launcher_amber,
        R.mipmap.ic_launcher_orange,
        R.mipmap.ic_launcher_deep_orange,
        R.mipmap.ic_launcher_brown,
        R.mipmap.ic_launcher_blue_grey,
        R.mipmap.ic_launcher_grey_black
    )

    override fun getAppLauncherName() = getString(R.string.fork_app_launcher_name)

    override fun getRepositoryName() = REPOSITORY_NAME
}
