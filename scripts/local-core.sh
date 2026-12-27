#!/usr/bin/env bash
# Builds the app against a local checkout of hitechcloud-mail-core in ../core instead of the release
# pinned in gradle.properties, as the iOS app's scripts/local-core.sh does.
#
#   scripts/local-core.sh on       # the engine from ../core/android (build it first:
#                                  # ../core/scripts/build-android-core.sh)
#   scripts/local-core.sh off      # back to the release
#   scripts/local-core.sh status   # which one the build uses
#
# It sets `hitechcloudmail.core=local` in the gitignored local.properties; nothing committed changes.
set -euo pipefail
cd "$(dirname "$0")/.."
PROPS=local.properties
touch "$PROPS"
without() { grep -v '^hitechcloudmail\.core=' "$PROPS" || true; } # allow-legacy-search

case "${1:-status}" in
  on)
    [ -d ../core/android/jniLibs ] || echo "note: ../core/android/jniLibs is missing: run ../core/scripts/build-android-core.sh" >&2
    { without; echo "hitechcloudmail.core=local"; } > "$PROPS.tmp" && mv "$PROPS.tmp" "$PROPS"
    echo "The engine comes from ../core/android."
    ;;
  off)
    without > "$PROPS.tmp" && mv "$PROPS.tmp" "$PROPS"
    echo "The engine comes from the release in gradle.properties."
    ;;
  status)
    if grep -qx 'hitechcloudmail.core=local' "$PROPS"; then echo "local (../core/android)"; else echo "release ($(sed -n 's/^hitechcloudmail.core.version=//p' gradle.properties))"; fi # allow-legacy-search
    ;;
  *) echo "usage: scripts/local-core.sh on|off|status" >&2; exit 1 ;;
esac
