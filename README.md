<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/icon-dark.png" />
    <img src=".github/assets/icon-light.png" alt="HiTechCloud Mail" width="128" height="128" />
  </picture>

  <h1>HiTechCloud Mail for Android</h1>

  <p><strong>English</strong> · <a href="README.vi.md">Tiếng Việt</a></p>

  <p><strong>Blazing fast mail. No bloat.</strong></p>

  <p>
    A native email app for Android phones, tablets and foldables, written in Kotlin and Jetpack Compose.<br />
    The same mail engine as HiTechCloud Mail on the desktop and iPhone, and your mail kept on your phone.
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-10%2B-3ddc84?style=flat&logo=android&logoColor=white" alt="Android 10 or newer" />
    <img src="https://img.shields.io/badge/Kotlin-2.4-7f52ff?style=flat&logo=kotlin&logoColor=white" alt="Kotlin 2.4" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-8b7cff?style=flat" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/status-early-555?style=flat" alt="Early" />
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-3da639?style=flat" alt="GPL-3.0 license" /></a>
    <a href="https://support.hitechcloud.vn"><img src="https://img.shields.io/badge/support-HiTechCloud-1a8fd0?style=flat" alt="HiTechCloud Support" /></a>
  </p>

  <p>
    <a href="#features">Features</a> ·
    <a href="#get-it">Get it</a> ·
    <a href="#privacy">Privacy</a> ·
    <a href="#telemetry">Telemetry</a> ·
    <a href="docs/development.md">Development</a> ·
    <a href="CONTRIBUTING.md">Contributing</a> ·
    <a href="https://support.hitechcloud.vn">Support</a>
  </p>
</div>

<!-- hitechcloud:keep -->
> **HiTechCloud Mail for Android** is a modified version of
> [Nimbra for Android](https://github.com/nimbra-mail/android) by Luan Gjokaj and the Nimbra
> contributors, rebranded by [HiTechCloud](https://hitechcloud.vn) and distributed under the
> same license (GPL-3.0-or-later). See [NOTICE](NOTICE) and
> [CHANGES-HITECHCLOUD.md](CHANGES-HITECHCLOUD.md). It is not made or endorsed by the Nimbra
> authors.
<!-- /hitechcloud:keep -->

<p align="center">
  <img src=".github/assets/screens/en-inbox-light.png" alt="The inbox in light" width="24%" />
  <img src=".github/assets/screens/en-thread-dark.png" alt="A signed conversation, in dark" width="24%" />
  <img src=".github/assets/screens/en-compose.png" alt="Writing with attachments" width="24%" />
  <img src=".github/assets/screens/en-security.png" alt="Signing and encrypting with S/MIME or OpenPGP" width="24%" />
</p>

## Features

- **Your accounts.** Gmail, Microsoft, JMAP and any address with IMAP and SMTP servers, found for you or typed in. Several at once, in the order you choose, with All inboxes. See [Accounts](#accounts).
- **Split inbox.** Any account's inbox divided into People, Notifications and Newsletters, or Important and Other, as chips with their unread counts, or left whole, and threads under Today and Earlier.
- **Threads that read well.** Earlier messages folded into one line each, the latest in full with its attachments, and HTML mail in a locked-down view with remote images only when you allow them.
- **Verified senders.** A company's own logo (BIMI) with a check when its certificate says the logo is theirs, and S/MIME and OpenPGP signatures checked. Sign and encrypt with your own certificate or key.
- **Gatekeeper.** The first mail from someone you don't know waits out of your inbox, without a notification, until you accept or block them, with Undo; turn it on for each account in Settings.
- **One tap for the usual.** Done, Snooze, Trash, Reply and Forward float at the bottom of every thread; swipe a row for Done, Snooze or Trash, or touch and hold it for the rest.
- **Snooze and reminders.** Later today, tomorrow, this weekend or next week, or any date and time; **Only if nobody replies** makes it a reminder, and it comes back on time.
- **Writing.** From any account or address, recipients as chips with suggestions, the signature under what you write, a formatting bar, attachments, Undo after Send, and Send later, with a Scheduled list of what is waiting.
- **Templates.** Keep the messages you write often, pictures too, and add one from the composer's bar or start a new message from it in Mailboxes. Every account uses the same ones, and a settings backup carries them.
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

**HiTechCloud's releases send none.** The app has the code for two anonymous counts (how many phones open it each day, and how many times), which only a build given a PostHog key sends, and HiTechCloud's builds are given none. Such a build would send this one event each time it comes to the front to [PostHog](https://posthog.com):

```json
{
  "api_key": "<HiTechCloud Mail's PostHog project key: public, and can only send events>",
  "event": "app_opened",
  "distinct_id": "<random, new for every event>",
  "properties": {
    "$process_person_profile": false,
    "$geoip_disable": true,
    "first_today": true,
    "app_version": "0.1.0",
    "os": "android",
    "os_version": "16"
  }
}
```

- `os` is `android`, as the other apps' are `macos`, `windows`, `linux` and `ios`, and `os_version` is the Android major version.
- `first_today` is true on the first open of the day on that device. Counting those gives daily users; counting every event gives opens. The day of the last open is kept on the device and never sent.
- `distinct_id` is random and new every time, so two opens can't be linked to each other or to you. `$process_person_profile: false` tells PostHog to keep no profile, and `$geoip_disable: true` to skip working out where you are.
- **Never sent:** your name, your addresses, your accounts or which providers you use, anything about your mail (senders, subjects, counts, labels), what you do in the app, crash data, or any ID that lasts beyond one event.
- Nothing is sent from debug builds, test runs, builds made without `HITECHCLOUD_MAIL_POSTHOG_KEY` (any build you make yourself), or while you're offline. Settings › Privacy & Security › Anonymous usage counts turns it off.

[`background/UsageCounts.kt`](app/src/main/java/vn/hitechcloud/mail/background/UsageCounts.kt) is all of the code, and its tests fail if the event ever carries anything more.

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

## Contributing

Bug fixes are welcome; for anything bigger, start a discussion first. The app follows the iOS app, so a feature lands here the way it works there. [CONTRIBUTING.md](CONTRIBUTING.md) has how to run it, what a good change looks like, and the commit style ([Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)).
Found a security problem? Report it privately: see [SECURITY.md](SECURITY.md).
Questions or ideas? Talk to us on [HiTechCloud Support](https://support.hitechcloud.vn).

## License

HiTechCloud Mail is free software, licensed under the GNU General Public License v3.0 or later ([LICENSE](LICENSE)), with an additional permission for app stores ([APP_STORE_EXCEPTION.md](APP_STORE_EXCEPTION.md)): anyone may ship HiTechCloud Mail or a fork through the App Store, Google Play or the Microsoft Store, as long as its source stays available under the same license. Versions released before this change were MIT ([docs/license-history/MIT-LICENSE.txt](docs/license-history/MIT-LICENSE.txt)).

Geist and Instrument Serif are under the [SIL Open Font License](licenses/).
