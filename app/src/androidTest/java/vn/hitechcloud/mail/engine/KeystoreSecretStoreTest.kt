package vn.hitechcloud.mail.engine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import vn.hitechcloud.mail.core.SecretException
import java.io.File
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** The secret store on a real Keystore, in a folder of its own (never the app's secrets). */
@RunWith(AndroidJUnit4::class)
class KeystoreSecretStoreTest {
    private lateinit var folder: File
    private lateinit var store: KeystoreSecretStore

    @Before fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        folder = File(context.cacheDir, "secret-store-test").apply { deleteRecursively(); mkdirs() }
        store = KeystoreSecretStore(folder)
    }

    @After fun tearDown() {
        folder.deleteRecursively()
    }

    @Test fun keepsAndReadsASecret() {
        store.set("hitechcloudmail", "acct:1", "refresh-token".toByteArray())
        assertArrayEquals("refresh-token".toByteArray(), store.get("hitechcloudmail", "acct:1"))
    }

    @Test fun neverWritesTheSecretOrItsNamePlainly() {
        store.set("hitechcloudmail", "ana@example.com", "hunter2".toByteArray())
        val file = folder.listFiles()!!.single()
        assertFalse(file.name.contains("example"))
        assertFalse(String(file.readBytes(), Charsets.ISO_8859_1).contains("hunter2"))
    }

    @Test fun aMissingItemIsNotFound() {
        try {
            store.get("hitechcloudmail", "nobody")
            fail("expected NotFound")
        } catch (_: SecretException.NotFound) {
        }
    }

    @Test fun oneItemsFileCantStandForAnothers() {
        store.set("hitechcloudmail", "a", "one".toByteArray())
        store.set("hitechcloudmail", "b", "two".toByteArray())
        val (a, b) = folder.listFiles()!!.sortedBy { it.lastModified() }
        a.writeBytes(b.readBytes())
        try {
            store.get("hitechcloudmail", "a")
            fail("expected Unavailable")
        } catch (error: SecretException.Unavailable) {
            assertTrue(error.reason.isNotEmpty())
        }
    }

    @Test fun deletes() {
        store.set("hitechcloudmail", "acct:1", byteArrayOf(1, 2, 3))
        store.delete("hitechcloudmail", "acct:1")
        try {
            store.get("hitechcloudmail", "acct:1")
            fail("expected NotFound")
        } catch (_: SecretException.NotFound) {
        }
    }
}
