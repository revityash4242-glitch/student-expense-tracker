# FOCUSX — Simple interface, extra focus tools

FOCUSX is an experimental Android focus-app prototype with a deliberately simple dark interface.

## Features
- Choose distraction apps from the apps installed on your phone.
- Quick focus presets: 25, 45, and 60 minutes.
- Enter a custom session length from 1 to 180 minutes.
- Set a daily focus goal and see today's completed focus minutes and session count.
- View the 10 most recent recorded sessions.
- Foreground notification while a session is active and a simple interruption screen for selected apps.
- Settings and session history are stored locally on the phone; no account or server is required.

## Important limitations
This is an **experimental starter build**, not a tested, guaranteed, or tamper-proof blocker. It uses Android Usage Access to estimate which app is in the foreground. Android versions and phone manufacturers can delay or restrict background monitoring, so interruptions may be late or may not appear on some devices. A user can stop the session or revoke permission. Do not rely on it to block emergency, phone, accessibility, or other essential apps. Test with non-essential apps only.

The app does not read messages, passwords, or screen contents. The focus statistics are based on sessions recorded by the app and are not a complete measure of phone use.

## Build without Android Studio
1. Create a GitHub account and a new **private** repository named `FOCUSX`.
2. Extract this ZIP on your computer.
3. Upload the contents of the `FOCUSX` folder to the repository's main branch. Make sure the hidden `.github` folder is included.
4. Open the repository's **Actions** tab and select **Build FOCUSX APK**.
5. Click **Run workflow** if it has not started automatically.
6. When the run finishes successfully, open it and download the `FOCUSX-debug-apk` artifact.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
8. Transfer the APK to your Android phone and install it. Only install APKs built from your own repository or another source you trust.

## First launch
1. Open FOCUSX.
2. Tap **Grant Usage Access** and enable access for FOCUSX in Android Settings.
3. Return to the app and select only non-essential apps you want interrupted.
4. Choose a preset or enter a custom duration.
5. Set your daily focus goal and start with a short test session.

The workflow creates a debug APK for personal testing, not a Play Store release. No APK has been prebuilt or device-tested as part of this source ZIP.
