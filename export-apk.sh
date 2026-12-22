#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh gradlew :app:exportHuaweiStoreUpdate
apk="app/build/outputs/Huawei Store Update/Huawei Store Update.apk"
test -s "$apk"
printf '%s\n' "$PWD/$apk"
