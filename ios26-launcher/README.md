# K.O.T.A.K iOS Launcher

An independent Android launcher project inspired by the iOS 26 Liquid Glass visual language. It lives in its own directory and is developed on the `ios26-launcher` branch so the terminal launcher on `main` remains untouched.

## First milestone
- Native Android launcher entry point
- Liquid-glass-inspired home screen, app grid and dock
- App search / app library sheet
- Quick control overlay (visual shortcuts; Android system settings remain controlled by Android)
- Adaptive layout for phone screens

## Build
Open **this directory** in Android Studio, install Android SDK 36 and JDK 17, sync Gradle, then run the `app` configuration.

The app is source code only; no APK is committed. Android does not permit third-party launchers to replace the OS, lock screen, notification shade or system Control Center. This project recreates the launcher-level experience and can provide shortcuts into supported Android settings.
