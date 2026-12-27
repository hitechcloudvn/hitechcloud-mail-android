package vn.hitechcloud.mail.engine

import vn.hitechcloud.mail.core.AppPasswordProvider

/** The help page's section on making an app password with this provider. */
val AppPasswordProvider.helpUrl: String
    get() {
        val section = when (this) {
            AppPasswordProvider.GOOGLE -> "gmail"
            AppPasswordProvider.YAHOO -> "yahoo"
            AppPasswordProvider.AOL -> "aol"
            AppPasswordProvider.APPLE -> "icloud"
        }
        return "https://support.hitechcloud.vn$section"
    }
