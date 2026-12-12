# CLEAN Lift privacy policy (draft)

Status: **draft, 2026-12-12**, not yet published. Before release the owner fills in the contact line and effective date, then hosts this text at a public URL for the Play Console (for example a GitHub Pages page or the repo's rendered file). Facts below were checked against the code and docs on 2026-12-12; re-check them if permissions, backups or links change. The Play listing draft is in [PLAY-LISTING.md](PLAY-LISTING.md).

---

## Privacy policy

**Effective date:** _[fill in on release]_

CLEAN Lift is an offline workout logger for Android. It collects no personal data, and shares none.

### What the app stores

Everything you enter stays on your device, in the app's private storage:

- workouts, sets, plans and exercises;
- body measurements and health or fitness results you record;
- an optional profile (name, age, gender) used only for calculations inside the app;
- your settings, such as theme and units.

The developer cannot see this data. There is no account, server or cloud sync.

### What the app does not do

- It has no Internet permission, so it cannot send data anywhere.
- No ads, analytics, tracking, crash reporting SDKs or third-party SDKs that collect data.
- No purchases or subscriptions.
- No location, contacts, camera or microphone access.

### Backups you make yourself

Settings > Backup & restore can save a backup file. You choose where it goes using Android's own file picker. The file is plain, unencrypted JSON and includes your workouts, measurements and profile, so keep it somewhere private. If you choose a cloud folder in the picker, that storage provider's own privacy policy applies to the file. Android's automatic app backup is turned off.

### Audio files

The shuttle-run tools can play a recording you already have on your device. You pick it with Android's file picker; the app only reads it to play it and does not copy or send it.

### Links

Some info screens link to external sources. Tapping one opens your normal web browser; what happens there is outside the app.

### Deleting your data

Uninstalling CLEAN Lift deletes all its data from your device. Backup files you saved yourself stay where you put them until you delete them.

### Children

The app does not knowingly collect data from anyone, including children, because it collects no data at all.

### Changes

If this policy changes, the new version will be posted at this address with a new effective date.

### Contact

_[owner contact, e.g. a project email or the GitHub issues page]_

---

## Play Console data safety answers (draft)

For the owner, when filling in Play Console > App content > Data safety. Based on the app as of 2026-12-12.

| Question | Answer | Why |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | No Internet permission and no SDKs that transmit data; all data stays on the device. Play's definition of "collect" covers data sent off the device. |
| Is all user data encrypted in transit? | Not applicable (nothing is transmitted) | Play hides this when the answer above is No. |
| Do you provide a way for users to request that their data be deleted? | Not applicable | Data is only on the device; uninstalling removes it. |

Re-check before submitting: the release merged manifest (printed by `scripts/verify.ps1`) must still show no `android.permission.INTERNET`, and no new dependency may add analytics or crash reporting.

Other App content items the owner will meet: ads declaration **No ads**; target audience 18+ (or 13+; a fitness logger is not aimed at children, and choosing an under-13 audience brings the Families policy); health apps declaration: fitness tracking, not a medical device.
