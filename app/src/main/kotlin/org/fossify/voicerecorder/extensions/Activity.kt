package org.fossify.voicerecorder.extensions

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import android.view.WindowManager
import androidx.core.net.toUri
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.dialogs.FilePickerDialog
import org.fossify.commons.extensions.createDocumentUriFromRootTree
import org.fossify.commons.extensions.createDocumentUriUsingFirstParentTreeUri
import org.fossify.commons.extensions.createFirstParentTreeUri
import org.fossify.commons.extensions.createFirstParentTreeUriUsingRootTree
import org.fossify.commons.extensions.deleteFile
import org.fossify.commons.extensions.getFirstParentLevel
import org.fossify.commons.extensions.getFirstParentPath
import org.fossify.commons.extensions.hasProperStoredFirstParentUri
import org.fossify.commons.extensions.humanizePath
import org.fossify.commons.extensions.internalStoragePath
import org.fossify.commons.extensions.isInDownloadDir
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.toFileDirItem
import org.fossify.commons.helpers.DAY_SECONDS
import org.fossify.commons.helpers.EXTERNAL_STORAGE_PROVIDER_AUTHORITY
import org.fossify.commons.helpers.MONTH_SECONDS
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.helpers.isRPlus
import org.fossify.commons.models.FileDirItem
import org.fossify.voicerecorder.R
import org.fossify.voicerecorder.activities.SimpleActivity
import org.fossify.voicerecorder.dialogs.StoragePermissionDialog
import org.fossify.voicerecorder.models.Recording
import java.io.File

