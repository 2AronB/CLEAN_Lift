# CLEAN Lift

CLEAN Lift is an offline strength-training log for Android. Start a workout, record your sets, and review your progress without an account, ads, or tracking.

CLEAN Lift is in alpha. Build the debug app from this repository to try it. Google Play is planned for version 1.0.

## What you can do

- **Workout** — Start from scratch or follow a saved plan. Log sets in pounds or kilograms, refer to previous sets, and resume an unfinished workout after closing the app.
- **Plans** — Build reusable workout plans, manage your exercise library, or generate a draft plan based on the equipment you have.
- **Progress** — Review completed workouts, see how your lifts change over time, and track body measurements.
- **Tools** — Use training calculators, timers, and fitness practice tools.

## Privacy and backups

Workouts, measurements, and settings are stored on your device. The app has no internet permission, cloud sync, or analytics. Android automatic app backup is disabled.

Open **Settings → Backup & restore** to save a JSON backup to a location you choose. The file is unencrypted and can contain personal data, so keep it somewhere private. A confirmed restore replaces the app's saved data with the contents of the backup. [Backup and restore details](docs/features/PORTABILITY.md)

## Build and run

CLEAN Lift uses Kotlin, Jetpack Compose, Material 3, and Room. It runs on Android 6.0 (API 23) or later. Building requires Android Studio and the Android 16 SDK (API 36). The first Gradle sync may need an internet connection to download build dependencies.

1. Clone or download this repository and open its root folder in Android Studio.
2. Install Android SDK Platform 36 through **Tools → SDK Manager**, then let Gradle sync. Use Android Studio's bundled JDK for Gradle.
3. In the toolbar, select the `app` run configuration and an emulator or Android device, then click **Run**.

To build the debug APK from PowerShell, run the Gradle wrapper from the repository root with `JAVA_HOME` pointing to Android Studio's `jbr` directory and the SDK location configured in Android Studio or through `ANDROID_HOME`.

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Project checks

On Windows, run [the verification script](scripts/verify.ps1) from the repository root. It expects Android Studio in its default Windows install location.

```powershell
.\scripts\verify.ps1
```

The script builds the debug APK, runs JVM tests and lint, builds the unsigned release APK, and checks the merged release manifest for `android.permission.INTERNET`. See the [development workflow](docs/DEVELOPMENT.md) and [release notes](docs/RELEASE.md) for details.

## License

CLEAN Lift is released under the [MIT License](LICENSE). Copyright (c) 2026 Clean and Clear Apps.
