# app

## android/ : DayPact 0.1, the ringing reminder

The smallest version, built after the paper test failed (family forgot where the papers were, Mom will not write).

### What it does
1. A family member sets a routine once on Mom's phone: what, time, photo.
2. At the time the phone rings like an alarm and shows a big full screen card, also on the lock screen.
3. Mom taps one huge green Done button. No typing.
4. Not tapped: rings again after 10 and 20 minutes. After 30 minutes it is marked "Not done".
5. Family sees it: on the home screen (today and last 7 days), and by SMS if a family number is set.

Everything stays on the phone. No account, no server, no running cost. No medical advice.

### Not in this version
Lock and verifier, fever log, water, fasting, AI, iPhone.

### Code map (for a designer)
| File | What it is |
|---|---|
| `Ui.kt` | Design tokens: colors, spacing, type sizes. Change here. |
| `RingActivity.kt` | The big card Mom sees |
| `MainActivity.kt` | Home: today, last 7 days, warnings |
| `EditRoutineActivity.kt` | Add or change a routine |
| `SettingsActivity.kt` | Name, family phone, button word |
| `Alarms.kt` | When it rings and rings again |
| `RingService.kt` | Plays the ringtone, keeps the card up |
| `Family.kt` | The optional SMS |
| `Store.kt` | Saved data on the phone |

### Build
Needs JDK 17+ and the Android SDK (platform 35).
```
cd app/android
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
Keep using the same signing key, or the next version will not install over the old one.

### Known limits
- Auto SMS is fine for a direct install test. Play Store restricts the SMS permission, so it must change before a store release.
- Some phones (Xiaomi, Oppo, Vivo, Realme) kill alarms to save battery. Settings screen explains the fix.
- Not tested on a real phone yet by Claude. Built and checked by the compiler and lint only.
