package vn.hitechcloud.mail.engine

import vn.hitechcloud.mail.core.AppPasswordProvider

/** The provider's own help page on making an app password. */
val AppPasswordProvider.helpUrl: String
    get() = when (this) {
        AppPasswordProvider.GOOGLE -> "https://support.google.com/accounts/answer/185833"
        AppPasswordProvider.YAHOO -> "https://help.yahoo.com/kb/SLN15241.html"
        AppPasswordProvider.AOL -> "https://help.aol.com/articles/Create-and-manage-app-password"
        AppPasswordProvider.APPLE -> "https://support.apple.com/102654"
    }
