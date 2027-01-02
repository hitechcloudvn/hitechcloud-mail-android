package vn.hitechcloud.mail.features.thread

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import vn.hitechcloud.mail.design.ThreadAnswerBarHeight
import vn.hitechcloud.mail.design.ThreadAnswerBar
import vn.hitechcloud.mail.design.BarIconButton
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import vn.hitechcloud.mail.BuildConfig
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.app.SealedAttachments
import vn.hitechcloud.mail.core.AttachmentInfo
import vn.hitechcloud.mail.core.Authenticity
import vn.hitechcloud.mail.core.MailMessage
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.MessageBin
import vn.hitechcloud.mail.core.MessageSecurity
import vn.hitechcloud.mail.core.Unsubscribe
import vn.hitechcloud.mail.design.BarAction
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.LabelPill
import vn.hitechcloud.mail.design.LoadingLines
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.UrgentMark
import vn.hitechcloud.mail.design.engineColor
import vn.hitechcloud.mail.design.text
import vn.hitechcloud.mail.engine.MailError
import vn.hitechcloud.mail.features.gatekeeper.GatekeeperQuestion
import vn.hitechcloud.mail.features.labels.LabelsSheet
import vn.hitechcloud.mail.features.mailboxes.SenderCategoryDialog
import vn.hitechcloud.mail.features.mailboxes.icon
import vn.hitechcloud.mail.features.mailboxes.title
import vn.hitechcloud.mail.features.snooze.SnoozeSheet
import vn.hitechcloud.mail.features.thread.web.MailNavigation
import vn.hitechcloud.mail.model.Answer
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.filterSource
import vn.hitechcloud.mail.model.newFilterLike
import vn.hitechcloud.mail.model.CalendarInvite
import vn.hitechcloud.mail.model.DeleteOutcome
import vn.hitechcloud.mail.model.HandedFile
import vn.hitechcloud.mail.model.KEY_FILE_LIMIT
import vn.hitechcloud.mail.model.LabelRequest
import vn.hitechcloud.mail.model.OpenedThread
import vn.hitechcloud.mail.model.RelatedMail
import vn.hitechcloud.mail.model.SenderWords
import vn.hitechcloud.mail.model.SettingsOpening
import vn.hitechcloud.mail.model.ThreadKey
import vn.hitechcloud.mail.model.addAttachedKey
import vn.hitechcloud.mail.model.allowImages
import vn.hitechcloud.mail.model.alwaysLoadChoices
import vn.hitechcloud.mail.model.alwaysLoadImages
import vn.hitechcloud.mail.model.attachmentFile
import vn.hitechcloud.mail.model.avatarColorAddress
import vn.hitechcloud.mail.model.bin
import vn.hitechcloud.mail.model.blockSenderOf
import vn.hitechcloud.mail.model.canReportSpam
import vn.hitechcloud.mail.model.canSnooze
import vn.hitechcloud.mail.model.deleteForever
import vn.hitechcloud.mail.model.findRelated
import vn.hitechcloud.mail.model.flipReaderImages
import vn.hitechcloud.mail.model.functions
import vn.hitechcloud.mail.model.gmailUrl
import vn.hitechcloud.mail.model.grantFullAccessThenDelete
import vn.hitechcloud.mail.model.hasLabels
import vn.hitechcloud.mail.model.id
import vn.hitechcloud.mail.model.isBlocked
import vn.hitechcloud.mail.model.isInDrafts
import vn.hitechcloud.mail.model.isHiTechCloudMailLink
import vn.hitechcloud.mail.model.isOwnAddress
import vn.hitechcloud.mail.model.keepUnread
import vn.hitechcloud.mail.model.labelColor
import vn.hitechcloud.mail.model.labelNames
import vn.hitechcloud.mail.model.loadCategories
import vn.hitechcloud.mail.model.loadKeys
import vn.hitechcloud.mail.model.loadMessages
import vn.hitechcloud.mail.model.loadsImages
import vn.hitechcloud.mail.model.markDoneFromThread
import vn.hitechcloud.mail.model.messageLink
import vn.hitechcloud.mail.model.moveToInbox
import vn.hitechcloud.mail.model.open
import vn.hitechcloud.mail.model.openMailto
import vn.hitechcloud.mail.model.openMessageLink
import vn.hitechcloud.mail.model.openSettings
import vn.hitechcloud.mail.model.outsideInbox
import vn.hitechcloud.mail.model.ownAddresses
import vn.hitechcloud.mail.model.ownAddressesByAccount
import vn.hitechcloud.mail.model.readerImagesShown
import vn.hitechcloud.mail.model.readerLoadsImages
import vn.hitechcloud.mail.model.remoteImage
import vn.hitechcloud.mail.model.removeAttachmentFiles
import vn.hitechcloud.mail.model.replyAllReachesOthers
import vn.hitechcloud.mail.model.reportSpam
import vn.hitechcloud.mail.model.showAlert
import vn.hitechcloud.mail.model.shownFrom
import vn.hitechcloud.mail.model.shownSubject
import vn.hitechcloud.mail.model.showsOriginal
import vn.hitechcloud.mail.model.snooze
import vn.hitechcloud.mail.model.sortsSender
import vn.hitechcloud.mail.model.startAnswer
import vn.hitechcloud.mail.model.startUnsubscribe
import vn.hitechcloud.mail.model.switchView
import vn.hitechcloud.mail.model.toggleStar
import vn.hitechcloud.mail.model.trash
import vn.hitechcloud.mail.model.unblockSenderOf
import vn.hitechcloud.mail.model.waitingName
import vn.hitechcloud.mail.model.waitingRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 03 · Thread: Back, Done, Trash, Mark as unread and More at the top, the subject with its Star,
 * then the labels, who is on it, earlier messages folded and the latest in full (it folds too),
 * and Reply, Reply all and Forward at the foot. Opening it reads its messages and marks it read as Preferences say; links
 * show their address before they leave the app. Done, trashed or snoozed from here, it closes
 * ([onGone], else [onBack]). (iOS: ThreadView.)
 *
 * Opened from Gatekeeper, [onAnswer] takes the answer about its sender: the question is above the
 * subject for as long as they wait, and Block sender is that Block.
 *
 * On a foldable, [leading] takes Back's place (the button that hides the list). Beside the
 * list on a tablet, [column] is its top bar instead (iOS: ThreadColumn's toolbar), the subject
 * leads the page, and [LocalThreadLayout] keeps the text to a readable width; [snoozing] is
 * the column's, for the keyboard's Snooze.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThreadScreen(
    model: AppModel,
    state: AppState,
    key: ThreadKey,
    leading: (@Composable () -> Unit)? = null,
    column: ThreadColumnBar? = null,
    snoozing: MutableState<Boolean> = remember { mutableStateOf(false) },
    onGone: (() -> Unit)? = null,
    onAnswer: ((accept: Boolean) -> Unit)? = null,
    onBack: () -> Unit,
) {
    val colors = HiTechCloudMailTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val row = state.thread(key)
    // Who waits for an answer, while they do.
    val asked = if (onAnswer != null) state.waitingRow(key) else null
    val opened = state.opened[key]
    val untitled = stringResource(R.string.untitled)
    val subject = shownSubject(row?.subject.orEmpty(), untitled)
    var wasShown by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(false) }
    val layout = LocalThreadLayout.current
    // A tapped web link, waiting for the person to open it, and its whole address.
    var link by remember { mutableStateOf<LinkConfirmation?>(null) }
    var fullLink by remember { mutableStateOf<String?>(null) }
    val accessibility = LocalDensity.current.fontScale >= ACCESSIBILITY_FONT_SCALE
    val availableHeight = LocalConfiguration.current.screenHeightDp.toFloat()
    var unsubscribePage by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf(false) }
    var needsAccess by remember { mutableStateOf(false) }
    var showingAside by remember { mutableStateOf(false) }
    // Earlier messages opened in full: the unread ones at first (`Folding.opening`).
    var expanded by remember { mutableStateOf(setOf<String>()) }
    // The thread whose unread messages `expanded` was opened on, once its messages came.
    var openedOn by remember { mutableStateOf<ThreadKey?>(null) }
    var latestFolded by remember { mutableStateOf(false) }
    // A long conversation's hidden middle was shown (Folding.hidden).
    var revealedMiddle by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(setOf<String>()) }
    var labelling by remember { mutableStateOf<LabelRequest?>(null) }
    var sortingSender by remember { mutableStateOf(false) }
    LaunchedEffect(key.accountId) { if (key.accountId !in state.categories) model.loadCategories(key.accountId) }
    // A calendar invitation's event, shown before it goes to the calendar app.
    var adding by remember { mutableStateOf<PendingInvite?>(null) }

    LaunchedEffect(key) { model.open(key) }
    // Opens on what is new, once: reading it does not fold it again.
    LaunchedEffect(key, opened?.messages.isNullOrEmpty()) {
        val messages = opened?.messages?.ifEmpty { null } ?: return@LaunchedEffect
        if (openedOn == key) return@LaunchedEffect
        openedOn = key
        expanded = expanded + Folding.opening(messages)
    }
    DisposableEffect(key) { onDispose { model.removeAttachmentFiles(key) } }
    // Done, trashed or snoozed from here: the thread has left the mailbox. (Before it was
    // shown, it is still being listed.)
    LaunchedEffect(row == null) {
        if (row != null) wasShown = true
        else if (wasShown && !left) {
            left = true
            (onGone ?: onBack)()
        }
    }

    fun follow(url: String) {
        if (isHiTechCloudMailLink(url)) {
            model.openMessageLink(url)
            return
        }
        if (!MailNavigation.leavesApp(url)) return
        if (url.startsWith("mailto:", ignoreCase = true)) {
            model.openMailto(url)
            return
        }
        val confirmation = LinkConfirmation(url, accessibility, availableHeight)
        if (confirmation.opensFullLinkDirectly) fullLink = url else link = confirmation
    }
    fun file(attachment: AttachmentInfo, use: (HandedFile) -> Unit) {
        if (attachment.attachmentId in downloading) return
        downloading = downloading + attachment.attachmentId
        scope.launch {
            val written = model.attachmentFile(attachment, key)
            downloading = downloading - attachment.attachmentId
            written?.let(use)
        }
    }
    val inTrash = state.outsideInbox(key) == Mailbox.Trash
    fun trashOrDelete() {
        // In Trash it is for good, so it asks first, as the menu does.
        if (inTrash) deleting = true else scope.launch { model.trash(key) }
    }

    Box(Modifier.fillMaxSize().background(colors.bgList)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            val more: @Composable (() -> Unit) -> Unit = { close ->
                More(
                    model = model, state = state, key = key, thread = opened, close = close,
                    unsubscribe = { unsubscribe(it, model, key, ::follow) { page -> unsubscribePage = page } },
                    openInBrowser = { browse(context, it) },
                    delete = { deleting = true },
                    trash = { scope.launch { model.trash(key) } },
                    reportSpam = { scope.launch { model.reportSpam(key) } },
                    label = { labelling = LabelRequest(key, it) },
                    sortSender = { sortingSender = true },
                    snooze = { snoozing.value = true }.takeIf { column == null && state.canSnooze(key) },
                    blockSender = { if (asked != null && onAnswer != null) onAnswer(false) else model.blockSenderOf(key) },
                )
            }
            if (column != null) {
                ColumnHeader(
                    bar = column,
                    actions = listOf(
                        BarAction(HiTechCloudMailIcon.Done, stringResource(R.string.done)) { scope.launch { model.markDoneFromThread(key) } },
                        BarAction(HiTechCloudMailIcon.Clock, stringResource(R.string.snooze)) { snoozing.value = true }.takeIf { state.canSnooze(key) },
                        BarAction(HiTechCloudMailIcon.Reply, stringResource(R.string.reply)) { model.startAnswer(Answer.Reply, key) },
                        // Only once the latest message shows there is someone else to answer;
                        // More has it otherwise.
                        BarAction(HiTechCloudMailIcon.ReplyAll, stringResource(R.string.reply_all)) { model.startAnswer(Answer.ReplyAll, key) }
                            .takeIf { state.replyAllReachesOthers(key) == true },
                        BarAction(HiTechCloudMailIcon.Forward, stringResource(R.string.forward)) { model.startAnswer(Answer.Forward, key) },
                    ).filterNotNull().takeIf { row != null }.orEmpty(),
                    starred = row?.starred == true,
                    onStar = { scope.launch { model.toggleStar(key) } },
                    more = more,
                )
            } else Header(
                onBack = onBack,
                leading = leading,
                actions = listOf(
                    BarAction(HiTechCloudMailIcon.Done, stringResource(R.string.done)) { scope.launch { model.markDoneFromThread(key) } },
                    BarAction(HiTechCloudMailIcon.Trash, stringResource(if (inTrash) R.string.delete_forever else R.string.move_to_trash), ::trashOrDelete),
                    // Back on the list, where it is unread again.
                    BarAction(HiTechCloudMailIcon.MailDot, stringResource(R.string.mark_as_unread)) {
                        model.keepUnread(key)
                        (onGone ?: onBack)()
                    },
                ).takeIf { row != null }.orEmpty(),
                more = more,
            )
            // The text in a column of its own, as wide as the layout lets it be, centred.
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            Column(
                Modifier
                    .then(layout.maxWidth?.let { Modifier.widthIn(max = it) } ?: Modifier)
                    .fillMaxWidth()
                    .padding(horizontal = layout.margin)
                    .padding(
                        top = layout.top,
                        bottom = 24.dp + when {
                            layout.hasActionBar -> ThreadAnswerBarHeight
                            column?.bottom != null -> QuickReplyMeasures.height
                            else -> 0.dp
                        },
                    )
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(ThreadLayout.spacing),
            ) {
                if (row == null) return@Column
                if (asked != null && onAnswer != null) GatekeeperQuestion(asked.waitingName, onAnswer)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (row.urgent) UrgentMark(Modifier.padding(top = 12.dp), size = 20.dp)
                    Text(
                        subject,
                        style = HiTechCloudMailTextStyle.Subject.style,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f).padding(top = 8.dp).semantics { heading() },
                    )
                    // Beside the list, the star is in the column's bar.
                    if (column == null) {
                        BarIconButton(
                            HiTechCloudMailIcon.Star,
                            stringResource(if (row.starred) R.string.unstar else R.string.star),
                            { scope.launch { model.toggleStar(key) } },
                            modifier = Modifier.offset(x = 11.dp),
                            tint = if (row.starred) colors.accentAmber else colors.textTertiary,
                            selected = row.starred,
                        )
                    }
                }
                val labels = state.labelNames(row, key.accountId)
                if (labels.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (name in labels) LabelPill(name, dot = engineColor(state.labelColor(name, key.accountId)) ?: colors.accent)
                    }
                }
                val thread = (opened ?: OpenedThread(row)).let { if (showingAside) it.withAside else it }
                val mine = state.ownAddresses.map { it.lowercase() }.toSet()
                Participants(
                    thread.participants, maxOf(row.messageCount.toInt(), thread.messages.size), mine,
                    authenticity = thread::senderAuthenticity, ownCopy = thread::wroteOwnCopy,
                )
                AsideLine(opened, state.bin(openedIn = key), showingAside) { showingAside = !showingAside }
                Messages(
                    model = model, state = state, key = key, thread = thread,
                    expanded = expanded, latestFolded = latestFolded, downloading = downloading,
                    revealedMiddle = revealedMiddle, revealMiddle = { revealedMiddle = true },
                    setOpen = { message, open ->
                        if (message.id == thread.latest?.id) latestFolded = !open
                        else expanded = if (open) expanded + message.id else expanded - message.id
                    },
                    follow = ::follow,
                    openFile = { attachment -> file(attachment) { openFile(context, it, attachment.mime) } },
                    shareFile = { attachment -> file(attachment) { shareFile(context, it, attachment.mime) } },
                    // A calendar invitation: its event in Add to Calendar first, then the calendar
                    // app's new event, filled from it; a file with no event in it opens as any other.
                    addToCalendar = { attachment ->
                        file(attachment) { written ->
                            scope.launch {
                                val invite = withContext(Dispatchers.IO) { CalendarInvite.read(written) }
                                if (invite == null) openFile(context, written, attachment.mime)
                                else adding = PendingInvite(invite, written, attachment.mime)
                            }
                        }
                    },
                )
            }
            }
        }
        if (row != null && column != null) {
            column.bottom?.let { bottom -> Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) { bottom() } }
        }
        if (row != null && layout.hasActionBar) {
            ThreadAnswerBar(
                actions = listOf(
                    BarAction(HiTechCloudMailIcon.Reply, stringResource(R.string.reply)) { model.startAnswer(Answer.Reply, key) },
                    // Only once the latest message shows there is someone else to answer; More has it otherwise.
                    BarAction(HiTechCloudMailIcon.ReplyAll, stringResource(R.string.reply_all)) { model.startAnswer(Answer.ReplyAll, key) }
                        .takeIf { state.replyAllReachesOthers(key) == true },
                    BarAction(HiTechCloudMailIcon.Forward, stringResource(R.string.forward)) { model.startAnswer(Answer.Forward, key) },
                ).filterNotNull(),
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    if (snoozing.value) {
        SnoozeSheet(subject = subject, functions = model.functions, onDismiss = { snoozing.value = false }) { untilMs, onlyIfNoReply ->
            scope.launch { model.snooze(key, untilMs, onlyIfNoReply) }
        }
    }
    link?.let { confirmation ->
        LinkDialog(
            confirmation,
            open = { browse(context, confirmation.url) },
            copyLink = { copy(context, confirmation.url) },
            fullLink = { fullLink = confirmation.url },
            dismiss = { link = null },
        )
    }
    adding?.let { pending ->
        AddToCalendarSheet(
            pending.invite,
            add = { if (!addToCalendar(context, pending.invite)) openFile(context, pending.file, pending.mime) },
            onDismiss = { adding = null },
        )
    }
    fullLink?.let { url ->
        FullLinkSheet(url, open = { browse(context, url) }, copyLink = { copy(context, url) }, onDismiss = { fullLink = null })
    }
    unsubscribePage?.let { url ->
        UnsubscribeDialog(MailNavigation.shownHost(url), open = { browse(context, url) }, dismiss = { unsubscribePage = null })
    }
    if (deleting) {
        DeleteForeverDialog(
            confirm = { scope.launch { if (model.deleteForever(key) == DeleteOutcome.NeedsFullAccess) needsAccess = true } },
            dismiss = { deleting = false },
        )
    }
    if (sortingSender) SenderCategoryDialog(model, key) { sortingSender = false }
    labelling?.let { request ->
        LabelsSheet(
            model = model,
            state = state,
            request = request,
            onDismiss = { labelling = null },
            onMoveToInbox = { scope.launch { model.moveToInbox(key) } },
        )
    }
    if (needsAccess) FullAccessDialog(grant = { model.grantFullAccessThenDelete(key) { needsAccess = true } }, dismiss = { needsAccess = false })
}

/** Back (or [leading] in its place), then what can be done to the thread ([actions]) and More. */
@Composable
private fun Header(
    onBack: () -> Unit,
    leading: (@Composable () -> Unit)?,
    actions: List<BarAction>,
    more: @Composable (close: () -> Unit) -> Unit,
) {
    val colors = HiTechCloudMailTheme.colors
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) leading() else BarIconButton(HiTechCloudMailIcon.Back, stringResource(R.string.back), onBack)
        Spacer(Modifier.weight(1f))
        for (action in actions) BarIconButton(action.icon, action.label, action.run)
        Box {
            BarIconButton(HiTechCloudMailIcon.More, stringResource(R.string.more), { menu = true })
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = colors.surfaceRaised) {
                more { menu = false }
            }
        }
    }
}

