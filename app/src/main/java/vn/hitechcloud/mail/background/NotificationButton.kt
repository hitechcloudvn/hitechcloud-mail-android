package vn.hitechcloud.mail.background

import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.HiTechCloudMailIcon

/**
 * A button on a new mail's notification, as the Mac offers them (Settings › Notifications ›
 * Notification buttons, core's `NotificationAction`; iOS: NotificationButton.swift): Done, Mark
 * as read and Delete, in that order. Each runs without opening the app
 * ([NotificationActionReceiver]). [saved] is its name where the choice is kept, [action] the
 * broadcast its button sends.
 */
enum class NotificationButton(val saved: String, val action: String, val title: Int, val icon: HiTechCloudMailIcon) {
    /** Out of the inbox: the Mac's Archive. */
    Done("done", NotificationResponder.DONE, R.string.notification_done, HiTechCloudMailIcon.Done),
    MarkRead("read", NotificationResponder.MARK_READ, R.string.notification_mark_read, HiTechCloudMailIcon.Mail),

    /** Moves the thread to Trash. */
    Trash("trash", NotificationResponder.TRASH, R.string.notification_delete, HiTechCloudMailIcon.Trash);

    companion object {
        /** The buttons shown until a person chooses: Done and Mark as read, as on the Mac. */
        val standard = listOf(Done, MarkRead)

        /** [buttons] with [button] shown or not, in the order of [entries], each once. */
        fun setting(button: NotificationButton, on: Boolean, buttons: List<NotificationButton>): List<NotificationButton> {
            val kept = if (on) buttons.toSet() + button else buttons.toSet() - button
            return entries.filter { it in kept }
        }

        /** The buttons kept as saved: unknown ones (a later version's) and repeats left out, in the order of [entries]. */
        fun saved(names: List<String>): List<NotificationButton> {
            val kept = names.toSet()
            return entries.filter { it.saved in kept }
        }

        /** The button a notification's broadcast is from; null for anything else. */
        fun of(action: String?): NotificationButton? = entries.firstOrNull { it.action == action }
    }
}
