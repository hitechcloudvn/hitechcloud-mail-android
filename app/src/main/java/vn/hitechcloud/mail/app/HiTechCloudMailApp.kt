package vn.hitechcloud.mail.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.app.regular.ComposeSheet
import vn.hitechcloud.mail.core.SnoozedThread
import vn.hitechcloud.mail.design.LocalAccountPhotos
import vn.hitechcloud.mail.design.LocalAccountStripes
import vn.hitechcloud.mail.design.LocalAvatarColors
import vn.hitechcloud.mail.design.LocalOwnAddresses
import vn.hitechcloud.mail.design.LocalSenderPictures
import vn.hitechcloud.mail.design.LocalSubjectOwnLine
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.engineColor
import vn.hitechcloud.mail.design.text
import vn.hitechcloud.mail.engine.MailError
import vn.hitechcloud.mail.features.addaccount.AddAccountSheet
import vn.hitechcloud.mail.features.compose.ComposeScreen
import vn.hitechcloud.mail.features.notifications.NotificationAskSheet
import vn.hitechcloud.mail.features.filters.FilterSheet
import vn.hitechcloud.mail.features.settings.SettingsSheet
import vn.hitechcloud.mail.features.welcome.WelcomeScreen
import vn.hitechcloud.mail.model.AddAccountStart
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.HeldSend
import vn.hitechcloud.mail.model.Phase
import vn.hitechcloud.mail.model.accountStripes
import vn.hitechcloud.mail.model.addAccount
import vn.hitechcloud.mail.model.closeAddAccount
import vn.hitechcloud.mail.model.dismissAlert
import vn.hitechcloud.mail.model.followNetwork
import vn.hitechcloud.mail.model.keepSystemContactsCurrent
import vn.hitechcloud.mail.model.learnContacts
import vn.hitechcloud.mail.model.leaveHeldSend
import vn.hitechcloud.mail.model.loadAccountPhotos
import vn.hitechcloud.mail.model.notNowNotifications
import vn.hitechcloud.mail.model.openHeldSend
import vn.hitechcloud.mail.model.ownAddresses
import vn.hitechcloud.mail.model.ownAddressesByAccount
import vn.hitechcloud.mail.model.retryUnreadable
import vn.hitechcloud.mail.model.saveHeldDrafts
import vn.hitechcloud.mail.model.scheduleSnoozeReturns
import vn.hitechcloud.mail.model.signIn
import vn.hitechcloud.mail.model.stayCurrent
import vn.hitechcloud.mail.model.stayOnTime
import vn.hitechcloud.mail.model.turnOnNotifications
import kotlinx.coroutines.launch

/**
 * The root: Welcome until there is an account, then the tabs or the large screens' columns
 * ([AdaptiveRoot]) (iOS: RootView); the
 * add-account sheet, 16 · Ask and alerts over them, and the mail kept current while it is in front.
 */
@Composable
fun HiTechCloudMailApp(model: AppModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val window = rememberWindowShape()
    // Settings › Appearance › Account colors: each account's colour for its rows in lists of
    // several accounts; none while it is off.
    val stripes = remember(state.accountColors, state.accounts) {
        if (!state.accountColors) {
            emptyMap()
        } else {
            accountStripes(state.accounts)
                .mapNotNull { (id, hex) -> engineColor(hex)?.let { id to it } }
                .toMap()
        }
    }

    CompositionLocalProvider(
        LocalSenderPictures provides model.pictures,
        LocalAvatarColors provides model.avatarColors,
        LocalAccountPhotos provides state.accountPictures.photos,
        LocalSubjectOwnLine provides (state.preferences?.subjectOwnLine ?: true),
        LocalAccountStripes provides stripes,
        LocalOwnAddresses provides remember(state.allAccounts) { state.ownAddressesByAccount },
    ) {
        Box(Modifier.fillMaxSize().background(HiTechCloudMailTheme.colors.bgList)) {
            when (state.phase) {
                // The launch: the list's background alone, as iOS's.
                Phase.Starting -> Unit
                Phase.Welcome -> WelcomeScreen(
                    isSigningIn = state.isSigningIn,
                    onSignIn = { model.signIn(it) },
                    onOtherAddress = { model.addAccount(AddAccountStart.OtherAddress) },
                    onGmail = { model.addAccount(AddAccountStart.Gmail) },
                    window = window,
                )
                // The tabs, or the foldable's and the tablet's columns, by the window's width.
                Phase.SignedIn -> AdaptiveRoot(model, state, window)
            }
        }
        // 04 · Compose, over the tabs as iOS's sheet: up from the bottom, and back down; on a
        // tablet, its centred page (ComposeSheetSizing).
        AnimatedContent(
            targetState = state.composer.takeIf { state.phase == Phase.SignedIn },
            contentKey = { it?.id },
            transitionSpec = { slideInVertically(tween(350)) { it } togetherWith slideOutVertically(tween(300)) { it } },
            label = "composer",
        ) { composer ->
            if (composer == null) return@AnimatedContent
            if (window.layout == AppLayout.Regular) {
                ComposeSheet(window.width, window.height) { ComposeScreen(model, state, composer) }
            } else {
                ComposeScreen(model, state, composer)
            }
        }
        FilterSheet(model, state, centred = window.layout == AppLayout.Regular, width = window.width, height = window.height)
        if (state.showsSettings) SettingsSheet(model, state, centred = window.layout == AppLayout.Regular, width = window.width, height = window.height)
    }
    state.addingAccount?.let { start -> AddAccount(model, start, state.isSigningIn) }
    if (state.notifications.isAsking) {
        NotificationAskSheet(
            onTurnOn = { model.turnOnNotifications() },
            onNotNow = { model.notNowNotifications() },
            centred = window.layout == AppLayout.Regular,
        )
    }
    state.alert?.let { error -> Alert(error) { model.dismissAlert() } }
    // Never over what is being written, which Open would put away.
    if (state.alert == null && state.composer == null) state.heldSends.firstOrNull()?.let { HeldSendDialog(it, model) }
    StayCurrent(model, state.phase, state.accountId, state.snoozes)
    KeepPictures(model, state)
    FollowNetwork(model, state)
}

