# Namma-Mistri 🏗  (v2.0 — Full Requirements)

Android app for Masons (Mistris) — a "Site Calculator" in Kannada & English.

## Features (All requirements met)

| Feature | Details |
|---|---|
| **Calculator Tab** | L × W × H → Bricks, Cement, Sand (4" & 9" walls, slab) |
| **Labour Diary Tab** | Add workers, wage, days, advance → Balance Due auto-calculated |
| **Site Photos Tab** | Camera capture + Gallery pick; Grid view of all site photos |
| **Rates Tab** | Default material prices pre-loaded; Add/remove user rates |
| **Room DB** | All data (workers, rates, photos) persists across sessions |
| **Kannada Language** | Full Kannada UI on Indian devices (values-kn strings) |
| **Large Buttons** | 58–65dp buttons for easy outdoor / construction-site use |

## Tech Stack (as per project spec)
- **Java** — no Kotlin
- **Room DB** — persistent storage for workers, rates, site photos
- **ViewPager2 + TabLayout** — 4 tabs (Calculator | Labour | Photos | Rates)
- **Material Components** — theming, large buttons
- **FileProvider** — secure camera URI sharing
- **No internet required**

## How to Build & Run
1. Open Android Studio → **File → Open** → select the `NammaMistri` folder
2. Wait for Gradle sync
3. Connect Android device (USB debugging ON) or use emulator
4. Click **Run ▶**

### Minimum Android Version
- Android 5.0 (API 21) and above
