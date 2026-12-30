package vn.hitechcloud.mail.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import vn.hitechcloud.mail.app.duo.DuoSplitView
import vn.hitechcloud.mail.app.keyboard.LocalMailKeys
import vn.hitechcloud.mail.app.keyboard.mailKeys
import vn.hitechcloud.mail.app.regular.RegularSplitView
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.openSettings
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.mailIsInFront

/**
 * The signed-in app, laid out for the [window]'s width ([AppLayout]; iOS: AdaptiveRoot): the
 * lists and their drawer on a phone, the list and the thread on a foldable's open screen, and the sidebar, list
 * and thread on a tablet. The hardware keyboard's shortcuts reach all of them.
 */
@Composable
fun AdaptiveRoot(model: AppModel, state: AppState, window: WindowShape) {
    val keys = LocalMailKeys.current
    val keyboard = if (keys != null) Modifier.mailKeys(model, keys, state.mailIsInFront(isSearching = false)) else Modifier
    Box(Modifier.fillMaxSize().then(keyboard)) {
        when (window.layout) {
            AppLayout.Compact -> PhoneRoot(model, state)
            // The list and the thread side by side, the tabs under the list.
            AppLayout.Duo -> DuoSplitView(model, state, window)
            AppLayout.Regular -> RegularSplitView(model, state, window, onSettings = { model.openSettings() })
        }
    }
}
