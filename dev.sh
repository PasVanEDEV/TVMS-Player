#!/bin/zsh
# Local dev loop: start the Google TV emulator (if needed), build the debug APK, install and launch it.
# Usage: ./dev.sh          build + install + start
#        ./dev.sh stop     shut down the emulator
set -e
cd "$(dirname "$0")"

export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME="$HOME/Library/Android/sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
AVD=GoogleTV_34
APP=com.pasvanedev.tvmsstreamer.test/com.ipvio.stream.MainActivity

if [[ "$1" == "stop" ]]; then adb emu kill; exit 0; fi

if ! adb devices | grep -q "^emulator-"; then
  echo "Starting emulator $AVD..."
  nohup "$ANDROID_HOME/emulator/emulator" -avd "$AVD" -no-snapshot-save -gpu host -dns-server 1.1.1.1,8.8.8.8 >/dev/null 2>&1 &
  adb wait-for-device
  until [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do sleep 2; done
fi

./gradlew assembleDebug --console=plain -q
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -S -n "$APP"
adb forward tcp:8765 tcp:8765 >/dev/null  # phone page of the app: http://localhost:8765 on the Mac
echo "Running in the emulator."
