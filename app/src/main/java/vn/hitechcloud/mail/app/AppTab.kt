package vn.hitechcloud.mail.app

import androidx.annotation.StringRes
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.HiTechCloudMailIcon

/** The tab bar's tabs (Snoozed is a mailbox). */
enum class AppTab(@StringRes val title: Int, val icon: HiTechCloudMailIcon) {
    Inbox(R.string.inbox, HiTechCloudMailIcon.Inbox),
    Mailboxes(R.string.tab_mailboxes, HiTechCloudMailIcon.Sidebar),
}
