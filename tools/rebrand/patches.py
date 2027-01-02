# SPDX-License-Identifier: GPL-3.0-or-later
#
# HiTechCloud Mail: the repository-specific part of the rebrand (see rebrand.py).
# Each change is a plain text replacement or a small edit that is skipped, with a
# warning, when upstream has changed the spot it applies to, so a rerun after an
# upstream merge never breaks silently: read the warnings.

import re
import shutil
from pathlib import Path

WARNINGS = []


def warn(msg):
    WARNINGS.append(msg)
    print(f"warning: {msg}")


def edit(root: Path, rel: str, old: str, new: str, regex=False, count=0, optional=False):
    """Replaces `old` by `new` in `rel`. Quiet when `new` is already there (a rerun)."""
    path = root / rel
    if not path.exists():
        if not optional:
            warn(f"{rel}: missing")
        return
    text = path.read_text(encoding="utf-8")
    if not regex and old in new and new in text:
        return  # already applied (the replacement keeps the original text)
    if regex:
        out, n = re.subn(old, new, text, count=count, flags=re.M)
    else:
        n = text.count(old)
        out = text.replace(old, new) if n else text
    if n == 0:
        if (regex or new not in text) and not optional:
            warn(f"{rel}: not found: {old[:70]!r}")
        return
    path.write_text(out, encoding="utf-8")


def remove(root: Path, rel: str):
    path = root / rel
    if path.is_dir():
        shutil.rmtree(path)
    elif path.exists():
        path.unlink()


# --------------------------------------------------------------------------------------
# Every repository.

RUNNERS = [
    (r"blacksmith-\d+vcpu-ubuntu-(\d{2})(\d{2})-arm", r"ubuntu-\1.\2-arm"),
    (r"blacksmith-\d+vcpu-ubuntu-(\d{2})(\d{2})", r"ubuntu-\1.\2"),
    (r"blacksmith-\d+vcpu-macos-(\d+)", r"macos-\1"),
    (r"blacksmith-\d+vcpu-windows-(\d{4})", r"windows-\1"),
]

BOT_NAME = "github-actions[bot]"
BOT_EMAIL = "41898828+github-actions[bot]@users.noreply.github.com"


def workflows(root: Path):
    wf = root / ".github" / "workflows"
    if not wf.is_dir():
        return
    for p in sorted(wf.glob("*.yml")):
        text = p.read_text(encoding="utf-8")
        out = text
        for pat, rep in RUNNERS:
            out = re.sub(pat, rep, out)
        # Upstream's maintainer identity on release commits: the Actions bot instead.
        out = out.replace('git config user.name "Luan Gjokaj"', f'git config user.name "{BOT_NAME}"')
        out = re.sub(r'git config user\.email "[^"]*luangjokaj[^"]*"',
                     f'git config user.email "{BOT_EMAIL}"', out)
        if out != text:
            p.write_text(out, encoding="utf-8")


def before(repo: str, root: Path):
    pass


def after(repo: str, root: Path):
    workflows(root)
    {"core": core, "desktop": desktop, "android": android, "ios": ios, "tap": tap}[repo](root)
    if WARNINGS:
        print(f"{len(WARNINGS)} warnings: check the patches in tools/rebrand/patches.py")


# --------------------------------------------------------------------------------------
# hitechcloud-mail-desktop-core (from nimbra-mail/core)

