package vn.hitechcloud.mail.features.addaccount

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.NoticeLink
import vn.hitechcloud.mail.model.PasswordRefusal

/** "How?" under a refusal that wants an app password: the help page on making one. */
@Composable
fun PasswordRefusal.appPasswordLink(): NoticeLink? =
    help?.let { NoticeLink(stringResource(R.string.imap_how), stringResource(R.string.imap_how_label), it) }
