# app

## android/ : DayPact 0.2

The smallest version, built after the paper test failed (family forgot where the papers were, Mom will not write).

### What it does
1. A family member sets a routine once on Mom's phone: what, time, photo.
2. At the time the phone rings like an alarm and shows a big full screen card, also on the lock screen.
3. Mom taps one huge green Done button. No typing.
4. Not tapped: rings again after 10 and 20 minutes. After 30 minutes it is marked "Not done".
5. Family sees it: on the home screen (today and last 7 days), and by SMS if a family number is set.

Everything stays on the phone. No account, no server, no running cost. No medical advice.

### Added in 0.2
- Routines: pick weekdays; optional "then wait" ring after Done (you set minutes and words)
- Water: glasses per day, start and end hour, ring every N minutes, one tap "+1 glass"
- Fasting: you set the eating window; rings at open and close; daily "kept / ate earlier" log
- Fever log: who, temperature (°C or °F), medicine given, note, auto time; share last 24 h on WhatsApp. No labels on numbers.
- Promise (zen mode): pause chosen apps from a routine's ring until the verifier types their secret password, or by itself after 45 to 60 min. Calls, SMS, Settings, home screen and DayPact never paused. Uses an Accessibility service that only sees which app is open.

### Not in this version
iPhone, AI, voice input, sync between phones (family sees by SMS only).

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
| `RingSpec.kt` | Words on each kind of ring card |
| `WaterActivity.kt`, `FastActivity.kt`, `FeverActivity.kt` | Water, fasting, fever log |
| `PromiseActivity.kt`, `PauseActivity.kt`, `PauseWatcher.kt`, `Promise.kt` | Promise setup, cover screen, app watcher |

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
- Accessibility for app pausing: Play Store needs a strong reason and a disclosure. Android 13+ shows "Restricted setting" for direct installs; App info, 3 dots, "Allow restricted settings".
- Look and feel is a placeholder. Founder will set the design direction.
- Not tested on a real phone yet by Claude. Built and checked by the compiler and lint only.