/** The More menu, as the iOS app's: answers, Mark as unread, the view, Unsubscribe, then where it goes. */
@Composable
private fun More(
    model: AppModel,
    state: AppState,
    key: ThreadKey,
    thread: OpenedThread?,
    close: () -> Unit,
    unsubscribe: (String) -> Unit,
    openInBrowser: (String) -> Unit,
    delete: () -> Unit,
    trash: () -> Unit,
    reportSpam: () -> Unit,
    label: (LabelRequest.Mode) -> Unit,
    sortSender: () -> Unit,
    snooze: (() -> Unit)?,
    blockSender: () -> Unit,
) {
    val colors = HiTechCloudMailTheme.colors
    val scope = rememberCoroutineScope()
    @Composable
    fun item(title: Int, icon: HiTechCloudMailIcon, destructive: Boolean = false, run: () -> Unit) {
        val tint = if (destructive) colors.accentRose else colors.textPrimary
        DropdownMenuItem(
            text = { Text(stringResource(title), style = HiTechCloudMailTextStyle.Body.style, color = tint) },
            leadingIcon = { Icon(icon, size = 18.dp, tint = tint) },
            onClick = {
                close()
                run()
            },
        )
    }
    // The phone has Mark as unread, Star and Trash on the page already.
    val isPhone = LocalThreadLayout.current.hasActionBar
    if (snooze != null) item(R.string.snooze, HiTechCloudMailIcon.Clock, run = snooze)
    // Until the latest message says whom it reaches: Reply all is beside Reply, or not there, after that.
    if (state.replyAllReachesOthers(key) == null) {
        item(R.string.reply_all, HiTechCloudMailIcon.ReplyAll) { model.startAnswer(Answer.ReplyAll, key) }
    }
    // The latest message as it arrived, an .eml; Forward itself is in the action bar.
    item(R.string.forward_as_attachment, HiTechCloudMailIcon.Clip) { model.startAnswer(Answer.ForwardAsAttachment, key) }
    if (!isPhone) item(R.string.mark_as_unread, HiTechCloudMailIcon.Mail) { model.keepUnread(key) }
    // Mailboxes: Label (where labels are not folders), Move to, Star, Block sender.
    if (state.account(key.accountId)?.kind?.hasLabels != false) {
        item(R.string.label_action, HiTechCloudMailIcon.Tag) { label(LabelRequest.Mode.Label) }
    }
    item(R.string.move_to, HiTechCloudMailIcon.Folder) { label(LabelRequest.Mode.Move) }
    if (state.sortsSender(key)) item(R.string.always_show_in, HiTechCloudMailIcon.Inbox, run = sortSender)
    if (state.filterSource(key) != null) item(R.string.filters_like_this, HiTechCloudMailIcon.Sort) { model.newFilterLike(key) }
    val starred = state.thread(key)?.starred == true
    if (!isPhone) item(if (starred) R.string.remove_star else R.string.star, HiTechCloudMailIcon.Star) { scope.launch { model.toggleStar(key) } }
    HorizontalDivider(color = colors.borderSubtle)
    if (state.isBlocked(key)) {
        item(R.string.unblock_sender, HiTechCloudMailIcon.Ban) { model.unblockSenderOf(key) }
    } else {
        item(R.string.block_sender, HiTechCloudMailIcon.Ban, destructive = true, run = blockSender)
    }
    val latest = thread?.latest
    if (latest?.html != null) {
        if (state.showsOriginal(latest)) {
            item(R.string.switch_to_reader, HiTechCloudMailIcon.List) { model.switchView(latest) }
        } else {
            item(R.string.switch_to_original, HiTechCloudMailIcon.News) { model.switchView(latest) }
        }
    }
    thread?.messages?.lastOrNull { it.unsubscribe != null }?.unsubscribe?.let { link ->
        item(R.string.unsubscribe, HiTechCloudMailIcon.Ban) { unsubscribe(link) }
    }
    // Find related: the thread's subject (a person's are in the message's details).
    val subject = state.thread(key)?.subject.orEmpty()
    if (RelatedMail.Subject.query(null, subject) != null) {
        HorizontalDivider(color = colors.borderSubtle)
        item(RelatedMail.Subject.title, RelatedMail.Subject.icon) { model.findRelated(RelatedMail.Subject, key) }
    }
    HorizontalDivider(color = colors.borderSubtle)
    val outside = state.outsideInbox(key)
    if (outside != null) item(R.string.move_to_inbox, HiTechCloudMailIcon.Inbox) { scope.launch { model.moveToInbox(key) } }
    val context = LocalContext.current
    item(R.string.copy_hitechcloud_mail_link, HiTechCloudMailIcon.Copy) { scope.launch { model.messageLink(key)?.let { copyLink(context, model, it) } } }
    state.gmailUrl(key)?.let { url -> item(R.string.open_in_gmail, HiTechCloudMailIcon.Link) { openInBrowser(url) } }
    if (isPhone) {
        // In the bar.
    } else if (outside == Mailbox.Trash) {
        item(R.string.delete_forever, HiTechCloudMailIcon.Trash, destructive = true, run = delete)
    } else {
        item(R.string.move_to_trash, HiTechCloudMailIcon.Trash, destructive = true, run = trash)
    }
    if (state.canReportSpam(key)) item(R.string.report_spam, HiTechCloudMailIcon.Ban, destructive = true, run = reportSpam)
}