def core(root: Path):
    # The phone setup file's 8-byte magic (it was the old name and "/1").
    edit(root, "crates/hitechcloud-mail-core/src/phone_setup.rs",
         'const MAGIC: &[u8; 8] = b"HITECHCLOUD_MAIL/1";', 'const MAGIC: &[u8; 8] = b"HITECH/1";')
    # Releases: versions may carry a suffix (0.1.132-hitechcloud.1), and the release
    # runs with the workflow's own token unless a RELEASE_TOKEN is given.
    rel = "scripts/release"
    edit(root, rel,
         r'[[ "$VERSION" =~ ^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$ ]]',
         r'[[ "$VERSION" =~ ^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(-[0-9A-Za-z.-]+)?$ ]]')
    edit(root, rel,
         'new = tuple(int(x) for x in sys.argv[1].split("."))\n'
         'last = tuple(int(x) for x in sys.argv[2].split(".")) if sys.argv[2] else None\n'
         'sys.exit(0 if last is None or new > last else 1)',
         '# Semantic versions: 0.1.132-hitechcloud.2 is newer than 0.1.132-hitechcloud.1, and\n'
         '# a first 0.1.132-hitechcloud.1 is newer than the upstream 0.1.132 it is built on.\n'
         'def key(v):\n'
         '    base, _, pre = v.partition("-")\n'
         '    nums = tuple(int(x) for x in base.split("."))\n'
         '    if not pre:\n'
         '        return nums, (1,)\n'
         '    parts = tuple((0, int(p), "") if p.isdigit() else (1, 0, p) for p in pre.split("."))\n'
         '    return nums, (0,) + parts\n'
         'new = key(sys.argv[1])\n'
         'last = key(sys.argv[2]) if sys.argv[2] else None\n'
         'if last and "-" not in sys.argv[2] and "-" in sys.argv[1] and new[0] == last[0]:\n'
         '    sys.exit(0)\n'
         'sys.exit(0 if last is None or new > last else 1)')
    wf = ".github/workflows/release.yml"
    edit(root, wf,
         '''      - name: RELEASE_TOKEN is set
        env:
          RELEASE_TOKEN: ${{ secrets.RELEASE_TOKEN }}
        run: |
          if [ -z "$RELEASE_TOKEN" ]; then
            echo "::error::Add the RELEASE_TOKEN secret to the release environment (docs/releasing.md)."
            exit 1
          fi
''',
         '''      - name: RELEASE_TOKEN or the workflow's token
        env:
          RELEASE_TOKEN: ${{ secrets.RELEASE_TOKEN }}
        run: |
          if [ -z "$RELEASE_TOKEN" ]; then
            echo "::notice::No RELEASE_TOKEN: the workflow's own token pushes the release commit and tag."
          fi
''')
    edit(root, wf, "token: ${{ secrets.RELEASE_TOKEN }}",
         "token: ${{ secrets.RELEASE_TOKEN || github.token }}")
    edit(root, wf, "GH_TOKEN: ${{ secrets.RELEASE_TOKEN }}",
         "GH_TOKEN: ${{ secrets.RELEASE_TOKEN || github.token }}")
    edit(root, wf, '''if [[ ! "$VERSION" =~ ^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$ ]]; then
            echo "::error::The version must be X.Y.Z, like 0.2.0 (no v)."''',
         '''if [[ ! "$VERSION" =~ ^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(-[0-9A-Za-z.-]+)?$ ]]; then
            echo "::error::The version must be X.Y.Z or X.Y.Z-suffix, like 0.1.132-hitechcloud.1 (no v)."''')
    edit(root, wf, "description: Version to release, X.Y.Z (no v)",
         "description: Version to release, X.Y.Z or X.Y.Z-hitechcloud.N (no v)")


# --------------------------------------------------------------------------------------
# hitechcloud-mail-desktop (from nimbra-mail/desktop)

def desktop(root: Path):
    pass


# --------------------------------------------------------------------------------------
# hitechcloud-mail-android (from nimbra-mail/android)

# The app's own version: raise it here and in app/build.gradle.kts, with versionCode.
ANDROID_APP_VERSION = "1.1.0"
ANDROID_CORE_VERSION = "0.1.149-hitechcloud.1"
# HiTechCloudMailCoreAndroid.zip of that release (hitechcloud-mail-desktop-core): set by
# hand after the core release, as upstream does. Empty: CI builds the engine from core's main.
ANDROID_CORE_SHA256 = "b9354d74274b6972dcb744d5e9935a46438e892b377afd07f76e68409248bc14"

README_BANNER = """<!-- hitechcloud:keep -->
> **HiTechCloud Mail for Android** is a modified version of
> [Nimbra for Android](https://github.com/nimbra-mail/android) by Luan Gjokaj and the Nimbra
> contributors, rebranded by [HiTechCloud](https://hitechcloud.vn) and distributed under the
> same license (GPL-3.0-or-later). See [NOTICE](NOTICE) and
> [CHANGES-HITECHCLOUD.md](CHANGES-HITECHCLOUD.md). It is not made or endorsed by the Nimbra
> authors.
<!-- /hitechcloud:keep -->

"""


