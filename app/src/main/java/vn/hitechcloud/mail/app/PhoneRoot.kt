package vn.hitechcloud.mail.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.app.keyboard.LocalMailKeys
import vn.hitechcloud.mail.app.regular.SidebarView
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.design.ComposeFab
import vn.hitechcloud.mail.design.ComposeFabHeight
import vn.hitechcloud.mail.design.ComposeFabMargin
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.NavTitle
import vn.hitechcloud.mail.design.ThreadAnswerBarHeight
import vn.hitechcloud.mail.design.rememberComposeFabState
import vn.hitechcloud.mail.features.gatekeeper.GatekeeperScreen
import vn.hitechcloud.mail.features.inbox.AccountMenu
import vn.hitechcloud.mail.features.inbox.ChromeRow
import vn.hitechcloud.mail.features.inbox.InboxScreen
import vn.hitechcloud.mail.features.inbox.PhoneChrome
import vn.hitechcloud.mail.features.inbox.threadSwipes
import vn.hitechcloud.mail.model.LabelEdit
import vn.hitechcloud.mail.features.labels.LabelEditing
import vn.hitechcloud.mail.features.mailboxes.AccountOrderList
import vn.hitechcloud.mail.features.mailboxes.EmptyBinDialogs
import vn.hitechcloud.mail.features.mailboxes.MailboxListScreen
import vn.hitechcloud.mail.features.scheduled.ScheduledScreen
import vn.hitechcloud.mail.features.search.SearchScreen
import vn.hitechcloud.mail.features.spaces.EmptySpaceView
import vn.hitechcloud.mail.features.templates.TemplatesScreen
import vn.hitechcloud.mail.features.thread.ThreadScreen
import vn.hitechcloud.mail.model.AddAccountStart
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.ListChoice
import vn.hitechcloud.mail.model.ListingKey
import vn.hitechcloud.mail.model.ThreadKey
import vn.hitechcloud.mail.model.addAccount
import vn.hitechcloud.mail.model.answerSender
import vn.hitechcloud.mail.model.cancelToast
import vn.hitechcloud.mail.model.closeSenderGroup
import vn.hitechcloud.mail.model.endRelatedSearch
import vn.hitechcloud.mail.model.isSelecting
import vn.hitechcloud.mail.model.loadMoreInbox
import vn.hitechcloud.mail.model.loadMoreMailbox
import vn.hitechcloud.mail.model.mailboxOf
import vn.hitechcloud.mail.model.markAllRead
import vn.hitechcloud.mail.model.moveListedAccount
import vn.hitechcloud.mail.model.notifiedThreadShown
import vn.hitechcloud.mail.model.openDraft
import vn.hitechcloud.mail.model.openSettings
import vn.hitechcloud.mail.model.refreshCountingNew
import vn.hitechcloud.mail.model.refreshInboxCountingNew
import vn.hitechcloud.mail.model.routeId
import vn.hitechcloud.mail.model.selectSplit
import vn.hitechcloud.mail.model.setAccountSpace
import vn.hitechcloud.mail.model.setInboxFilter
import vn.hitechcloud.mail.model.setInboxMergesAccounts
import vn.hitechcloud.mail.model.setShowsEveryAccount
import vn.hitechcloud.mail.model.showInboxOf
import vn.hitechcloud.mail.model.showListing
import vn.hitechcloud.mail.model.shownSpace
import vn.hitechcloud.mail.model.startCompose
import vn.hitechcloud.mail.model.undoToast
import vn.hitechcloud.mail.model.waiting

