# Mono Launcher

A minimal Android home screen: a glance header with time, weather and reminders, folders, a favourites row, a dock, a learning page, and **Mono**, an assistant on the home screen that runs on Claude.

## Home screen

- **Glance header**: greeting, large clock, date, today's weather, and chips for battery, the next alarm (within 24 hours) and the next open reminder. Tap the time for alarms, the date for the calendar, the weather to refresh (long press to change city). Settings → Home screen → Clock style switches back to the classic clock and date tiles.
- **Weather** comes from [Open-Meteo](https://open-meteo.com) (free, no key). Only the city name you type is sent; location permission isn't used. It refreshes at most every 30 minutes.
- **Accent colours**: Cyan, Mint, Sunset, Violet, Gold and Rose (Settings → Look and wallpaper).
- **Double-tap empty space** on the home screen to toggle the torch (Settings → Home screen to turn off).
- **Smart app search**: type a sum such as `15% of 80 + 4` to get the answer (tap to copy); when no app matches, tap to search the web.
- Dock and shortcut fallbacks use drawn line icons instead of text symbols.

## Mono, the home screen assistant

Tap the **Ask Mono anything** bar or the robot. Mono can answer questions (with web search), open apps, open websites, set timers and alarms, and add apps to folders. The mic button asks by voice using the phone's speech recogniser.

It uses your own Anthropic API key (Settings → Assistant). The key is encrypted with an Android Keystore key and only sent to `api.anthropic.com` when you ask something. Requests use `claude-opus-5-5` at low effort with server-side refusal fallbacks enabled.

## Building

The app is plain Java with every view built in code, so it doesn't need Gradle or the Android Gradle plugin. `build.sh` compiles with `javac`, dexes with `d8` (or the standalone `dx`), and `tools/package_apk.py` encodes the manifest, packs the prebuilt resources and signs with APK Signature Scheme v2.

```sh
pip install pyaxml cryptography lxml
ANDROID_JAR=$ANDROID_HOME/platforms/android-35/android.jar \
D8=$ANDROID_HOME/build-tools/35.0.0/d8 \
SIGNING_KEY=path/to/mono-release.pem ./build.sh
```

Without `SIGNING_KEY` the APK is signed with a throwaway key and named `-test-signed`. Android only installs updates signed with the same key, so keep the release key safe and out of this repository.

GitHub Actions (`.github/workflows/build.yml`) runs the Robolectric smoke tests in `smoke/`, builds the APK, checks it with `apksigner`, `zipalign` and `aapt2`, and uploads it as an artifact. Add the release key as the `MONO_SIGNING_KEY_PEM` repository secret to get release-signed builds.

## History

0.10.2 was rebuilt from its APK (the original source wasn't available). 0.11.0 adds the assistant, regroups settings, updates window inset handling for Android 15 and slows the robot's fact bubbles to every three minutes. 0.16.0 adds the glance header, weather, accent colours, the double-tap torch, the calculator in app search and drawn dock icons. 0.16.1 makes the navigation bar fully transparent and lets dock and favourite icons sit on the wallpaper without dark discs. 0.16.2 hides the ask bar and the robot by default (turn them back on under Settings → Home screen → Ask bar and Assistant → Robot companion); the reminders chip on the glance card opens reminders, and a long press adds one by voice. Home now opens on the minimal clock page; swipe right (or press back) for the apps page and swipe left there to get back to the clock, and Settings → Home screen → Start on switches it back. 0.16.4 redraws the clock home as a dial: chunky two-tone time (hours white, minutes in the accent colour) inside arc gauges for battery, UV, how far through the day it is, and today's temperature. 0.16.5 opens home on the apps page again, with the dial clock one swipe right; Settings → Home screen → Start on still switches it to the clock. The glance card time is two-tone too, and there is a Lime accent.
