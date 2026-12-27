package vn.hitechcloud.mail.features.settings

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.BuildConfig
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.BackupReview
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.GroupFootnote
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.PendingBackupImport
import vn.hitechcloud.mail.model.SettingsBackup
import vn.hitechcloud.mail.model.importSettingsBackup
import vn.hitechcloud.mail.model.importedSentence
import vn.hitechcloud.mail.model.makeSettingsBackup
import vn.hitechcloud.mail.model.reviewSettingsBackup
import vn.hitechcloud.mail.model.settingsBackupFileName
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Settings › Backup, as the Mac's (iOS: BackupGroup): Export… writes the engine's backup file
 * where the person picks (the system's document picker), Import… reads one (the system's
 * picker), shows what it would do ([BackupReviewSheet]) and imports it once confirmed. The
 * footnote says what the file holds until one is used, then how it went.
 */
@Composable
fun BackupGroup(model: AppModel, state: AppState) {
    val context = LocalContext.current
    val resources = context.resources
    val scope = rememberCoroutineScope()
    /** The backup waiting for the place it is saved to. */
    var exported by remember { mutableStateOf<SettingsBackup?>(null) }
    var pending by remember { mutableStateOf<PendingBackupImport?>(null) }
    /** How the last export or import went, in place of the footnote. */
    var outcome by rememberSaveable { mutableStateOf<String?>(null) }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(JSON)) { uri ->
        val backup = exported ?: return@rememberLauncherForActivityResult
        exported = null
        // Cancelled: nothing to say.
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            outcome = try {
                val name = withContext(Dispatchers.IO) {
                    val out = context.contentResolver.openOutputStream(uri, "wt") ?: throw FileNotFoundException(uri.toString())
                    out.use { it.write(backup.bytes) }
                    context.contentResolver.displayName(uri)
                }
                resources.getString(R.string.backup_saved_as, name ?: backup.name)
            } catch (error: Exception) {
                resources.getString(R.string.backup_could_not_save, backup.name, error.localizedMessage ?: error.javaClass.simpleName)
            }
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val name = withContext(Dispatchers.IO) { context.contentResolver.displayName(uri) } ?: uri.lastPathSegment.orEmpty()
            // Read on an engine thread, no more than the engine takes.
            pending = model.reviewSettingsBackup(name) {
                context.contentResolver.openInputStream(uri) ?: throw FileNotFoundException(name)
            }
        }
    }

    // Debug builds: the review of a sample backup, for screenshots (`--ez backupReview true`).
    LaunchedEffect(Unit) {
        if (!BuildConfig.DEBUG || !SettingsPage.showsBackupReview || pending != null) return@LaunchedEffect
        SettingsPage.showsBackupReview = false
        val review = BackupReview(listOf("luan@example.com"), listOf("team@example.com"), listOf("luan@gjokaj.dev"), filters = 3u, trashFilters = 1u)
        pending = PendingBackupImport(model.settingsBackupFileName(), ByteArray(0), review)
    }

    val busy = state.settings.isBackingUp
    SettingsHeader(stringResource(R.string.backup_header))
    GroupCard {
        ListRow(
            stringResource(R.string.backup_export),
            icon = HiTechCloudMailIcon.File,
            divider = false,
            enabled = !busy,
            onClick = {
                scope.launch {
                    val backup = model.makeSettingsBackup() ?: return@launch
                    exported = backup
                    exporter.launch(backup.name)
                }
            },
        )
        ListRow(stringResource(R.string.backup_import), icon = HiTechCloudMailIcon.Folder, enabled = !busy, onClick = { importer.launch(arrayOf(JSON)) })
    }
    GroupFootnote(outcome ?: stringResource(R.string.backup_footnote))

    pending?.let { shown ->
        BackupReviewSheet(shown, onDismiss = { pending = null }) {
            scope.launch {
                val done = model.importSettingsBackup(shown) ?: return@launch
                outcome = importedSentence(shown.name, done, ::listed).joinToString(" ") { it.resolve(resources) }
            }
        }
    }
}

/** A backup is JSON. */
private const val JSON = "application/json"

/** The name the person sees for a picked document, as its provider gives it; null without one. */
internal fun ContentResolver.displayName(uri: Uri): String? = try {
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
} catch (_: Exception) {
    null
}