/** The Inbox, which every other page of the phone is opened over. */
@Serializable private data object InboxRoute
@Serializable private data class MailboxRoute(val accountId: String, val mailbox: String)
/** Scheduled, of an account or (null) of every one of the Space. */
@Serializable private data class ScheduledRoute(val accountId: String?)
@Serializable private data object TemplatesRoute
/** The accounts, put in order. */
@Serializable private data object AccountOrderRoute
/** Gatekeeper's list, of an account or (null) of every one of the Space, and a mail opened from it. */
@Serializable private data class GatekeeperRoute(val accountId: String?)
@Serializable private data class GatekeeperThreadRoute(val accountId: String, val threadId: String, val listed: String?)
@Serializable private data class ThreadRoute(val accountId: String, val threadId: String)
@Serializable private data object SearchRoute

/**
 * The phone's layout: the Inbox, or the mailbox picked in the drawer over it, under a search bar
 * whose menu opens the drawer (the tablet's sidebar: accounts, mailboxes, labels, Settings), and
 * Compose floating over the lists. Back from a mailbox is the Inbox.
 */
@Composable
fun PhoneRoot(model: AppModel, state: AppState) {
    val colors = HiTechCloudMailTheme.colors
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    var labelEdit by remember { mutableStateOf<LabelEdit?>(null) }
    // The list in front, as the drawer marks it.
    val choice = entry?.choice(state) ?: ListChoice.Inbox
    val shownList = when (choice) {
        ListChoice.Inbox -> state.inboxKey
        is ListChoice.Listing -> if (destination?.hasRoute(InboxRoute::class) == true) state.inboxKey else choice.key
        else -> null
    }
    val isRoot = destination == null || destination.isList()
    val selecting = isRoot && state.isSelecting(shownList)
    val showsCompose = isRoot && !selecting
    val fab = rememberComposeFabState()
    LaunchedEffect(destination) { fab.isExpanded = true }
    val bottomInset = ComposeFabHeight + ComposeFabMargin * 2 + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // The phone opens on every account's Inbox; then the Inbox is of what the drawer lists.
    var hasOpened by rememberSaveable { mutableStateOf(false) }
    val hasSeveral = state.spaceAccounts.size > 1
    LaunchedEffect(state.showsEveryAccount, hasSeveral) {
        if (!hasOpened && hasSeveral) {
            hasOpened = true
            model.setShowsEveryAccount(true)
            model.setInboxMergesAccounts(true)
        } else {
            model.setInboxMergesAccounts(state.showsEveryAccount || !hasOpened)
        }
    }
    val swipes = threadSwipes(model, state)
    val keys = LocalMailKeys.current
    SideEffect {
        keys?.search = { nav.navigate(SearchRoute) { launchSingleTop = true } }
        keys?.isSearching = destination?.isSearch() == true
    }
    DisposableEffect(keys) { onDispose { keys?.search = null } }
    // Find related: Search with its search, back on its list of results when a thread was opened
    // from it, else over the thread it came from.
    LaunchedEffect(state.search.request) {
        if (state.search.request == null) return@LaunchedEffect
        if (!nav.popBackStack(SearchRoute, inclusive = false)) nav.navigate(SearchRoute)
    }
    // Back on a list, Search is closed: a Find related search's account gives way to the one shown.
    LaunchedEffect(destination) {
        if (destination != null && !destination.isSearch() && !destination.isThread()) model.endRelatedSearch()
    }
    // Another Space shown: a mailbox left open in the one before is not its own, so the Inbox is
    // back in front. Before the accounts are read there is no Space to tell. Before the notified
    // thread below, whose Space is shown first.
    var spaceSeen by rememberSaveable { mutableStateOf("") }
    var spaceChanges by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(state.activeSpace, state.allAccounts.isEmpty()) {
        if (state.allAccounts.isEmpty() || state.activeSpace == spaceSeen) return@LaunchedEffect
        val isAnother = spaceSeen.isNotEmpty()
        spaceSeen = state.activeSpace
        if (isAnother) {
            nav.popBackStack(InboxRoute, inclusive = false)
            spaceChanges++
        }
    }
    // A tapped notification's thread opens over the Inbox, as a tap on its row does.
    LaunchedEffect(state.notifications.notifiedThread) {
        val notified = state.notifications.notifiedThread ?: return@LaunchedEffect
        drawer.close()
        nav.popBackStack(InboxRoute, inclusive = false)
        // Back from it goes to the inbox, not to a group left open.
        model.state.value.openGroup?.let { model.closeSenderGroup(it.key) }
        nav.navigate(ThreadRoute(notified.accountId, notified.threadId))
        model.notifiedThreadShown()
    }

    fun showInboxOf(accountId: String?) {
        model.setShowsEveryAccount(accountId == null)
        model.showInboxOf(accountId)
        nav.popBackStack(InboxRoute, inclusive = false)
    }
    /** The drawer's pick, over the Inbox. */
    fun show(picked: ListChoice) {
        scope.launch { drawer.close() }
        nav.popBackStack(InboxRoute, inclusive = false)
        state.openGroup?.let { model.closeSenderGroup(it.key) }
        when (picked) {
            ListChoice.Inbox -> Unit
            ListChoice.Listing(ListingKey.allInboxes) -> {
                model.selectSplit(null)
                model.showInboxOf(null)
            }
            is ListChoice.Listing -> nav.navigate(MailboxRoute(picked.key.accountId, picked.key.mailbox.routeId))
            is ListChoice.Scheduled -> nav.navigate(ScheduledRoute(picked.accountId))
            is ListChoice.Gatekeeper -> nav.navigate(GatekeeperRoute(picked.accountId))
            ListChoice.Templates -> nav.navigate(TemplatesRoute)
        }
    }
    val phone = PhoneChrome(
        onDrawer = { scope.launch { drawer.open() } },
        onSearch = { nav.navigate(SearchRoute) { launchSingleTop = true } },
        account = {
            AccountMenu(state, ::showInboxOf, onAddAccount = { model.addAccount(AddAccountStart.Providers) }, onSettings = { model.openSettings() }, glyph = AccountPicture)
        },
    )

    ModalNavigationDrawer(
        drawerState = drawer,
        // Opened by a swipe on a list only; closed by one wherever it is.
        gesturesEnabled = drawer.isOpen || showsCompose,
        scrimColor = colors.scrim,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawer, drawerContainerColor = colors.bgList, drawerContentColor = colors.textPrimary, windowInsets = WindowInsets(0)) {
                SidebarView(
                    model = model,
                    state = state,
                    list = choice,
                    onList = ::show,
                    onHide = null,
                    onSearch = null,
                    onSettings = {
                        scope.launch { drawer.close() }
                        model.openSettings()
                    },
                    onEditLabel = { labelEdit = it },
                    title = stringResource(R.string.app_name),
                    onEditAccounts = {
                        scope.launch { drawer.close() }
                        nav.navigate(AccountOrderRoute) { launchSingleTop = true }
                    },
                    modifier = Modifier.statusBarsPadding().navigationBarsPadding(),
                )
            }
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            NavHost(nav, startDestination = InboxRoute, modifier = Modifier.nestedScroll(fab)) {
                composable<InboxRoute> {
                    InboxScreen(
                        state = state,
                        bottomInset = bottomInset,
                        reselections = 0,
                        onShowInbox = ::showInboxOf,
                        onSearch = phone.onSearch,
                        onFilter = { model.setInboxFilter(it) },
                        onSplit = { model.selectSplit(it) },
                        onRefresh = { model.refreshInboxCountingNew() },
                        onLoadMore = { model.loadMoreInbox() },
                        onOpen = { row -> nav.navigate(ThreadRoute(row.accountOf(state.inboxKey), row.id)) },
                        onMarkAllRead = { model.markAllRead(ListChoice.Inbox) },
                        // At its top once another Space is shown.
                        list = key(spaceChanges) { rememberLazyListState() },
                        swipes = swipes,
                        onGatekeeper = { nav.navigate(GatekeeperRoute(it)) },
                        phone = phone,
                        emptySpace = state.shownSpace?.let { space ->
                            {
                                EmptySpaceView(
                                    state, space,
                                    onAddAccount = { model.addAccount(AddAccountStart.Providers) },
                                    onMoveHere = { model.setAccountSpace(it, space.id) },
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                )
                            }
                        },
                    )
                }
                composable<MailboxRoute> { back ->
                    val route = back.toRoute<MailboxRoute>()
                    val mailbox = mailboxOf(route.mailbox) ?: return@composable
                    val key = ListingKey(route.accountId, mailbox)
                    MailboxListScreen(
                        state = state,
                        key = key,
                        bottomInset = bottomInset,
                        onShow = { model.showListing(key) },
                        onRefresh = { model.refreshCountingNew(key) },
                        onLoadMore = { model.loadMoreMailbox(key) },
                        onOpen = { row ->
                            // A draft opens in the composer (Compose's `openDraft`).
                            if (key.mailbox == Mailbox.Drafts) {
                                model.openDraft(ThreadKey(row.accountOf(key), row.id))
                            } else {
                                nav.navigate(ThreadRoute(row.accountOf(key), row.id))
                            }
                        },
                        onSearch = phone.onSearch,
                        onBack = { nav.popBackStack() },
                        onMarkAllRead = { model.markAllRead(ListChoice.Listing(key)) },
                        editLabels = { edit, done -> LabelEditing(model, state, edit, done) },
                        emptyBin = { emptying, done -> EmptyBinDialogs(model, state, emptying, done) },
                        swipes = swipes,
                        onGatekeeper = { nav.navigate(GatekeeperRoute(it)) },
                        phone = phone,
                    )
                }
                composable<ScheduledRoute> { back ->
                    ScheduledScreen(
                        model = model,
                        state = state,
                        accountId = back.toRoute<ScheduledRoute>().accountId,
                        bottomInset = bottomInset,
                        onSearch = null,
                        onBack = { nav.popBackStack() },
                        phone = phone,
                    )
                }
                composable<TemplatesRoute> {
                    TemplatesScreen(model, state, bottomInset) { nav.popBackStack<TemplatesRoute>(inclusive = true) }
                }
                composable<AccountOrderRoute> {
                    Column(Modifier.fillMaxSize().background(colors.bgList).statusBarsPadding()) {
                        ChromeRow(
                            modifier = Modifier.padding(top = 6.dp),
                            leading = { GlassIconButton(HiTechCloudMailIcon.Back, stringResource(R.string.back), { nav.popBackStack<AccountOrderRoute>(inclusive = true) }) },
                            title = { NavTitle(stringResource(R.string.accounts)) },
                        )
                        AccountOrderList(
                            accounts = state.spaceAccounts,
                            onMove = { from, to -> model.moveListedAccount(from, to) },
                            onAddAccount = { model.addAccount(AddAccountStart.Providers) },
                            contentPadding = PaddingValues(top = 4.dp, bottom = bottomInset),
                        )
                    }
                }
                composable<GatekeeperRoute> { back ->
                    val listed = back.toRoute<GatekeeperRoute>().accountId
                    GatekeeperScreen(
                        model, state, listed, bottomInset,
                        onOpen = { nav.navigate(GatekeeperThreadRoute(it.accountId, it.threadId, listed)) },
                        onBack = { nav.popBackStack<GatekeeperRoute>(inclusive = true) },
                    )
                }
                composable<GatekeeperThreadRoute> { back ->
                    val route = back.toRoute<GatekeeperThreadRoute>()
                    ThreadScreen(
                        model, state, ThreadKey(route.accountId, route.threadId),
                        // Answered: back to the others, or to the inbox after the last.
                        onAnswer = { accept ->
                            model.answerSender(ThreadKey(route.accountId, route.threadId), accept)
                            nav.popBackStack<GatekeeperRoute>(inclusive = model.state.value.waiting(route.listed).isEmpty())
                        },
                    ) { nav.popBackStack(route, inclusive = true) }
                }
                composable<ThreadRoute> { back ->
                    val route = back.toRoute<ThreadRoute>()
                    ThreadScreen(model, state, ThreadKey(route.accountId, route.threadId)) { nav.popBackStack(route, inclusive = true) }
                }
                composable<SearchRoute> {
                    SearchScreen(model, state, everyAccount = state.showsEveryAccount, onOpen = { nav.navigate(ThreadRoute(it.accountId, it.threadId)) }, onBack = { nav.popBackStack(SearchRoute, inclusive = true) })
                }
            }

            AnimatedVisibility(
                visible = showsCompose,
                modifier = Modifier.align(Alignment.BottomEnd),
                enter = scaleIn(tween(200), initialScale = 0.8f) + fadeIn(tween(200)),
                exit = scaleOut(tween(150), targetScale = 0.8f) + fadeOut(tween(150)),
            ) {
                ComposeFab(fab.isExpanded, onClick = { model.startCompose() }, modifier = Modifier.navigationBarsPadding().padding(ComposeFabMargin))
            }

            // The toast (Undo) over Compose, or over a thread's answers; over the screen's foot
            // where there is neither (Search, selecting).
            val noticeBottom = when {
                showsCompose -> ComposeFabHeight + ComposeFabMargin + 12.dp
                destination?.isThread() == true -> ThreadAnswerBarHeight + 12.dp
                else -> ToastGap
            }
            // The first sync's card where the toast floats, giving it the place while it shows.
            FirstSyncHost(state, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = noticeBottom))
            AnimatedContent(
                targetState = state.toast,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = noticeBottom),
                transitionSpec = {
                    (slideInVertically { it } + fadeIn(tween(250))) togetherWith (slideOutVertically { it } + fadeOut(tween(200)))
                },
                contentKey = { it?.id },
                label = "toast",
            ) { toast ->
                if (toast != null) ToastHost(toast = toast, onUndo = { model.undoToast() }, onCancel = { model.cancelToast() })
            }
        }
        // After the pages', so it is the one that runs while the drawer is open.
        BackHandler(drawer.isOpen) { scope.launch { drawer.close() } }
    }
    LabelEditing(model, state, labelEdit) { labelEdit = null }
}

