# Lifeline

An Android app that turns your call log into a branching tree of the people you talk to.
Thicker branches mean more contact; dashed, faded branches mean someone is going quiet.

- **Tree**: your contacts as branches (7 days / 30 days / 1 year / all time)
- **People**: everyone, ranked by contact
- **Person detail**: call stats, 12-week rhythm, recent calls, Call button, hide from tree
- **Insights**: who is fading, new branches, which weekdays you talk most
- **Privacy**: permission status, sample data switch, hidden people, reset

Everything is computed on the phone. The app declares only the `READ_CALL_LOG` permission and has no internet access.

## Get the APK

1. Open the **Actions** tab of this repository and run **Build APK** (it also runs on every push to `main`).
2. When it finishes, open the **Releases** page and download `app-debug.apk`.
3. On your Android phone, open the downloaded file and allow "Install unknown apps" for your browser when asked.
4. Open Lifeline and allow call log access.

Android only: iOS does not let apps read the call log.
Google Play restricts call-log access, so this is meant for personal sideloaded use.

## Build locally

Open the folder in Android Studio (Koala or newer) and press Run, or run `gradle assembleDebug` with JDK 17 and the Android SDK installed.