/**
 * The conversation: each message one view, folded to a line or open, between hairlines. A long
 * conversation's middle is one line until it is tapped ([HiddenMessages]).
 */
@Composable
private fun Messages(
    model: AppModel,
    state: AppState,
    key: ThreadKey,
    thread: OpenedThread,
    expanded: Set<String>,
    latestFolded: Boolean,
    downloading: Set<String>,
    revealedMiddle: Boolean,
    revealMiddle: () -> Unit,
    setOpen: (MailMessage, Boolean) -> Unit,
    follow: (String) -> Unit,
    openFile: (AttachmentInfo) -> Unit,
    shareFile: (AttachmentInfo) -> Unit,
    addToCalendar: (AttachmentInfo) -> Unit,
) {
    val colors = HiTechCloudMailTheme.colors
    if (thread.latest == null) {
        if (key in state.unreadable) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.could_not_load_message), style = HiTechCloudMailTextStyle.Reading.style, color = colors.textSecondary)
                state.unreadableReasons[key]?.let { reason ->
                    // The engine's words, made to be shown: what to do about it.
                    SelectionContainer {
                        Text(reason.text(), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary)
                    }
                }
                val scope = rememberCoroutineScope()
                OutlinedButton(
                    onClick = { scope.launch { model.loadMessages(key) } },
                    border = BorderStroke(1.dp, colors.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accent),
                ) {
                    Text(stringResource(R.string.try_again), style = HiTechCloudMailTextStyle.SubheadMedium.style)
                }
            }
        } else {
            // The messages are coming: a few lines in their place.
            LoadingLines(stringResource(R.string.loading_message))
        }
        return
    }
    val words = SenderWords(
        me = stringResource(R.string.sender_me),
        draft = stringResource(R.string.draft),
        unknownSender = stringResource(R.string.unknown_sender),
    )
    val functions = model.functions
    val context = LocalContext.current
    var coloring by remember(key) { mutableStateOf<MailMessage?>(null) }
    coloring?.let { message ->
        AvatarColorSheet(
            model, message, avatarColorAddress(
                message.from.address, vouched = message.ownCopy || message.authenticity == Authenticity.PASS, own = state.ownAddressesByAccount,
            ),
        ) { coloring = null }
    }
    var explained by remember(key) { mutableStateOf<MessageSecurity?>(null) }
    explained?.let { security -> SecuritySheet(model, security) { explained = null } }
    // A key attached: Add key is offered to an account that writes encrypted itself, until it is added.
    val holdsKeyFile = thread.messages.any { message -> message.attachments.any { functions.isOpenpgpKeyFile(it.mime) } }
    LaunchedEffect(key.accountId, holdsKeyFile) { if (holdsKeyFile) model.loadKeys(key.accountId) }
    val canAddKeys = state.accountKeys[key.accountId]?.security?.hasOpenpgpKey == true
    val addedKeys = remember(key) { mutableStateListOf<String>() }
    var addingKey by remember(key) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val actions = remember(model, key, canAddKeys) {
        MessageActions(
            showSecurity = { explained = it.security },
            compareKey = { model.openSettings(SettingsOpening.Key(it)) },
            openAccountSecurity = { model.openSettings(SettingsOpening.Security(key.accountId)) },
            isKey = { functions.isOpenpgpKeyFile(it.mime) },
            offersKey = {
                canAddKeys && functions.isOpenpgpKeyFile(it.mime) && it.size <= KEY_FILE_LIMIT.toULong() && "${it.messageId}/${it.attachmentId}" !in addedKeys
            },
            addKey = { file ->
                if (!addingKey) {
                    addingKey = true
                    scope.launch {
                        try {
                            if (model.addAttachedKey(file, key.accountId)) addedKeys += "${file.messageId}/${file.attachmentId}"
                        } finally {
                            addingKey = false
                        }
                    }
                }
            },
            fetch = { model.remoteImage(it) },
            open = follow,
            loadImages = { model.allowImages(it) },
            alwaysLoad = { source, message -> model.alwaysLoadImages(source, message, key) },
            openFile = openFile,
            shareFile = shareFile,
            addToCalendar = addToCalendar,
            isOwn = { model.state.value.isOwnAddress(it) },
            findRelated = { related, person -> model.findRelated(related, key, person) },
            avatarColor = { message ->
                if (!message.hasAvatarColor || model.pictures.isShown(message.from.address, message.authenticity, message.ownCopy)) null else ({ coloring = message })
            },
            copyLink = { message -> functions.messageLink(message.messageId)?.let { { copyLink(context, model, it) } } },
            flipReaderImages = { model.flipReaderImages(key) },
        )
    }
    val open = Folding.open(thread.messages, expanded, latestFolded)
    val hidden = thread.messages.slice(Folding.hidden(thread.messages, open, revealedMiddle))
    val shown = Folding.ordered(thread.messages, state.readingOptions.newestFirst)
    val entries = entries(shown, hidden)
    val drafts = state.isInDrafts(key)
    fun isOpen(entry: Entry) = entry is Entry.Message && entry.message.id in open
    Column {
        entries.forEachIndexed { index, entry ->
            val entryOpen = isOpen(entry)
            val afterOpen = index > 0 && isOpen(entries[index - 1])
            val beforeLine = index + 1 < entries.size && !isOpen(entries[index + 1])
            if (index > 0 && (entryOpen || afterOpen)) Spacer(Modifier.height(18.dp))
            if (!entryOpen) HorizontalDivider(color = colors.borderSubtle)
            when (entry) {
                is Entry.Hidden -> HiddenMessages(entry.messages, revealMiddle)
                is Entry.Message -> {
                    val message = entry.message
                    MessageView(
                        message = message,
                        sender = shownFrom(message.from, state.ownAddresses, drafts, words),
                        reading = MessageReading(
                            showsOriginal = state.showsOriginal(message),
                            loadsImages = state.loadsImages(message, key, functions),
                            imageChoices = state.alwaysLoadChoices(message, key, functions),
                            textScale = state.readingOptions.textScale,
                            darkEmails = state.readingOptions.darkEmails,
                            readerShowsImages = state.readerImagesShown(key),
                            readerLoadsImages = state.readerLoadsImages(message, key, functions),
                            readerImagesSetting = state.readingOptions.readerImages,
                            attachmentsAbove = state.readingOptions.attachmentsAbove,
                        ),
                        actions = actions,
                        downloading = downloading,
                        isOpen = entryOpen,
                        toggle = if (Folding.folds(thread.messages)) ({ setOpen(message, !entryOpen) }) else null,
                        // A short conversation's folded messages are laid out ahead, so they
                        // open at once; a long one's as they are opened.
                        preloads = thread.messages.size <= PRELOADED_MESSAGES,
                    )
                }
            }
            // The line after the last of a run closes it.
            if (!entryOpen && !beforeLine) HorizontalDivider(color = colors.borderSubtle)
        }
    }
}

