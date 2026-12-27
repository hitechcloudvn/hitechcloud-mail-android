package vn.hitechcloud.mail.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OAuthConfigTest {
    private val scheme = "com.googleusercontent.apps.123-abc"

    @Test fun redirectsWhenSetUp() {
        val config = OAuthConfig.make("123-abc.apps.googleusercontent.com", "0f1e2d3c-4b5a-6978-8796-a5b4c3d2e1f0", scheme)
        assertEquals("$scheme:/oauth2redirect", config.redirect(OAuthProvider.Google)?.uri)
        assertEquals("msauth.vn.hitechcloud.mail://auth", config.redirect(OAuthProvider.Microsoft)?.uri)
    }

    @Test fun refusesIdsOfTheWrongShape() {
        val config = OAuthConfig.make("not-a-client", "nope", scheme)
        assertNull(config.redirect(OAuthProvider.Google))
        assertNull(config.redirect(OAuthProvider.Microsoft))
        assertNull(config.engineConfig.googleClientId)
    }

    @Test fun refusesAGoogleIdWithMoreThanLettersDigitsAndDashes() {
        for (id in listOf("123/abc.apps.googleusercontent.com", "123 abc.apps.googleusercontent.com", "a.b.apps.googleusercontent.com", ".apps.googleusercontent.com")) {
            assertNull(id, OAuthConfig.make(id, "", scheme).googleClientId)
        }
        assertEquals("123-abcXYZ.apps.googleusercontent.com", OAuthConfig.make(" 123-abcXYZ.apps.googleusercontent.com ", "", scheme).googleClientId)
    }

    @Test fun emptyIsNotSetUp() {
        assertNull(OAuthConfig.make("", "", scheme).redirect(OAuthProvider.Google))
        assertFalse(OAuthConfig.make("", "", scheme).viaHitechcloudId(OAuthProvider.Microsoft))
    }

    @Test fun itsClientIdSignsInThroughHitechcloudId() {
        val config = OAuthConfig.make("hitechcloud-mail", " hitechcloud-mail ", scheme)
        for (provider in OAuthProvider.entries) {
            assertTrue(config.viaHitechcloudId(provider))
            assertEquals("vn.hitechcloud.mail:/oauth", config.redirect(provider)?.uri)
            assertEquals("vn.hitechcloud.mail", config.redirect(provider)?.scheme)
        }
        assertEquals("hitechcloud-mail", config.engineConfig.googleClientId)
        assertEquals("hitechcloud-mail", config.engineConfig.microsoftClientId)
    }

    @Test fun ownClientsAreNotHitechcloudId() {
        val config = OAuthConfig.make("123-abc.apps.googleusercontent.com", "0f1e2d3c-4b5a-6978-8796-a5b4c3d2e1f0", scheme)
        assertFalse(config.viaHitechcloudId(OAuthProvider.Google))
        assertFalse(config.viaHitechcloudId(OAuthProvider.Microsoft))
    }
}
