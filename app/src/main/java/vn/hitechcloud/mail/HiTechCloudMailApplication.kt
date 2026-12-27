package vn.hitechcloud.mail

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import vn.hitechcloud.mail.background.BackgroundRefresh
import vn.hitechcloud.mail.background.FirebasePushTokens
import vn.hitechcloud.mail.background.PushConfig
import vn.hitechcloud.mail.background.SystemNotifier
import vn.hitechcloud.mail.background.UsageCounts
import kotlinx.coroutines.launch

/**
 * The app: counts each time it comes to the front (`UsageCounts`), and sets up the new mail
 * channel and the background refresh, which checks for mail while HiTechCloud Mail is not in front.
 */
class HiTechCloudMailApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SystemNotifier.makeChannel(this)
        BackgroundRefresh.keepPeriodic(this)
        // Firebase is set up by the app, and only in a build that pushes (no token until push is on).
        if (PushConfig.available) FirebasePushTokens.start(this)
        val usage = UsageCounts.live(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    owner.lifecycleScope.launch { usage.opened() }
                }
            },
        )
    }
}
