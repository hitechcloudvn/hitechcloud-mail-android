<p align="center"><img src="docs/presentation/images/banner-en.png" alt="HiTechCloud Mail for Android: A native mail app for Android 10 and later that keeps your mail on the phone"></p>

# HiTechCloud Mail for Android

**English** · [Tiếng Việt](README.vi.md)

Kotlin and Jetpack Compose app for Gmail, Microsoft, JMAP, IMAP and SMTP accounts. It talks to your mail provider directly, stores mail in an encrypted database on the phone and works in 26 languages, Vietnamese included. The app is in an early stage. It is a modified version of an open source project, credited below and in NOTICE.

**Showcase**: [features, flow, components](docs/presentation/SHOWCASE.md) · **Overview deck**: [PowerPoint](docs/presentation/hitechcloud-mail-android-en.pptx), [PDF](docs/presentation/hitechcloud-mail-android-en.pdf)

<p align="center"><img src="docs/presentation/images/features-en.png" alt="What you can do in the app: Split inbox; Snooze and remind; Undo and send later; Signed and encrypted; Gatekeeper; Tablet and foldable"></p>

<p align="center">
<img src=".github/assets/screens/en-inbox-light.png" width="32%" alt="Inbox in the light theme">
<img src=".github/assets/screens/en-thread-dark.png" width="32%" alt="Signed conversation, dark theme">
<img src=".github/assets/screens/vi-inbox-light.png" width="32%" alt="The same inbox in Vietnamese">
</p>

## How it works

<p align="center"><img src="docs/presentation/images/flow-en.png" alt="Account → Engine → Encrypted store → App"></p>

## Origin

