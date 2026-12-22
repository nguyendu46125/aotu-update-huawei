#!/bin/sh
set -eu
adb="${ANDROID_HOME:-$HOME/Android/Sdk}/platform-tools/adb"
if [ ! -x "$adb" ]; then adb=adb; fi
"$adb" shell '
set -e
if pidof shizuku_server >/dev/null; then
    echo "Shizuku đang chạy."
    exit 0
fi
apk=$(pm path moe.shizuku.privileged.api)
apk=${apk#package:}
starter="${apk%/*}/lib/arm64/libshizuku.so"
test -x "$starter" || { echo "Không tìm thấy Shizuku ARM64."; exit 1; }
"$starter"
sleep 2
pidof shizuku_server
'
