# Release build

Status (2026-12-12): a `release` build type exists. It is signed with the upload key when a local `keystore.properties` is present, and **unsigned** otherwise. No upload key exists yet, so today's release APK is still unsigned and cannot be installed.

## Signing (2026-12-12)

`app/build.gradle.kts` reads `keystore.properties` from the project root (next to `settings.gradle.kts`). If the file exists, it creates a `release` signing config from four keys (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) and uses it for the release build. If a key is missing or the keystore file is not found, the build stops with a message naming the problem. If the file does not exist, nothing changes: the release build stays unsigned, so the verify gate works on any machine.

`keystore.properties`, `signing.properties`, `*.jks` and `*.keystore` are git-ignored. The committed template is `keystore.properties.example`.

Owner steps to create the upload key (once):

1. Android Studio > Build > Generate Signed App Bundle or APK > Android App Bundle > Next > under Key store path click **Create new…**.
2. Save the key store **outside this folder** (for example `C:\Users\<you>\Keys\clean-lift-upload.jks`). Pick a strong password, alias `upload`, validity 25+ years, and your developer name in the certificate. Click OK, then Cancel the wizard (Gradle does the signing).
3. Back up the `.jks` file and both passwords somewhere safe and separate (password manager plus an offline copy). Losing them means asking Google for an upload-key reset.
4. In the project root, copy `keystore.properties.example` to `keystore.properties` and fill in the real path (forward slashes) and passwords.
5. Run `.\scripts\verify.ps1`. The release APK is now signed: `app\build\outputs\apk\release\app-release.apk` (instead of `app-release-unsigned.apk`).
6. Before any `git add`, check `git status` does not list `keystore.properties` or the `.jks`.

With Play App Signing (the default for new apps), this key only uploads; Google re-signs what users install.

## What it does

- `app/build.gradle.kts` → `buildTypes.release`: R8 shrinking and obfuscation (`isMinifyEnabled`), resource shrinking, the default `proguard-android-optimize.txt` plus `app/proguard-rules.pro`.
- `app/proguard-rules.pro` keeps what the database needs at runtime: the `RoomDatabase` subclasses and generated `WorkoutDatabase_Impl` (Room loads it by name), and the app's enum entries, because stored and backed-up enum names are read back with `valueOf()`. Library consumer rules (Room, AndroidX, Compose) still apply automatically.
- Version stays `versionCode 1` / `versionName "0.1"`. Renaming to 1.0 is a release decision for the owner.

## Checks

`.\scripts\verify.ps1` runs `:app:assembleRelease` after the debug build, tests and lint, then reads the release merged manifest (`app/build/intermediates/merged_manifest/release/`) and fails if `android.permission.INTERNET` appears. It prints the permission list and the APK name and size. Use `-SkipRelease` to skip this step.

## Before shipping (owner)

1. Create the upload key and `keystore.properties` (see Signing above). The `signingConfig` is already in place.
2. Install the signed release on the emulator and repeat the manual checklist. R8 problems show up only at runtime, so cover backup/restore, every tab, and opening an existing database.
3. Set the 1.0 version name and code.
4. Store listing: drafts of the privacy policy (with data-safety answers) and listing text are in [PRIVACY.md](PRIVACY.md) and [PLAY-LISTING.md](PLAY-LISTING.md). Fill in the contact and date, host the policy at a public URL, and decide the open points at the end of the listing draft.