/** A place in the conversation: a message, or the line its hidden middle folds into. */
private sealed interface Entry {
    data class Message(val message: MailMessage) : Entry
    data class Hidden(val messages: List<MailMessage>) : Entry
}

/** The messages as shown, the hidden ones as one line where the first of them would be. */
private fun entries(shown: List<MailMessage>, hidden: List<MailMessage>): List<Entry> {
    val ids = hidden.map { it.id }.toSet()
    val entries = mutableListOf<Entry>()
    for (message in shown) {
        if (message.id !in ids) entries.add(Entry.Message(message))
        else if (entries.none { it is Entry.Hidden }) entries.add(Entry.Hidden(hidden))
    }
    return entries
}

/** The most messages a conversation lays out while folded (each mail view is a web view). */
private const val PRELOADED_MESSAGES = 8

/**
 * What the thread sets aside here, in a line with Show (or Hide), as Gmail does: "1 deleted
 * message", "2 messages in Spam", or in Trash "1 message not in Trash".
 */
@Composable
private fun AsideLine(thread: OpenedThread?, bin: MessageBin?, showing: Boolean, toggle: () -> Unit) {
    val aside = thread?.aside.orEmpty()
    if (aside.isEmpty()) return
    val colors = HiTechCloudMailTheme.colors
    val count = aside.size
    val text = when {
        bin == MessageBin.TRASH -> pluralStringResource(R.plurals.aside_not_in_trash, count, count)
        bin == MessageBin.SPAM -> pluralStringResource(R.plurals.aside_not_in_spam, count, count)
        aside.all { it.bin == MessageBin.TRASH } -> pluralStringResource(R.plurals.aside_deleted, count, count)
        aside.all { it.bin == MessageBin.SPAM } -> pluralStringResource(R.plurals.aside_in_spam, count, count)
        else -> pluralStringResource(R.plurals.aside_in_trash_or_spam, count, count)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (bin == null) HiTechCloudMailIcon.Trash else HiTechCloudMailIcon.Inbox, tint = colors.textSecondary)
        Text(text, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary, modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = toggle,
            border = BorderStroke(1.dp, colors.borderStrong),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accent),
        ) {
            Text(stringResource(if (showing) R.string.hide else R.string.show), style = HiTechCloudMailTextStyle.SubheadMedium.style)
        }
    }
}