/**
 * Whether the device has a network, followed while the app is started (`followNetwork`), and
 * threads that could not be loaded read again once the connection or the network is back
 * (iOS: RootView's Reading).
 */
@Composable
private fun FollowNetwork(model: AppModel, state: AppState) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { model.followNetwork() }
    }
    LaunchedEffect(state.isOffline) {
        if (state.isOffline) return@LaunchedEffect
        model.saveHeldDrafts()
        model.retryUnreadable()
    }
    LaunchedEffect(state.hasNetwork) {
        if (state.hasNetwork) model.retryUnreadable()
    }
}

/**
 * The accounts' pictures (as kept at once, then the provider asked once a run, when the
 * accounts change), senders' pictures that could not be asked for asked again once the app is
 * back in front or online, and the phone's contacts kept current while the app is in front
 * (never asking for access; nothing while Contacts is off).
 */
@Composable
private fun KeepPictures(model: AppModel, state: AppState) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val signedIn = state.phase == Phase.SignedIn
    LaunchedEffect(signedIn, state.accounts.map { it.id }) {
        if (signedIn) model.loadAccountPhotos()
    }
    LaunchedEffect(state.isOffline) {
        if (!state.isOffline) model.pictures.retry()
    }
    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { model.pictures.retry() }
    }
    LaunchedEffect(signedIn, state.ownAddresses, state.contacts.isOn) {
        if (!signedIn) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { model.keepSystemContactsCurrent() }
    }
}

/**
 * While the app is in front: everything brought up to date and kept so (`stayCurrent`,
 * started over when another account is shown), snoozes, the outbox and send later on time
 * (`stayOnTime`), the snoozes' returns scheduled again whenever the snoozes change, and
 * address suggestions learnt from mail a page at a time (`learnContacts`). All end when the app
 * leaves the front.
 */
@Composable
private fun StayCurrent(model: AppModel, phase: Phase, accountId: String?, snoozes: Map<String, List<SnoozedThread>>) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(phase, accountId) {
        if (phase != Phase.SignedIn) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { model.stayCurrent() }
    }
    LaunchedEffect(phase) {
        if (phase != Phase.SignedIn) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { model.stayOnTime() }
    }
    // Snoozed, unsnoozed or answered: the returns waiting for their time follow.
    LaunchedEffect(phase, snoozes) {
        if (phase == Phase.SignedIn) model.scheduleSnoozeReturns()
    }
    LaunchedEffect(phase) {
        if (phase != Phase.SignedIn) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { model.learnContacts() }
    }
}

/**
 * The add-account sheet: Material's, full height, as the iOS app's large sheet. Its handle
 * sits over the page, as iOS's drag indicator does, so the page's glow reaches the top.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAccount(model: AppModel, start: AddAccountStart, isSigningIn: Boolean) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { sheet.hide() }.invokeOnCompletion { model.closeAddAccount() }
    }
    ModalBottomSheet(
        onDismissRequest = { model.closeAddAccount() },
        sheetState = sheet,
        containerColor = HiTechCloudMailTheme.colors.surfaceRaised,
        contentColor = HiTechCloudMailTheme.colors.textPrimary,
        dragHandle = null,
    ) {
        Box(Modifier.fillMaxSize().statusBarsPadding()) {
            AddAccountSheet(model, start, isSigningIn, close)
            BottomSheetDefaults.DragHandle(
                Modifier.align(Alignment.TopCenter).offset(y = (-16).dp),
                color = HiTechCloudMailTheme.colors.textFaint,
            )
        }
    }
}

/**
 * A Send later message that was due and stayed here, as it cannot be protected as it asks: which,
 * why, and Open (when this phone can read its draft). Kept out of screenshots and Recents, as
 * its subject may be one that was to be encrypted.
 */
@Composable
private fun HeldSendDialog(held: HeldSend, model: AppModel) {
    val colors = HiTechCloudMailTheme.colors
    val subject = held.subject.trim()
    val named = if (subject.isEmpty()) stringResource(R.string.a_message) else stringResource(R.string.quoted_subject, subject)
    AlertDialog(
        onDismissRequest = { model.leaveHeldSend(held) },
        confirmButton = {
            if (held.problem != null) {
                TextButton({ model.openHeldSend(held) }) { Text(stringResource(R.string.open), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent) }
            }
        },
        dismissButton = {
            TextButton({ model.leaveHeldSend(held) }) {
                Text(stringResource(if (held.problem != null) R.string.not_now else R.string.ok), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent)
            }
        },
        title = { Text(stringResource(R.string.was_not_sent, named), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary) },
        text = { Text(held.why.text() + " " + stringResource(R.string.it_is_in_drafts), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary) },
        containerColor = colors.surfaceRaised,
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
    )
}

/** What the person did that failed: the error's title and words, and OK. */
@Composable
private fun Alert(error: MailError, onDismiss: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onDismiss) { Text(stringResource(R.string.ok), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent) }
        },
        title = { Text(stringResource(error.title), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary) },
        text = { Text(error.words.text(), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary) },
        containerColor = colors.surfaceRaised,
    )
}
