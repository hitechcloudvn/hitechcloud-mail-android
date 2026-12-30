package vn.hitechcloud.mail.model

import vn.hitechcloud.mail.core.GroupOptions
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.SenderGroup
import vn.hitechcloud.mail.core.ThreadRow

// Group mail by sender: what a list shows and what an open group holds (iOS:
// SenderGrouping.swift). Which conversations share a row is the engine's (`senderGroups`).

/** The conversations with [sender] (an address) that share a row, newest first. */
data class SenderThreads(val sender: String, val threads: List<ThreadRow>)

/** An open group: the list it is in, and whose it is. */
data class SenderGroupRef(val key: ListingKey, val sender: String)

/** A row of a list: a conversation, or a group of them. */
sealed interface ListEntry {
    /** The conversation the row stands at: a group's newest. */
    val thread: ThreadRow

    data class Conversation(override val thread: ThreadRow) : ListEntry

    data class Group(val sender: String, val threads: List<ThreadRow>) : ListEntry {
        override val thread: ThreadRow get() = threads[0]
    }
}

/**
 * [loaded] (newest first, of the list of [account]) with each group's conversations in one
 * row, where its newest stands. While more is to come ([hasMore]), a group older than the
 * list reaches waits.
 */
fun listEntries(loaded: List<ThreadRow>, groups: List<SenderThreads>, hasMore: Boolean, account: String): List<ListEntry> {
    fun key(row: ThreadRow) = ThreadKey(row.accountId ?: account, row.id)
    val byKey = loaded.asReversed().associateBy(::key)
    val oldest = loaded.minOfOrNull { it.timestampMs }
    val grouped = mutableSetOf<ThreadKey>()
    val rows = mutableListOf<ListEntry.Group>()
    for (group in groups) {
        if (group.threads.size < 2) continue
        // The loaded copy is the one brought up to date.
        val threads = group.threads.map { byKey[key(it)] ?: it }.sortedByDescending { it.timestampMs }
        val newest = threads[0]
        if (hasMore && key(newest) !in byKey && oldest != null && newest.timestampMs < oldest) continue
        threads.forEach { grouped += key(it) }
        rows += ListEntry.Group(group.sender, threads)
    }
    val atLoaded = rows.associateBy { key(it.thread) }
    val entries = loaded.mapNotNull { row ->
        atLoaded[key(row)] ?: if (key(row) in grouped) null else ListEntry.Conversation(row)
    }.toMutableList()
    // A group whose newest is not listed goes in by its date.
    for (row in rows) {
        if (key(row.thread) in byKey) continue
        val at = entries.indexOfFirst { it.thread.timestampMs < row.thread.timestampMs }
        entries.add(if (at < 0) entries.size else at, row)
    }
    return entries
}

/** What a list's groups are made from: while it stays the same, they do too. */
data class GroupInput(val threads: List<ThreadRow>, val found: List<ThreadRow>, val options: GroupOptions)

/** The engine's grouping (memory only), asked once per change of a list. Main thread. */
class SenderGrouper(private val group: (String?, Mailbox, GroupOptions, List<ThreadRow>) -> List<SenderGroup>) {
    private val kept = mutableMapOf<ListingKey, Pair<GroupInput, List<SenderThreads>>>()

    fun groups(key: ListingKey, input: GroupInput): List<SenderThreads> {
        kept[key]?.let { (from, groups) -> if (from == input) return groups }
        fun at(row: ThreadRow) = ThreadKey(row.accountId ?: key.accountId, row.id)
        var rows = input.threads
        if (input.found.isNotEmpty()) {
            val listed = rows.map(::at).toSet()
            rows = (rows + input.found.filter { at(it) !in listed }).sortedByDescending { it.timestampMs }
        }
        val byKey = rows.asReversed().associateBy(::at)
        // The engine reads each row's account.
        val asked = rows.map { if (it.accountId == null) it.copy(accountId = key.accountId) else it }
        val groups = group(key.accountId.takeUnless { key.isEveryAccount }, key.mailbox, input.options, asked)
            .map { found -> SenderThreads(found.sender, found.threads.mapNotNull { byKey[at(it)] }) }
        kept[key] = input to groups
        return groups
    }

    fun forget() = kept.clear()
}

/** An account still to ask for a sender's older mail, and for which page; null asks for the first. */
data class SenderPage(val accountId: String, val next: String? = null)

/** An open group's search for its sender's older mail: what it found and where it stands. */
data class SenderGroupSearch(
    /** A late answer to a search with another token changes nothing. */
    val token: Long = 0,
    val found: List<ThreadRow> = emptyList(),
    val ask: List<SenderPage> = emptyList(),
    val unreadOnly: Boolean = false,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    /** Accounts not asked again until the list is scrolled: an empty page, or a failure. */
    val resting: Set<String> = emptySet(),
    /** Grows when there is a next page to ask for right away. */
    val step: Int = 0,
    /** Rate limits in a row, for the growing pause. */
    val limited: Int = 0,
    /** Conversations left, so the server's pages moved: start from the first again. */
    val restarts: Boolean = false,
) {
    val next: SenderPage? get() = if (isOffline) null else ask.firstOrNull { it.accountId !in resting }
}

/** A group being moved: its sheet, with the conversations it had when the menu opened it. */
data class GroupMove(val ref: SenderGroupRef, val request: LabelRequest)

/**
 * What a group's menu asks before doing it, fixed when the question opens: mail that arrives
 * meanwhile is not taken along.
 */
data class GroupAsk(
    val kind: Kind,
    val ref: SenderGroupRef,
    val ids: List<ThreadKey>,
    val starred: Int,
    /** The sender may have older mail that is not loaded. */
    val more: Boolean,
) {
    enum class Kind { Done, Trash, DeleteForever }
}