/**
 * A tapped web link: its real host and address first (iOS's link confirmation), front-trimmed
 * when long, then opening it outside HiTechCloud Mail, the clipboard, or Full Link for the exact address.
 */
@Composable
private fun LinkDialog(confirmation: LinkConfirmation, open: () -> Unit, copyLink: () -> Unit, fullLink: () -> Unit, dismiss: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = colors.surfaceRaised,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text(confirmation.title, style = HiTechCloudMailTextStyle.Headline.style) },
        text = { Text(confirmation.preview, style = HiTechCloudMailTextStyle.Footnote.style, maxLines = 6, overflow = TextOverflow.Ellipsis) },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = { dismiss(); open() }) {
                    Text(stringResource(R.string.open_link), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent)
                }
                TextButton(onClick = { dismiss(); copyLink() }) {
                    Text(stringResource(R.string.copy_link), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
                }
                if (confirmation.isShortened) {
                    TextButton(onClick = { dismiss(); fullLink() }) {
                        Text(stringResource(R.string.full_link), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
                    }
                }
                TextButton(onClick = dismiss) {
                    Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
                }
            }
        },
    )
}

/** A calendar invitation read from its downloaded [file], waiting in Add to Calendar. */
private class PendingInvite(val invite: CalendarInvite, val file: HandedFile, val mime: String)

