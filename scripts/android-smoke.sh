#!/usr/bin/env bash
set -euo pipefail
mkdir -p test-results
trap 'adb logcat -d > test-results/logcat.txt || true; adb shell screencap -p /sdcard/test.png && adb pull /sdcard/test.png test-results/screen.png || true' EXIT
adb wait-for-device
apk=$(find artifacts -type f -name '*x86_64*.apk' | head -n 1)
if [[ -z "$apk" ]]; then apk=$(find artifacts -type f -name '*universal*.apk' | head -n 1); fi
if [[ -z "$apk" ]]; then apk=$(find artifacts -type f -name '*.apk' | head -n 1); fi
test -n "$apk"
adb install -r "$apk"
adb shell am start -W -n com.termux/com.termux.app.TermuxActivity
for i in $(seq 1 90); do
  if adb shell run-as com.termux test -x files/usr/bin/bash; then break; fi
  sleep 2
done
adb shell run-as com.termux test -x files/usr/bin/bash
adb shell pidof com.termux
# Trigger a battery update after bootstrap creates HOME.
adb shell dumpsys battery set level 73
for i in $(seq 1 20); do
  if adb shell run-as com.termux cat files/home/.mraprguild-battery 2>/dev/null | grep -q "73%"; then break; fi
  sleep 1
done
adb shell run-as com.termux cat files/home/.mraprguild-battery | grep "73%"
adb shell dumpsys battery reset
# Exercise the actual installed bootstrap under the app UID.
adb shell 'run-as com.termux env PREFIX=/data/data/com.termux/files/usr HOME=/data/data/com.termux/files/home PATH=/data/data/com.termux/files/usr/bin:/system/bin LD_LIBRARY_PATH=/data/data/com.termux/files/usr/lib /data/data/com.termux/files/usr/bin/bash -c "set -e; echo TERMINAL_OK; command -v pkg; command -v apt; apt --version; printf test > /data/data/com.termux/files/home/.ci-smoke; cat /data/data/com.termux/files/home/.ci-smoke; rm /data/data/com.termux/files/home/.ci-smoke"' | tee test-results/terminal.txt
grep -q TERMINAL_OK test-results/terminal.txt
# Send a command through the visible terminal, not just the app UID shell.
sleep 3
adb shell "input text 'echo%sMRAPRGUILD_UI_OK%s>%s/data/data/com.termux/files/home/.ci-ui'"
adb shell input keyevent 66
for i in $(seq 1 20); do
  if adb shell run-as com.termux cat files/home/.ci-ui 2>/dev/null | grep -q MRAPRGUILD_UI_OK; then
    echo UI_COMMAND_OK | tee -a test-results/terminal.txt
    adb shell run-as com.termux rm files/home/.ci-ui
    exit 0
  fi
  sleep 2
done
echo "Visible terminal command did not complete" >&2
exit 1
