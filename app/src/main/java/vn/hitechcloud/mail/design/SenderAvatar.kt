package vn.hitechcloud.mail.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.core.Authenticity
import vn.hitechcloud.mail.model.AvatarColors
import vn.hitechcloud.mail.model.SenderPictureKey
import vn.hitechcloud.mail.model.SenderPictureSlot
import vn.hitechcloud.mail.model.SenderPictures
import vn.hitechcloud.mail.model.avatarColorAddress

/** The senders' pictures the avatars on screen draw from (the model's); none in previews. */
val LocalSenderPictures = staticCompositionLocalOf<SenderPictures?> { null }

/** The colours picked behind people's initials (the model's); none in previews. */
val LocalAvatarColors = staticCompositionLocalOf<AvatarColors?> { null }

/** Each account's picture, as the model keeps it decoded, by account id. */
val LocalAccountPhotos = staticCompositionLocalOf<Map<String, ImageBitmap>> { emptyMap() }

/**
 * A person's avatar with their picture from the sources in Settings once it is found
 * ([SenderPictures]): asked for while it is on screen, at the size it is drawn. [authenticity]
 * is what the mail it stands for says, passed on as it is; [ownCopy], the account's own copy of
 * what the user wrote (Sent, Drafts), shows the user's picture with no check. Whoever shows
 * more of what was found (whose brand it is) passes the [slot] it draws from.
 */
@Composable
fun SenderAvatar(
    name: String,
    address: String,
    modifier: Modifier = Modifier,
    authenticity: Authenticity = Authenticity.UNKNOWN,
    ownCopy: Boolean = false,
    size: Dp = 40.dp,
    // Its own, so another sender's picture arriving does not redraw it.
    slot: SenderPictureSlot = remember { SenderPictureSlot() },
) {
    val pictures = LocalSenderPictures.current
    val scale = LocalDensity.current.density
    val key = remember(address, authenticity, ownCopy, size, scale) {
        SenderPictureKey.of(address, authenticity, ownCopy, size.value, scale)
    }
    DisposableEffect(pictures, key) {
        if (pictures != null && key != null) pictures.show(key, slot) else slot.clear()
        onDispose { if (pictures != null && key != null) pictures.hide(key, slot) }
    }
    Avatar(
        name = name, address = address, modifier = modifier, size = size, image = slot.image,
        colorAddress = avatarColorAddress(address, vouched = ownCopy || authenticity == Authenticity.PASS, own = LocalOwnAddresses.current),
    )
}