/** The text size from which the link's dialog shortens more (iOS's accessibility sizes). */
private const val ACCESSIBILITY_FONT_SCALE = 1.5f

/** A list's unsubscribe page: it opens in the browser after the person confirms (the page asks again). */
@Composable
private fun UnsubscribeDialog(host: String, open: () -> Unit, dismiss: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = colors.surfaceRaised,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text(stringResource(R.string.unsubscribe), style = HiTechCloudMailTextStyle.Headline.style) },
        text = { Text(stringResource(R.string.opens_host_to_unsubscribe, host), style = HiTechCloudMailTextStyle.Subhead.style) },
        confirmButton = {
            TextButton(onClick = { dismiss(); open() }) {
                Text(stringResource(R.string.open_host, host), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
            }
        },
    )
}

/**
 * Unsubscribe: the list's page waits for the person to confirm; a mail one prepares the exact
 * message the list asks for; an address that is not valid says so.
 */
private fun unsubscribe(link: String, model: AppModel, key: ThreadKey, follow: (String) -> Unit, page: (String) -> Unit) {
    when (val action = model.functions.unsubscribeAction(link)) {
        is Unsubscribe.Web -> if (MailNavigation.leavesApp(action.url) && !action.url.startsWith("mailto:", true)) page(action.url)
        is Unsubscribe.Mail -> model.startUnsubscribe(action.to, action.subject, action.body, key.accountId)
        null -> model.showAlert(MailError.Worded(R.string.invalid_unsubscribe))
    }
}

