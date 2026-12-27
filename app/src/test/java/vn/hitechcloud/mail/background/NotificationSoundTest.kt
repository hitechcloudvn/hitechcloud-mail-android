package vn.hitechcloud.mail.background

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationSoundTest {
    @Test fun aSavedSoundComesBackAndAnythingElseIsHiTechCloudMailsChime() {
        for (sound in NotificationSound.entries) assertEquals(sound, NotificationSound.of(sound.saved))
        assertEquals(NotificationSound.HiTechCloudMailChime, NotificationSound.of(null))
        assertEquals(NotificationSound.HiTechCloudMailChime, NotificationSound.of("siren"))
        assertNull(NotificationSound.known("siren"))
    }

    @Test fun eachSoundHasAChannelOfItsOwnAndTheChimeKeepsNewMails() {
        assertEquals(NotificationSound.entries.size, NotificationSound.entries.map { it.channel }.toSet().size)
        assertEquals("new_mail", NotificationSound.HiTechCloudMailChime.channel)
    }

    @Test fun theStoreKeepsTheChoice() {
        val store = NotificationStore()
        assertEquals(NotificationSound.HiTechCloudMailChime, store.sound)
        store.sound = NotificationSound.Ping
        assertEquals(NotificationSound.Ping, store.sound)
    }
}
