# SandAppBox

An Android app that gives you pretend phones ("boxes") inside your real one. Each box has its
own home screen and its own Phone, Messages, Contacts, Notes, Camera, Gallery, Calculator and
Settings. Nothing in a box touches the real phone, and boxes don't share data with each other.

## How it stays separate

- **No permissions.** The app requests no Android permissions, so the system denies it the internet,
  contacts, SMS, calls, camera, microphone, location and shared storage. A test fails if one is added.
- **Private storage.** Boxes are saved in the app's private folder and left out of backups.
- **Own clipboard.** Copy and paste work inside a box but not to or from the phone.
- **Hidden screen.** Screenshots, screen recording and the recent-apps preview are blocked.

Calls, message replies and photos are simulated.

## Limits

- It does not run other installed apps (WhatsApp, games, APK files) inside a box.
- Typing uses the phone's own keyboard. The app asks it not to learn from what you type, but the
  keyboard decides whether to respect that.
- The clock shows the phone's real time.
- Uninstalling the app, or clearing its storage, erases every box.

## Build

Needs JDK 17 or newer and the Android SDK (platform 36). Android Studio can open the folder directly.

    ./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
    ./gradlew testDebugUnitTest    # set SCREENSHOTS=/some/folder to save pictures of the screens

Runs on Android 8.0 and newer.