/** Opens a web link in the browser: only http and https ones, checked again. */
private fun browse(context: Context, url: String) {
    if (!MailNavigation.leavesApp(url) || url.startsWith("mailto:", ignoreCase = true)) return
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
    try {
        context.startActivity(intent)
    } catch (none: ActivityNotFoundException) {
        // No browser on this phone: nothing to open it in.
    }
}

/** An attachment's address, from the FileProvider or from memory: readable only by the app it is handed to. */
private fun shared(context: Context, file: HandedFile): Uri = when (file) {
    is HandedFile.OnDisk -> FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.attachments", file.file)
    is HandedFile.InMemory -> SealedAttachments.uri(file)
}

/** Opens a downloaded attachment in the app the phone has for it. */
private fun openFile(context: Context, file: HandedFile, mime: String) {
    val uri = shared(context, file)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, safeMime(mime))
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
        context.startActivity(Intent.createChooser(intent, file.name))
    } catch (none: ActivityNotFoundException) {
        android.widget.Toast.makeText(context, R.string.no_app_for_file, android.widget.Toast.LENGTH_SHORT).show()
    }
}

/**
 * Add to Calendar: the calendar app's new event, filled from a calendar invitation
 * ([CalendarInvite]). The person picks the calendar and saves it, or cancels; the screen is the
 * calendar app's own, so HiTechCloud Mail asks for no access to the calendars. False when no app takes it.
 */
