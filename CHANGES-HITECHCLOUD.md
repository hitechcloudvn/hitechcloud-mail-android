# Changes made by HiTechCloud

HiTechCloud Mail for Android is a modified version of
[Nimbra for Android](https://github.com/nimbra-mail/android) by Luan Gjokaj and the Nimbra
contributors (GPL-3.0-or-later, with the app store permission in APP_STORE_EXCEPTION.md).
The full upstream history is kept in this repository. See [NOTICE](NOTICE).

| | |
| --- | --- |
| Upstream | https://github.com/nimbra-mail/android |
| Based on | `762980a13363b55177c1666f5bfba8e898661b11` (2026-12-27, upstream version 0.1.0) |
| Modified by | Pho Tue Software Solutions JSC (HiTechCloud), https://hitechcloud.vn |
| License of the changes | GPL-3.0-or-later, as the original |

## 2026-12-27: v0.1.0-hitechcloud.1

Every change below is made by `tools/rebrand/` (rebrand.py, patches.py, icons.py), so it
can be made again after an upstream merge.

1. **Name.** "Nimbra" becomes "HiTechCloud Mail" in every string people read (all
   languages), and `HiTechCloudMail` / `hitechcloudmail` / `hitechcloud_mail` /
   `hitechcloud-mail` in identifiers, resources, files and folders.
2. **Package.** `applicationId` and `namespace` are `vn.hitechcloud.mail` (were
   `com.riangle.nimbra`); the Kotlin packages are `vn.hitechcloud.mail.*`; the mail link
   scheme is `hitechcloud-mail://`; Microsoft's redirect is `msauth.vn.hitechcloud.mail://auth`.
3. **Icon.** The launcher icon (legacy mipmaps, adaptive and round icon, Play Store 512 px,
   the in-app preview) is HiTechCloud's own logo (`tools/rebrand/brand/hitechcloud500.png`,
   unchanged from hitechcloud.vn), scaled onto white. Upstream's icon and its showcase
   picture are removed.
4. **Engine.** The mail engine is HiTechCloud Mail's core,
   [hitechcloud-mail-desktop-core](https://github.com/hitechcloudvn/hitechcloud-mail-desktop-core),
   release `v0.1.143-hitechcloud.1` (`HiTechCloudMailCoreAndroid.zip`, pinned by SHA-256 in
   `gradle.properties`).
5. **Servers and links.** Nothing points at upstream's servers any more:
   1. Push: the push server address is `https://push-mail.hitechcloud.vn`, where no server
      runs yet, so push stays off (it also needs Firebase, which this build has not got).
   2. No Google or Microsoft OAuth client is built in: Gmail and Outlook sign in
      through HiTechCloud ID (IAM), which holds the sign-in with the provider and works once
      HiTechCloud has turned it on at its server. IMAP/SMTP and JMAP accounts work without them.
   3. Usage counts (PostHog) and Firebase only turn on in a build given HiTechCloud's own
      keys; the CI builds have none.
   4. Help, website, privacy and support links go to https://hitechcloud.vn,
      https://hitechcloud.vn/chinh-sach-bao-mat/ and https://support.hitechcloud.vn;
      repository links go to github.com/hitechcloudvn.
   5. "How to make an app password" links go to Google's, Yahoo's, AOL's and Apple's own
      help pages (upstream linked its own help site).
   6. Upstream's sample people's company addresses become `@example.com`.
6. **CI and releases.** CI also lints and builds the release APK. A tag `v*-hitechcloud.*`
   runs `.github/workflows/release.yml`, which publishes the release APK unsigned, the
   same APK signed with a throwaway debug key for testing, and, once the repository has the
   `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_PASSWORD` and
   `ANDROID_KEY_ALIAS` secrets, one signed with HiTechCloud's own key (self-signed by
   HiTechCloud, not Google Play's app signing). `CODEOWNERS` names HiTechCloud's maintainer.
7. **Notices.** NOTICE, this file, and a notice at the top of README.md.

## Unreleased

1. **Verified brands.** A blue check beside a sender whose logo a Verified Mark Certificate
   proves to be theirs, and whose it is in the message's details. It needs HiTechCloud's core
   `0.1.142-hitechcloud.1`.
2. **The phone's layout.** One list with a search bar and a drawer (`app/PhoneRoot.kt`) in place
   of the tab bar and the folding Spaces bar; tablets and foldables keep theirs. The rows, the
   conversation's bars, selecting and the composer's bar changed with it.
3. Merged nimbra-mail/android up to commit `c301a55` (2026-12-31): a suggested person is never shown
   under someone else's address. It needs HiTechCloud's core `0.1.149-hitechcloud.1`.
4. Took these pull requests, still open upstream: #67 (groups of mail stay right as filters, inboxes
   and accounts change), #71 (a list item's text beside its bullet) and #73 (release builds pass lint).
   When upstream merges them, its version wins.

## 0.1.8-hitechcloud.1

1. Merged nimbra-mail/android up to commit `d7559ff` (2026-12-30): mail grouped by sender and a Space
   that can stand alone. On the phone a group follows this app's own layout: its row is drawn as
   the others, and selecting in it has the actions at the top.
2. Deleting a folder says when its mail goes too (`LabelDeletion.kt`), as upstream's iOS app does;
   upstream's Android app does not yet.

## Keeping up with upstream

```sh
git remote add upstream https://github.com/nimbra-mail/android.git   # once
git fetch upstream
git switch -c sync-upstream origin/main
git merge upstream/main            # conflicts: take upstream's side, the tool redoes ours
python3 tools/rebrand/rebrand.py android --icons   # needs Pillow for --icons
python3 tools/rebrand/rebrand.py android --check   # exits 0 when nothing is left
grep -rniE 'nimbr|riangle' . --exclude-dir=.git    # only notices and credits remain
```

Then add a section above for the new version, open a pull request and merge it when CI is
green. If upstream moved to a newer core, release the matching core first and set
`ANDROID_CORE_VERSION` / `ANDROID_CORE_SHA256` in `tools/rebrand/patches.py`.
