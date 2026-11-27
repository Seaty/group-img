#!/usr/bin/env bash
set -euo pipefail

apk="${1:-app/build/outputs/apk/debug/app-debug.apk}"
aapt="${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK}/build-tools/35.0.0/aapt"
permissions="$("$aapt" dump permissions "$apk")"
printf '%s\n' "$permissions"

actual="$(printf '%s\n' "$permissions" |
  awk -F"'" '/^uses-permission/ { print $2 }' | LC_ALL=C sort -u)"
expected="$(LC_ALL=C sort <<'PERMISSIONS'
android.permission.READ_EXTERNAL_STORAGE
android.permission.READ_MEDIA_IMAGES
android.permission.READ_MEDIA_VIDEO
android.permission.READ_MEDIA_VISUAL_USER_SELECTED
PERMISSIONS
)"

# AndroidX may add an app-scoped signature permission for non-exported dynamic receivers.
actual="$(printf '%s\n' "$actual" |
  awk '$0 != "com.seaty.groupphoto.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"')"

diff -u <(printf '%s\n' "$expected") <(printf '%s\n' "$actual")
