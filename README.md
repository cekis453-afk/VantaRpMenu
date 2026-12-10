# VANTA RP Floating Menu

A standalone Android floating customization panel inspired by the dark/crimson aesthetic of One State RP. It does **not** modify, inject into, automate, or interact with One State RP or any other game.

## Features
- Draggable floating V button and draggable panel.
- Local preferences stored with Android SharedPreferences.
- Night theme, passive centered crosshair overlay, compact panel preference.
- Display-label selector (30/60/90/120 FPS). This is a UI label only; it does not alter game or device frame rate.
- Start/stop controls and overlay permission flow.
- Foreground notification while the overlay service is active.

## Build with Android Studio
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Extract this project ZIP.
3. In Android Studio choose **Open** and select the `VantaRpMenu` folder.
4. Allow Gradle sync to finish. Use JDK 17 (Android Studio's bundled JBR is suitable).
5. Connect an Android device with USB debugging enabled, or create an emulator.
6. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
7. The debug APK is normally at `app/build/outputs/apk/debug/app-debug.apk`.

## Install and use
1. Install the debug APK on your Android device.
2. Open **VANTA RP Menu**.
3. Tap **ENABLE FLOATING MENU**.
4. Android opens the special-access page. Enable **Display over other apps** for VANTA.
5. Return to VANTA and tap **ENABLE FLOATING MENU** again.
6. Tap the red floating **V** bubble to open/close the panel. Drag the bubble or panel to reposition it.
7. Use **STOP FLOATING MENU** in the app to stop the overlay service.

## Permissions and privacy
- `SYSTEM_ALERT_WINDOW`: displays the user-requested floating panel.
- Foreground service: keeps the overlay service visible to Android while active.
- Notification permission: requested on Android 13+ for the foreground-service notification.
- Settings are stored locally in the app's private SharedPreferences. No network permission or analytics SDK is included.

## Compatibility notes
- Minimum Android: 6.0 (API 23).
- Target/compile SDK: 35.
- Android may show additional foreground-service or overlay restrictions depending on device manufacturer and OS version.
- The FPS selector is a cosmetic label only. The crosshair toggle stores a preference; it does not draw over or interact with the game.
- This project is supplied as source. An APK must be built with Android Studio/Gradle; no prebuilt APK is included.

## Troubleshooting
- If the bubble does not appear, confirm **Display over other apps** is enabled, return to the app, and tap Enable again.
- If Android stops the service, start it again from the app. Some manufacturers apply extra battery restrictions.
- If Gradle sync fails, verify internet access, JDK 17, and Android SDK Platform 35 are installed.
