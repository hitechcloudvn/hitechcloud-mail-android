#!/usr/bin/env bash
# Pictures of the debug build on its sample mail (no account, no network), from the emulator or
# phone adb sees: scripts/screenshots.sh <apk> <folder>
set -euo pipefail
apk=$1 out=$2 app=vn.hitechcloud.mail
mkdir -p "$out"
adb install -r "$apk"
adb shell pm grant $app android.permission.POST_NOTIFICATIONS || true
# A clean status bar: 9:41, full battery and signal, no notifications.
adb shell settings put global sysui_demo_allowed 1
bar() { adb shell am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
bar enter
bar clock -e hhmm 0941
bar battery -e level 100 -e plugged false
bar network -e wifi show -e level 4 -e fully true
bar notifications -e visible false

shot() { # <name> <seconds> <extras…>
  local name=$1 wait=$2; shift 2
  adb shell am force-stop $app
  adb shell am start -W -n $app/.MainActivity --ez signedIn true "$@" >/dev/null
  sleep "$wait"
  # Then each of $taps, by the words on it; a thread's name after "pick:" taps its avatar.
  local step at words
  while IFS= read -r step; do
    [ -n "$step" ] || continue
    words=${step#pick:}
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null </dev/null
    adb pull -q /sdcard/ui.xml "$out/.ui.xml"
    at=$(python3 - "$out/.ui.xml" "$words" <<'PY'
import re, sys
import xml.etree.ElementTree as tree
nodes = list(tree.parse(sys.argv[1]).iter("node"))
exact = [n for n in nodes if sys.argv[2] in (n.get("text"), n.get("content-desc"))]
for node in exact or [n for n in nodes if sys.argv[2] in n.get("text", "") + n.get("content-desc", "")]:
    a, b, c, d = map(int, re.findall(r"\d+", node.get("bounds")))
    print((a + c) // 2, (b + d) // 2)
    break
PY
)
    [ -n "$at" ] || { echo "nothing named $words on screen" >&2; exit 1; }
    [ "$words" = "$step" ] || at="95 ${at#* }"
    adb shell input tap $at </dev/null
    sleep 4
  done <<<"${taps:-}"
  adb exec-out screencap -p > "$out/$name.png"
}

for language in vi-VN en-US; do
  adb shell cmd locale set-app-locales $app --locales $language
  l=${language%-*}
  # What is tapped, as the app says it.
  words=app/src/main/res/values; [ $l = vi ] && words=$words-vi
  named() { sed -n "s/.*name=\"$1\">\(.*\)<.*/\1/p" $words/strings*.xml | head -1; }
  menu=$(named mailboxes) search=$(named search_mail) starred=$(named mailbox_starred)
  for night in no yes; do
    adb shell cmd uimode night $night
    look=light; [ $night = yes ] && look=dark
    shot "$l-inbox-$look" 9
    taps="Q4 launch plan" shot "$l-thread-$look" 7
    taps="$menu" shot "$l-drawer-$look" 7
  done
  adb shell cmd uimode night no
  taps="pick:Q4 launch plan" shot "$l-selecting" 7
  taps="$search" shot "$l-search" 7
  taps="$menu"$'\n'"$starred" shot "$l-mailbox" 7
  shot "$l-compose" 8 --es compose attachments
  shot "$l-settings" 7 --es present settings
  shot "$l-appearance" 7 --es present settings --es settings appearance
  shot "$l-security" 7 --es present settings --es settings security
  shot "$l-add-account" 7 --es present add-account
  shot "$l-inbox-zero" 7 --es present inbox-zero
done
rm -f "$out/.ui.xml"