fun Activity.setKeepScreenAwake(keepScreenOn: Boolean) {
    if (keepScreenOn) {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

fun BaseSimpleActivity.ensureStoragePermission(callback: (result: Boolean) -> Unit) {
    if (isRPlus() && !hasProperStoredFirstParentUri(config.saveRecordingsFolder)) {
        StoragePermissionDialog(this) {
            launchFolderPicker(config.saveRecordingsFolder) { newPath ->
                if (!newPath.isNullOrEmpty()) {
                    config.saveRecordingsFolder = newPath
                    callback(true)
                } else {
                    callback(false)
                }
            }
        }
    } else {
        callback(true)
    }
}

fun BaseSimpleActivity.launchFolderPicker(
    currentPath: String,
    callback: (newPath: String?) -> Unit
) {
    if (isRPlus() && this is SimpleActivity) {
        pickFolderSdk30(currentPath, callback)
        return
    }

    FilePickerDialog(
        activity = this,
        currPath = currentPath,
        pickFile = false,
        showFAB = true,
        showRationale = false
    ) { path ->
        handleSAFDialog(path) { grantedSAF ->
            if (!grantedSAF) {
                callback(null)
                return@handleSAFDialog
            }

            handleSAFDialogSdk30(path, showRationale = false) { grantedSAF30 ->
                if (!grantedSAF30) {
                    callback(null)
                    return@handleSAFDialogSdk30
                }

                callback(path)
            }
        }
    }
}

/**
 * On Android 11+ the built-in file browser can't see shared storage without extra permissions
 * (on GrapheneOS it only shows the "Android" folder), so let the user pick the folder with the
 * system picker instead. Commons accesses files through a grant for the top-level folder
 * (e.g. "Music" for "Music/Recordings"), so ask for that one too if a subfolder was picked.
 */
private fun SimpleActivity.pickFolderSdk30(
    currentPath: String,
    callback: (newPath: String?) -> Unit
) {
    val initialUri = try {
        createDocumentUriFromRootTree(currentPath)
    } catch (@Suppress("SwallowedException", "TooGenericExceptionCaught") e: RuntimeException) {
        null
    }

    launchSystemFolderPicker(initialUri) { treeUri ->
        if (treeUri == null) {
            callback(null)
            return@launchSystemFolderPicker
        }

        val path = getPathFromTreeUri(treeUri)
        if (path == null) {
            toast(R.string.choose_folder_on_device_storage, Toast.LENGTH_LONG)
            callback(null)
            return@launchSystemFolderPicker
        }

        val requiredTreeUri = createFirstParentTreeUri(path)
        when {
            isInDownloadDir(path) && getFirstParentLevel(path) == 0 -> {
                toast(R.string.choose_folder_outside_download, Toast.LENGTH_LONG)
                callback(null)
            }

            treeUri == requiredTreeUri -> {
                persistFolderAccess(treeUri)
                callback(path)
            }

            hasProperStoredFirstParentUri(path) -> callback(path)
            else -> requestTopLevelFolderAccess(path, requiredTreeUri, callback)
        }
    }
}

private fun SimpleActivity.requestTopLevelFolderAccess(
    path: String,
    requiredTreeUri: Uri,
    callback: (newPath: String?) -> Unit
) {
    val topLevelFolder = humanizePath(path.getFirstParentPath(this, getFirstParentLevel(path)))
    ConfirmationDialog(
        activity = this,
        message = getString(
            R.string.allow_access_to_top_level_folder,
            humanizePath(path),
            topLevelFolder
        ),
        positive = org.fossify.commons.R.string.ok,
        negative = org.fossify.commons.R.string.cancel
    ) {
        launchSystemFolderPicker(createFirstParentTreeUriUsingRootTree(path)) { grantedUri ->
            if (grantedUri == requiredTreeUri) {
                persistFolderAccess(grantedUri)
                callback(path)
            } else {
                if (grantedUri != null) {
                    toast(
                        getString(R.string.wrong_folder_selected, topLevelFolder),
                        Toast.LENGTH_LONG
                    )
                }
                callback(null)
            }
        }
    }
}

private fun Activity.persistFolderAccess(treeUri: Uri) {
    try {
        contentResolver.takePersistableUriPermission(
            treeUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
    } catch (@Suppress("SwallowedException") e: SecurityException) {
        toast(org.fossify.commons.R.string.unknown_error_occurred)
    }
}

private fun Activity.getPathFromTreeUri(treeUri: Uri): String? {
    if (treeUri.authority != EXTERNAL_STORAGE_PROVIDER_AUTHORITY) {
        return null
    }

    val documentId = DocumentsContract.getTreeDocumentId(treeUri)
    val storageId = documentId.substringBefore(':')
    val relativePath = documentId.substringAfter(':', "").trim('/')
    if (storageId.isEmpty() || relativePath.isEmpty()) {
        return null
    }

    val basePath = if (storageId == "primary") internalStoragePath else "/storage/$storageId"
    return "$basePath/$relativePath"
}

fun BaseSimpleActivity.deleteRecordings(
    recordingsToRemove: Collection<Recording>,
    callback: (success: Boolean) -> Unit
) {
    ensureBackgroundThread {
        if (isRPlus()) {
            val resolver = contentResolver
            recordingsToRemove.forEach {
                DocumentsContract.deleteDocument(resolver, it.path.toUri())
            }
        } else {
            recordingsToRemove.forEach {
                val fileDirItem = File(it.path).toFileDirItem(this)
                deleteFile(fileDirItem)
            }
        }

        callback(true)
    }
}

fun BaseSimpleActivity.trashRecordings(
    recordingsToMove: Collection<Recording>,
    callback: (success: Boolean) -> Unit
) = moveRecordings(
    recordingsToMove = recordingsToMove,
    sourceParent = config.saveRecordingsFolder,
    destinationParent = getOrCreateTrashFolder(),
    callback = callback
)

fun BaseSimpleActivity.restoreRecordings(
    recordingsToRestore: Collection<Recording>,
    callback: (success: Boolean) -> Unit
) = moveRecordings(
    recordingsToMove = recordingsToRestore,
    sourceParent = getOrCreateTrashFolder(),
    destinationParent = config.saveRecordingsFolder,
    callback = callback
)

fun BaseSimpleActivity.moveRecordings(
    recordingsToMove: Collection<Recording>,
    sourceParent: String,
    destinationParent: String,
    callback: (success: Boolean) -> Unit
) {
    if (isRPlus()) {
        moveRecordingsSAF(
            recordings = recordingsToMove,
            sourceParent = sourceParent,
            destinationParent = destinationParent,
            callback = callback
        )
    } else {
        moveRecordingsLegacy(
            recordings = recordingsToMove,
            sourceParent = sourceParent,
            destinationParent = destinationParent,
            callback = callback
        )
    }
}

private fun BaseSimpleActivity.moveRecordingsSAF(
    recordings: Collection<Recording>,
    sourceParent: String,
    destinationParent: String,
    callback: (success: Boolean) -> Unit
) {
    ensureBackgroundThread {
        val contentResolver = contentResolver
        val sourceParentDocumentUri = createDocumentUriUsingFirstParentTreeUri(sourceParent)
        val destinationParentDocumentUri =
            createDocumentUriUsingFirstParentTreeUri(destinationParent)

        ensureSAFDirectorySdk30(destinationParent)

        recordings.forEach { recording ->
            try {
                DocumentsContract.moveDocument(
                    contentResolver,
                    recording.path.toUri(),
                    sourceParentDocumentUri,
                    destinationParentDocumentUri
                )
            } catch (@Suppress("SwallowedException") e: IllegalStateException) {
                val sourceUri = recording.path.toUri()
                contentResolver.openInputStream(sourceUri)?.use { inputStream ->
                    val targetPath = File(destinationParent, recording.title).absolutePath
                    val targetUri = createDocumentFile(targetPath) ?: return@forEach
                    contentResolver.openOutputStream(targetUri)?.use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                    DocumentsContract.deleteDocument(contentResolver, sourceUri)
                }
            }
        }

        callback(true)
    }
}

private fun BaseSimpleActivity.moveRecordingsLegacy(
    recordings: Collection<Recording>,
    sourceParent: String,
    destinationParent: String,
    callback: (success: Boolean) -> Unit
) {
    copyMoveFilesTo(
        fileDirItems = recordings
            .map { File(it.path).toFileDirItem(this) }
            .toMutableList() as ArrayList<FileDirItem>,
        source = sourceParent,
        destination = destinationParent,
        isCopyOperation = false,
        copyPhotoVideoOnly = false,
        copyHidden = false
    ) {
        callback(true)
    }
}

fun BaseSimpleActivity.deleteTrashedRecordings() {
    deleteRecordings(getAllRecordings(trashed = true)) {}
}

fun BaseSimpleActivity.deleteExpiredTrashedRecordings() {
    if (
        config.useRecycleBin &&
        config.lastRecycleBinCheck < System.currentTimeMillis() - DAY_SECONDS * 1000
    ) {
        config.lastRecycleBinCheck = System.currentTimeMillis()
        ensureBackgroundThread {
            try {
                val recordingsToRemove = getAllRecordings(trashed = true)
                    .filter { it.timestamp < System.currentTimeMillis() - MONTH_SECONDS * 1000L }
                if (recordingsToRemove.isNotEmpty()) {
                    deleteRecordings(recordingsToRemove) {}
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
