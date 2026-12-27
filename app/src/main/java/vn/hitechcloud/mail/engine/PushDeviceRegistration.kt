package vn.hitechcloud.mail.engine

import vn.hitechcloud.mail.core.PushServer

/**
 * Tells HiTechCloud Mail's push server this phone's FCM token (iOS: `registerPushDevice` with its APNs
 * token), through the engine's own client. Push is on once the build has Firebase's settings
 * ([vn.hitechcloud.mail.background.PushConfig.available]). Network (the push server only).
 */
object PushDeviceRegistration {
    fun register(engine: MailEngine, server: PushServer, fcmToken: String) = engine.registerPushDeviceFcm(server, fcmToken)
}
