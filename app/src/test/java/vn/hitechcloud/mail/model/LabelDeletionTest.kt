package vn.hitechcloud.mail.model

import vn.hitechcloud.mail.core.FolderRole
import vn.hitechcloud.mail.core.Label
import vn.hitechcloud.mail.core.ProtonPlace
import vn.hitechcloud.mail.core.RoleFolder
import vn.hitechcloud.mail.model.FakeEngine.Companion.gmail
import vn.hitechcloud.mail.model.FakeEngine.Companion.imap
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** What deleting a label or a folder does to its mail, by the kind of server, as iOS's. */
class LabelDeletionTest {
    @Test fun onlyAFolderOfAnotherServerTakesItsMailAlong() {
        val listed = listOf(
            Label("L1", "Work"),
            Label("L2", "todo", tag = true),
            Label("L3", "Labels/Home", proton = ProtonPlace.LABELS),
            Label("L4", "Folders/Home", proton = ProtonPlace.FOLDERS),
        )
        assertEquals(
            mapOf("L2" to LabelDeletion.Tag, "L3" to LabelDeletion.ProtonLabel, "L4" to LabelDeletion.ProtonFolder),
            LabelDeletion.keepingMail(listed, onGmail = false),
        )
        assertEquals(setOf(LabelDeletion.GmailLabel), LabelDeletion.keepingMail(listed, onGmail = true).values.toSet())
    }

    @Test fun aGmailAddressReadFromAnotherServerHasFolders() {
        val trash = RoleFolder(FolderRole.TRASH, null, "Trash", "Trash")
        assertTrue(LabelDeletion.isGmail("Ana@Gmail.com", emptyList()))
        assertFalse(LabelDeletion.isGmail("ana@gmail.com", listOf(trash)))
        assertFalse(LabelDeletion.isGmail("ana@example.org", emptyList()))
    }

    @Test fun deletingAFolderSaysItsMailWentToo() = runTest {
        val engine = AreaEngine(FakeEngine(listOf(gmail, imap)))
        val model = AreaEngine.model(engine, this)
        assertEquals(LabelDeletion.GmailLabel, model.state.value.deletionOf("L1", "g1"))
        assertEquals(LabelDeletion.FolderWithMail, model.state.value.deletionOf("L1", "i1"))
        model.deleteLabel(MailLabel("L1", "Travel", 0), "i1")
        assertEquals(Toast.What.LabelDeleted(LabelDeletion.FolderWithMail), model.state.value.toast?.what)
    }
}
