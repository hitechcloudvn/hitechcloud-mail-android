<p align="center"><img src="images/banner-en.png" alt="HiTechCloud Mail for Android"></p>

# HiTechCloud Mail for Android: showcase

**English** · [Tiếng Việt](SHOWCASE.vi.md) · [Back to README](../../README.md)

A native mail app for Android 10 and later that keeps your mail on the phone.

Download: [PowerPoint](hitechcloud-mail-android-en.pptx) · [PDF](hitechcloud-mail-android-en.pdf) · In Vietnamese: [full deck](hitechcloud-mail-android-day-du-vi.pptx), [catalog](hitechcloud-mail-android-catalog-vi.pdf), [handbook](hitechcloud-mail-android-so-tay-ky-thuat-vi.pdf), [guides](../vi/README.md)

## Mail without a middleman

| Before | With this project |
| --- | --- |
| Many mail apps read your mailbox on their servers | The app connects straight to your mail provider |
| Newsletters bury personal mail | The inbox splits into People, Notifications and Newsletters |
| A forged sender looks like the real one | BIMI logos, S/MIME and OpenPGP signatures are checked |

## What you can do in the app

<img src="images/features-en.png" alt="Split inbox; Snooze and remind; Undo and send later; Signed and encrypted; Gatekeeper; Tablet and foldable">

## Screenshots

**Inbox in the light theme**

<img src="../../.github/assets/screens/en-inbox-light.png" alt="Inbox in the light theme">

**Signed conversation, dark theme**

<img src="../../.github/assets/screens/en-thread-dark.png" alt="Signed conversation, dark theme">

**The same inbox in Vietnamese**

<img src="../../.github/assets/screens/vi-inbox-light.png" alt="The same inbox in Vietnamese">

## From server to screen

<img src="images/flow-en.png" alt="Account → Engine → Encrypted store → App">

## How the project is built

| Part | What it does |
| --- | --- |
| app/ | The Android app: Kotlin, Jetpack Compose |
| Mail engine | Prebuilt from hitechcloud-mail-core, checked against its SHA-256 |
| Push client | Built in, switched off until a relay is running |
| docs/ | Development guide, architecture and telemetry |

## Install it

1. Download the debug-signed APK from Releases
2. Allow your browser to install apps when Android asks
3. Add an account. Gmail needs an app password for now
4. Turn on Gatekeeper and split inbox per account in Settings

```bash
gh repo clone hitechcloudvn/hitechcloud-mail-android
cd hitechcloud-mail-android

# JDK 17 and the Android SDK, no Rust needed
./gradlew installDebug

# look around with sample mail, no account
adb shell am start -n vn.hitechcloud.mail/.MainActivity \
  --ez signedIn true
```

## Current state

- **Test signature.** The APK has a test key. A later release with another key needs a fresh install
- **Checked every 15 minutes.** Push is not running yet, so background mail arrives on a timer
- **Not on Google Play.** Install by hand from the releases page
- **No POP3 or Exchange EWS.** ActiveSync is not supported either

## Deck preview

[<img src="images/deck-en.png" alt="Deck preview">](hitechcloud-mail-android-en.pdf)