<!-- hitechcloud:keep -->
> **HiTechCloud Mail for Android** is a modified version of
> [Nimbra for Android](https://github.com/nimbra-mail/android) by Luan Gjokaj and the Nimbra
> contributors, rebranded by [HiTechCloud](https://hitechcloud.vn) and distributed under the
> same license (GPL-3.0-or-later). See [NOTICE](NOTICE) and
> [CHANGES-HITECHCLOUD.md](CHANGES-HITECHCLOUD.md). It is not made or endorsed by the Nimbra
> authors.
<!-- /hitechcloud:keep -->

## Features

- **Your accounts.** Gmail, Microsoft, JMAP and any address with IMAP and SMTP servers, found for you or typed in. Several at once, in the order you choose, with All inboxes. See [Accounts](#accounts).
- **Everything within reach.** Search is at the top of every list, your mailboxes, accounts, labels and Settings are in a menu that slides in from the left, and Compose floats at the bottom right.
- **Split inbox.** Any account's inbox divided into People, Notifications and Newsletters, or Important and Other, as chips with their unread counts, or left whole.
- **Threads that read well.** Earlier messages folded into one line each, the latest in full with its attachments, and HTML mail in a locked-down view with remote images only when you allow them.
- **Verified senders.** A company's own logo (BIMI) with a check when its certificate says the logo is theirs, and S/MIME and OpenPGP signatures checked. Sign and encrypt with your own certificate or key.
- **Gatekeeper.** The first mail from someone you don't know waits out of your inbox, without a notification, until you accept or block them, with Undo; turn it on for each account in Settings.
- **Group mail by sender.** Turned on in Settings › Appearance, the conversations with one person or service share one row, to read, move or put away together.
- **One tap for the usual.** Done, Trash and Mark as unread are at the top of a conversation, with Snooze in More, and Reply, Reply all and Forward at the bottom. In a list, tap the star, swipe a row, or tap a sender's picture to select several.
- **Snooze and reminders.** Later today, tomorrow, this weekend or next week, or any date and time; **Only if nobody replies** makes it a reminder, and it comes back on time.
- **Writing.** From any account or address, recipients as chips with suggestions, the signature under what you write, a formatting bar, attachments, Undo after Send, and Send later, with a Scheduled list of what is waiting.
- **Templates.** Keep the messages you write often, pictures too, and add one from More in the composer or start a new message from it in the menu. Every account uses the same ones, and a settings backup carries them.
- **Search, labels and blocking.** Search every account at once or just one, and the people you write with, labels as a tree you can edit and nest, and a sender's mail straight to Blocked.
- **Filters.** New mail sorted as it arrives, by sender, recipient, words or attachment: out of the inbox, read, starred, labeled, moved or in Trash, and on the mail you already have too if you want.
- **Notifications and staying current.** New mail as it lands while HiTechCloud Mail is open, and every 15 minutes in the background, with Done and Mark as read on each notification (after you unlock).
- **Inbox zero.** The aurora, a falling star now and then, and a line for the day.
- **Your language.** HiTechCloud Mail speaks 26 languages, Vietnamese among them, the same as on the Mac, and follows your phone's language or the one you pick for it in Settings.
- **Settings and themes.** Six color themes in light and dark, profile picture sources, signatures and addresses per account, and senders' pictures and your contacts, only if you want them.
- **Tablets and foldables.** The sidebar, list and thread side by side on a tablet, two columns across a foldable's hinge, and keyboard shortcuts.

Push for new mail (through a relay and Firebase Cloud Messaging) is built in but not switched on: HiTechCloud runs no relay yet, so mail is checked every 15 minutes in the background.

## Accounts

| Account | How it connects |
| --- | --- |
| Gmail, Google Workspace | Google sign-in through HiTechCloud ID once HiTechCloud has opened it; until then, **Another address** with an [app password](https://myaccount.google.com/apppasswords) (IMAP and SMTP) |
| Outlook.com, Hotmail, Microsoft 365 | Microsoft sign-in through HiTechCloud ID, once HiTechCloud has opened it |
| Fastmail, Stalwart, any JMAP server | JMAP, with an API token or the password |
| iCloud, Yahoo, Zoho, a company's own server | IMAP and SMTP, servers found from the address, with the password or an app password |

Not supported: POP3, and Exchange over EWS or ActiveSync.

## Get it

Not on Google Play yet. Every [release](https://github.com/hitechcloudvn/hitechcloud-mail-android/releases) carries an APK to install by hand, on Android 10 or newer:

1. Download the `debug-signed` APK (the `unsigned` one is for signing with a key of your own).
2. Open it, and allow your browser or file manager to install apps when Android asks.

It is signed with a test key, not a HiTechCloud release key: Android may warn about it, and a later release signed with another key has to be installed after removing this one. Accounts are then added again; your mail stays with your provider.

Or build it:

```sh
git clone https://github.com/hitechcloudvn/hitechcloud-mail-android
cd hitechcloud-mail-android
./gradlew installDebug       # on a running emulator or a phone with USB debugging
```

Or open the folder in Android Studio and run the `app` configuration. You need JDK 17 and the Android SDK (Android Studio installs both). No Rust is needed: the engine comes prebuilt from a [hitechcloud-mail-core](https://github.com/hitechcloudvn/hitechcloud-mail-desktop-core) release, checked against its SHA-256.

To look around without an account, start the debug build on sample mail:

```sh
adb shell am start -n vn.hitechcloud.mail/.MainActivity --ez signedIn true
```

[Developing HiTechCloud Mail for Android](docs/development.md) has sign-in with your own client ids, and how to build against your own copy of the engine.

## Privacy

- **Your mail stays on your phone.** HiTechCloud Mail talks straight to your mail provider, with no server of its own in between. Signing in to Gmail or Outlook goes through HiTechCloud ID, which keeps that sign-in and gives the app short-lived access; the mail itself does not pass through it.
- **Secrets sealed by the Keystore.** Sign-ins and passwords are encrypted with AES-256-GCM under a key that lives in the Android Keystore and never leaves it, and kept in the app's own storage. Mail lives in the engine's encrypted store. Neither is ever in a backup or a device transfer, in logs or in the repo.
- **Your own resolver.** Finding an address's servers asks the system's DNS (Private DNS included), never a DNS-over-HTTPS service of ours.
- **Sign-in pages in your browser.** Google's and Microsoft's pages open in a Custom Tab, never in a web view the app could read. The answer comes back only to a sign-in the app started, and only once.
- **Push without your mail.** When push is switched on, a push from HiTechCloud Mail's relay carries an account's random hint and an id, never an address, a subject or a sender, and is data only, so neither Google nor the system shows anything of it: HiTechCloud Mail fetches and notifies itself. Firebase is only Cloud Messaging, started by the app when push is on, with no analytics.
- **Checked connections.** Every connection is TLS, with certificates checked against Mozilla's roots; cleartext traffic is off for the whole app.

## Telemetry

**HiTechCloud's releases send none.** The app contains code for two anonymous counts (devices that open it each day, and number of opens). Only a build that is given a PostHog key sends them, and HiTechCloud's builds are given none. [docs/telemetry.md](docs/telemetry.md) shows the exact event, what is never sent, and where to turn it off.

## HiTechCloud Mail everywhere

| Where | Get it | Languages |
| --- | --- | --- |
| [Mac, Windows, Linux](https://github.com/hitechcloudvn/hitechcloud-mail-desktop) | [Releases](https://github.com/hitechcloudvn/hitechcloud-mail-desktop/releases/latest), or [Homebrew](https://github.com/hitechcloudvn/homebrew-tap) | 26 |
| [Android](https://github.com/hitechcloudvn/hitechcloud-mail-android) | [Releases](https://github.com/hitechcloudvn/hitechcloud-mail-android/releases) | 26 |
| [iPhone and iPad](https://github.com/hitechcloudvn/hitechcloud-mail-ios) | [Releases](https://github.com/hitechcloudvn/hitechcloud-mail-ios/releases) | 26 |
| [HarmonyOS](https://github.com/hitechcloudvn/hitechcloud-mail-harmony) | [Releases](https://github.com/hitechcloudvn/hitechcloud-mail-harmony/releases) (not run on a device yet) | English, Vietnamese |

All of them run the same [mail engine](https://github.com/hitechcloudvn/hitechcloud-mail-desktop-core), written in Rust.

## Documentation

- [Developing HiTechCloud Mail for Android](docs/development.md): building, sign-in, the engine, tests and where things live
- [Architecture](docs/architecture.md): the layers, and where a feature plugs in
- [CONTRIBUTING.md](CONTRIBUTING.md): what a good change looks like, and the commit style
- [Vietnamese guides](docs/vi/README.md): introduction, user guide and technical guide, with a [catalog](docs/presentation/hitechcloud-mail-android-catalog-vi.pdf), a [handbook](docs/presentation/hitechcloud-mail-android-so-tay-ky-thuat-vi.pdf) and a [full deck](docs/presentation/hitechcloud-mail-android-day-du-vi.pptx)

## Contributing

Bug fixes are welcome; for anything bigger, start a discussion first. The app follows the iOS app, so a feature lands here the way it works there. [CONTRIBUTING.md](CONTRIBUTING.md) has how to run it, what a good change looks like, and the commit style ([Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)).
Found a security problem? Report it privately: see [SECURITY.md](SECURITY.md).
Questions or ideas? Talk to us on [HiTechCloud Support](https://support.hitechcloud.vn).

## License

HiTechCloud Mail is free software, licensed under the GNU General Public License v3.0 or later ([LICENSE](LICENSE)), with an additional permission for app stores ([APP_STORE_EXCEPTION.md](APP_STORE_EXCEPTION.md)): anyone may ship HiTechCloud Mail or a fork through the App Store, Google Play or the Microsoft Store, as long as its source stays available under the same license. Versions released before this change were MIT ([docs/license-history/MIT-LICENSE.txt](docs/license-history/MIT-LICENSE.txt)).

Geist and Instrument Serif are under the [SIL Open Font License](licenses/).

## Project documents

[License](LICENSE) · [Notices](NOTICE) · [Security policy](SECURITY.md) · [Contributing](CONTRIBUTING.md) · [Code of conduct](CODE_OF_CONDUCT.md) · [Support](SUPPORT.md) · [Changelog](CHANGELOG.md)
