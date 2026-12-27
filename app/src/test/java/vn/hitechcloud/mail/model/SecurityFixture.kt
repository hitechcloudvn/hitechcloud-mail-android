package vn.hitechcloud.mail.model

import vn.hitechcloud.mail.core.AccountSecurity
import vn.hitechcloud.mail.core.KnownOpenPgpKey
import vn.hitechcloud.mail.core.MessageProtection
import vn.hitechcloud.mail.core.OpenPgpKey
import vn.hitechcloud.mail.core.OpenPgpKeyOrigin
import vn.hitechcloud.mail.core.OpenPgpKeyTrust
import vn.hitechcloud.mail.core.SecurityCertificate
import vn.hitechcloud.mail.core.SecurityScheme

/** Keys, certificates and accounts with them, for the tests. */
object SecurityFixture {
    fun key(fingerprint: String, address: String = "ben@example.com") =
        OpenPgpKey(fingerprint, listOf("Ben <$address>"), listOf(address), 0, null, "Ed25519", true, true, false)

    fun known(fingerprint: String, trust: OpenPgpKeyTrust) = KnownOpenPgpKey(key(fingerprint), OpenPgpKeyOrigin.AUTOCRYPT, trust, 0, 0)

    val certificate = SecurityCertificate("Ben", listOf("ben@example.com"), "Authority", 0, "AA:BB")

    fun openpgp(sign: Boolean = false, encrypt: Boolean = false) =
        AccountSecurity(true, false, SecurityScheme.OPEN_PGP, MessageProtection(sign, encrypt, SecurityScheme.OPEN_PGP))

    fun smime(sign: Boolean = false, encrypt: Boolean = false) =
        AccountSecurity(false, true, SecurityScheme.SMIME, MessageProtection(sign, encrypt, SecurityScheme.SMIME))
}