/** The page in front as the drawer lists it; a page over a list keeps none marked. */
private fun NavBackStackEntry.choice(state: AppState): ListChoice? = when {
    destination.hasRoute(InboxRoute::class) -> if (state.isInboxMerged) ListChoice.Listing(ListingKey.allInboxes) else ListChoice.Inbox
    destination.hasRoute(MailboxRoute::class) -> toRoute<MailboxRoute>().let { route ->
        mailboxOf(route.mailbox)?.let { ListChoice.Listing(ListingKey(route.accountId, it)) }
    }
    destination.hasRoute(ScheduledRoute::class) -> ListChoice.Scheduled(toRoute<ScheduledRoute>().accountId)
    destination.hasRoute(TemplatesRoute::class) -> ListChoice.Templates
    else -> null
}

/** The account's picture in the search bar. */
private val AccountPicture = 34.dp

/** The toast's gap above the screen's foot, as iOS floats it. */
private val ToastGap = 21.dp

private fun NavDestination.isThread(): Boolean = hasRoute(ThreadRoute::class) || hasRoute(GatekeeperThreadRoute::class)

private fun NavDestination.isSearch(): Boolean = hasRoute(SearchRoute::class)

/** A list, with Compose over it. */
private fun NavDestination.isList(): Boolean = hasRoute(InboxRoute::class) || hasRoute(MailboxRoute::class) || hasRoute(ScheduledRoute::class)

/** The account a listed row is in: its own in a merged list, else the listing's. */
private fun ThreadRow.accountOf(key: ListingKey?): String = accountId ?: key?.accountId.orEmpty()
