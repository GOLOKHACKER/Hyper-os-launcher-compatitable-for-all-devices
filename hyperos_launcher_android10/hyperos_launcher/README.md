# HyperOS Style Launcher for Android 10 (API 29+)

Xiaomi/Redmi HyperOS style clean, frosted-glass Android system launcher built in Kotlin.

## Features
- **Android 10 (`minSdk = 29`) ready**
- Real phone wallpaper shows behind the launcher (`windowShowWallpaper=true`)
- HyperOS-style Clock & Date widget (`TextClock`)
- Rounded squircle icon grid (4 columns)
- Frosted glass search pill + floating bottom glass dock (Phone, Drawer, Camera, Settings)
- Full **App Drawer** with live search filter & long-press for App Info
- Includes GitHub Actions workflow (`.github/workflows/build-apk.yml`) to build the `.apk` automatically for free

## Option 1: Build APK on GitHub (No Android Studio needed!)
1. Create a new GitHub repository and upload all files from this folder (including `.github/workflows/build-apk.yml`).
2. Go to the **Actions** tab → click **Build HyperOS Launcher APK** → click **Run workflow**.
3. Wait ~2–3 minutes, then download `HyperOS-Launcher-Android10-APK` (`app-debug.apk`) and install it on your Android 10 phone.

## Option 2: Build in Android Studio
1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Set as default launcher from **Settings → Apps → Default apps → Home app**.
