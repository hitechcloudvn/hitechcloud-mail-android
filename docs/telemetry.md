# Telemetry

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

[`background/UsageCounts.kt`](../app/src/main/java/vn/hitechcloud/mail/background/UsageCounts.kt) is all of the code, and its tests fail if the event ever carries anything more.

[Back to README](../README.md)
