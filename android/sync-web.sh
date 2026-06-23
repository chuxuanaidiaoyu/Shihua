#!/usr/bin/env bash
# 把根目录最新的网页应用（index.html + assets）同步进 Android assets。
# 改完根目录的 index.html 后，构建前先跑一次：bash android/sync-web.sh
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$DIR/.." && pwd)"
DEST="$DIR/app/src/main/assets"
mkdir -p "$DEST/assets/avatars"
cp "$ROOT/index.html" "$DEST/index.html"
cp -r "$ROOT/assets/avatars/." "$DEST/assets/avatars/"
echo "Synced web app into android/app/src/main/assets"