private fun addToCalendar(context: Context, invite: CalendarInvite): Boolean {
    val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, invite.startMs)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, invite.endMs)
        .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, invite.isAllDay)
        .putExtra(CalendarContract.Events.TITLE, invite.title)
    invite.location?.let { intent.putExtra(CalendarContract.Events.EVENT_LOCATION, it) }
    // The event's link goes under its notes: Android's events have no field of their own for one.
    listOfNotNull(invite.notes, invite.url).takeIf { it.isNotEmpty() }?.let {
        intent.putExtra(CalendarContract.Events.DESCRIPTION, it.joinToString("\n\n"))
    }
    return try {
        context.startActivity(intent)
        true
    } catch (none: ActivityNotFoundException) {
        false
    }
}

/** Shares a downloaded attachment through the system's share sheet. */
private fun shareFile(context: Context, file: HandedFile, mime: String) {
    val uri = shared(context, file)
    val intent = Intent(Intent.ACTION_SEND)
        .setType(safeMime(mime))
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    intent.clipData = ClipData.newRawUri(file.name, uri)
    context.startActivity(Intent.createChooser(intent, file.name))
}

/** A file's type as the mail said it, when it is one; else plain bytes. */
private fun safeMime(mime: String): String =
    mime.lowercase().takeIf { Regex("^[a-z0-9.+-]+/[a-z0-9.+-]+$").matches(it) } ?: "application/octet-stream"
