# Release build

Status (2026-12-05): a `release` build type exists and is **unsigned**. It is not yet installable on a phone; signing waits for the owner's upload key.

## What it does

- `app/build.gradle.kts` → `buildTypes.release`: R8 shrinking and obfuscation (`isMinifyEnabled`), resource shrinking, the default `proguard-android-optimize.txt` plus `app/proguard-rules.pro`.
- `app/proguard-rules.pro` keeps what the database needs at runtime: the `RoomDatabase` subclasses and generated `WorkoutDatabase_Impl` (Room loads it by name), and the app's enum entries, because stored and backed-up enum names are read back with `valueOf()`. Library consumer rules (Room, AndroidX, Compose) still apply automatically.
- Version stays `versionCode 1` / `versionName "0.1"`. Renaming to 1.0 is a release decision for the owner.

## Checks

`.\scripts\verify.ps1` runs `:app:assembleRelease` after the debug build, tests and lint, then reads the release merged manifest (`app/build/intermediates/merged_manifest/release/`) and fails if `android.permission.INTERNET` appears. It prints the permission list and the APK name and size. Use `-SkipRelease` to skip this step.

## Before shipping (owner)

1. Create the upload key outside the repo (`*.jks`, `keystore.properties` and `signing.properties` are already git-ignored) and add a `signingConfig` that reads it from a local properties file.
2. Install the signed release on the emulator and repeat the manual checklist. R8 problems show up only at runtime, so cover backup/restore, every tab, and opening an existing database.
3. Set the 1.0 version name and code.
4. Store listing: drafts of the privacy policy (with data-safety answers) and listing text are in [PRIVACY.md](PRIVACY.md) and [PLAY-LISTING.md](PLAY-LISTING.md). Fill in the policy's contact and date and host it at a public URL; the listing's contact (cleanandclearapps@gmail.com) and test naming are decided, and its remaining open point is at the end of the listing draft.
