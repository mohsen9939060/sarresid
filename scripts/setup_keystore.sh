#!/usr/bin/env bash
# keystore را از Secret گیت‌هاب بازسازی می‌کند و مسیرش را در KEYSTORE_FILE می‌گذارد.
# KEYSTORE_REQUIRED=1 یعنی نبودن Secret ها خطا است (برای Release).
set -euo pipefail

missing=""
for v in KEYSTORE_BASE64 KEYSTORE_PASSWORD KEY_ALIAS KEY_PASSWORD; do
  if [ -z "${!v:-}" ]; then missing="$missing $v"; fi
done

if [ -n "$missing" ]; then
  if [ "${KEYSTORE_REQUIRED:-0}" = "1" ]; then
    echo "::error::این Secret ها تنظیم نشده‌اند:$missing . بخش «امضای APK» در docs/Manual.html را ببین."
    exit 1
  fi
  echo "Secret های امضا کامل نیستند؛ ساخت با کلید debug پیش‌فرض ادامه می‌یابد."
  exit 0
fi

KS="${RUNNER_TEMP:-/tmp}/sarresid-release.jks"
printf '%s' "$KEYSTORE_BASE64" | base64 -d > "$KS"
chmod 600 "$KS"
echo "KEYSTORE_FILE=$KS" >> "$GITHUB_ENV"
echo "keystore آماده شد."