def android(root: Path):
    # The engine: our core's release, by version and checksum.
    edit(root, "gradle.properties", r"^hitechcloudmail\.core\.version=.*$",
         f"hitechcloudmail.core.version={ANDROID_CORE_VERSION}", regex=True)
    if re.fullmatch(r"[0-9a-f]{64}", ANDROID_CORE_SHA256):
        edit(root, "gradle.properties", r"^hitechcloudmail\.core\.sha256=.*$",
             f"hitechcloudmail.core.sha256={ANDROID_CORE_SHA256}", regex=True)
    else:
        edit(root, "gradle.properties", r"^hitechcloudmail\.core\.sha256=.*$",
             "hitechcloudmail.core.sha256=", regex=True)
    # The version: HiTechCloud's own since 1.1.0 (upstream's with "-hitechcloud.N" before it).
    edit(root, "app/build.gradle.kts", r'^(\s*versionName = )"[^"]*"$',
         rf'\g<1>"{ANDROID_APP_VERSION}"', regex=True)
    # Who reviews: HiTechCloud's maintainer, not upstream's.
    edit(root, ".github/CODEOWNERS", "* @luangjokaj", "* @thanhan92f1")
    # Upstream's showcase picture shows its own logo and name: dropped.
    remove(root, ".github/assets/showcase.png")
    edit(root, "README.md", r'<p align="center">\s*(<img src="\.github/assets/showcase\.png"[^>]*>)?\s*</p>\n\n?',
         "", regex=True, optional=True)
    readme = root / "README.md"
    text = readme.read_text(encoding="utf-8")
    if "is a modified version of" not in text:
        lines = text.split("\n")
        # After the first heading or the leading HTML block's end.
        at = next((i + 1 for i, l in enumerate(lines) if l.startswith("# ") or l.strip() == "</div>"), 0)
        lines.insert(at, "\n" + README_BANNER.rstrip("\n"))
        readme.write_text("\n".join(lines), encoding="utf-8")
    edit(root, "README.md",
         'img src="https://img.shields.io/badge/chat-Discord-5865F2?style=flat&logo=discord&logoColor=white" alt="Discord"',
         'img src="https://img.shields.io/badge/support-HiTechCloud-1a8fd0?style=flat" alt="HiTechCloud Support"')
    edit(root, "README.md", '<a href="https://support.hitechcloud.vn">Discord</a>',
         '<a href="https://support.hitechcloud.vn">Support</a>')
    edit(root, "README.md", "git clone https://github.com/hitechcloudvn/hitechcloud-mail-android\ncd android\n",
         "git clone https://github.com/hitechcloudvn/hitechcloud-mail-android\ncd hitechcloud-mail-android\n")
    edit(root, "README.md", "isn't on Google Play yet. To try it, build it with Android Studio or Gradle:",
         "isn't on Google Play yet. Each [release](https://github.com/hitechcloudvn/hitechcloud-mail-android/releases) "
         "carries an APK built by CI, not signed with a HiTechCloud release key (see its notes). "
         "Or build it with Android Studio or Gradle:")
    # CI: lint and the release build (unsigned: no keystore here) too, and the APK kept.
    edit(root, ".github/workflows/ci.yml",
         """      - name: Build and test
        working-directory: android
        run: ./gradlew assembleDebug testDebugUnitTest
""",
         """      - name: Build and test
        working-directory: android
        run: ./gradlew assembleDebug testDebugUnitTest assembleRelease
      # Lint, reported but not blocking: upstream never ran the full lint and has findings
      # of its own (NewApi on java.time below API 34, among others). The release build's
      # fatal checks (lintVitalRelease) do block, above.
      - name: Lint (report only)
        working-directory: android
        continue-on-error: true
        run: ./gradlew lintDebug
      - uses: actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02 # v4.6.2
        if: always()
        with:
          name: lint-report
          path: android/app/build/reports/lint-results-debug.*
          if-no-files-found: ignore
      # The release build, not signed (HiTechCloud's release key is not in CI yet).
      - uses: actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02 # v4.6.2
        with:
          name: hitechcloud-mail-android-unsigned
          path: android/app/build/outputs/apk/release/*.apk
          if-no-files-found: error
""")
    # App passwords: each provider's own help page (upstream's help site is gone).
    edit(root, "app/src/main/java/vn/hitechcloud/mail/engine/AppPasswordHelp.kt",
         """/** The help page's section on making an app password with this provider. */
val AppPasswordProvider.helpUrl: String
    get() {
        val section = when (this) {
            AppPasswordProvider.GOOGLE -> "gmail"
            AppPasswordProvider.YAHOO -> "yahoo"
            AppPasswordProvider.AOL -> "aol"
            AppPasswordProvider.APPLE -> "icloud"
        }
        return "https://support.hitechcloud.vn$section"
    }""",
         """/** The provider's own help page on making an app password. */
val AppPasswordProvider.helpUrl: String
    get() = when (this) {
        AppPasswordProvider.GOOGLE -> "https://support.google.com/accounts/answer/185833"
        AppPasswordProvider.YAHOO -> "https://help.yahoo.com/kb/SLN15241.html"
        AppPasswordProvider.AOL -> "https://help.aol.com/articles/Create-and-manage-app-password"
        AppPasswordProvider.APPLE -> "https://support.apple.com/102654"
    }""")
    edit(root, "app/src/test/java/vn/hitechcloud/mail/model/ImapSetupTest.kt",
         'assertEquals("https://support.hitechcloud.vn$section", refusal.help)',
         'assertEquals(PROVIDER_HELP.getValue(section), refusal.help)')
    edit(root, "app/src/test/java/vn/hitechcloud/mail/model/ImapSetupTest.kt",
         "    @Test fun anAppPasswordSaysHowPerProvider() {",
         """    private val PROVIDER_HELP = mapOf(
        "gmail" to "https://support.google.com/accounts/answer/185833",
        "yahoo" to "https://help.yahoo.com/kb/SLN15241.html",
        "aol" to "https://help.aol.com/articles/Create-and-manage-app-password",
        "icloud" to "https://support.apple.com/102654",
    )

    @Test fun anAppPasswordSaysHowPerProvider() {""")
    # The link scheme is hitechcloud-mail (the engine's), not the lone identifier.
    edit(root, "app/src/main/java/vn/hitechcloud/mail/model/AppModelLinks.kt",
         '.equals("hitechcloudmail", ignoreCase = true)', '.equals("hitechcloud-mail", ignoreCase = true)')
    # The release build runs lint's fatal checks. InvalidFragmentVersionForActivityResult
    # fires on MainActivity, a ComponentActivity (no fragments), because Firebase brings an
    # old androidx.fragment in: a false positive upstream never met (its CI builds debug only).
    edit(root, "app/build.gradle.kts", "    buildFeatures {\n",
         "    lint {\n"
         "        // HiTechCloud Mail: MainActivity is a ComponentActivity, not a FragmentActivity.\n"
         '        disable += "InvalidFragmentVersionForActivityResult"\n'
         "    }\n\n"
         "    buildFeatures {\n")
    # NewApi is fatal: a call above minSdk 29 crashes on Android 10-13.
    edit(root, "app/build.gradle.kts",
         '        disable += "InvalidFragmentVersionForActivityResult"\n',
         '        disable += "InvalidFragmentVersionForActivityResult"\n'
         "        // A call above minSdk crashes on older Android: fail the build (lintVitalRelease).\n"
         '        fatal += "NewApi"\n')
    # LocalDate.ofInstant is API 34; upstream's isToday called it with minSdk 29.
    edit(root, "app/src/main/java/vn/hitechcloud/mail/model/Display.kt",
         "== LocalDate.ofInstant(now, zone)", "== now.atZone(zone).toLocalDate()")
    edit(root, "app/src/main/java/vn/hitechcloud/mail/model/Display.kt",
         "import java.time.LocalDate\n", "", optional=True)
    # canScheduleExactAlarms is API 31: before Android 12 exact alarms need no permission.
    edit(root, "app/src/main/java/vn/hitechcloud/mail/background/SnoozeAlarms.kt",
         "            if (alarms.canScheduleExactAlarms()) {",
         "            // Before Android 12 exact alarms need no permission (canScheduleExactAlarms is API 31).\n"
         "            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {")
    edit(root, "app/src/main/java/vn/hitechcloud/mail/background/SnoozeAlarms.kt",
         "import android.content.Intent\n", "import android.content.Intent\nimport android.os.Build\n")
    # The launcher icon: the adaptive one icons.py writes, round too.
    edit(root, "app/src/main/AndroidManifest.xml",
         '        android:icon="@mipmap/ic_launcher"\n',
         '        android:icon="@mipmap/ic_launcher"\n        android:roundIcon="@mipmap/ic_launcher_round"\n')
    # No push server is run for HiTechCloud Mail yet (rebrand.py's PUSH_HOST does not
    # resolve): say so where the address is set.
    edit(root, "app/src/main/java/vn/hitechcloud/mail/background/PushStore.kt",
         '    const val SERVER_URL = "https://push-mail.hitechcloud.vn"',
         '    // HiTechCloud Mail: no push server runs at this address yet, so push stays off until\n'
         '    // one is deployed (and Firebase is set up for the build). See CHANGES-HITECHCLOUD.md.\n'
         '    const val SERVER_URL = "https://push-mail.hitechcloud.vn"')


# --------------------------------------------------------------------------------------
# hitechcloud-mail-ios (from nimbra-mail/ios)

def ios(root: Path):
    pass


# --------------------------------------------------------------------------------------
# homebrew-tap

def tap(root: Path):
    pass
