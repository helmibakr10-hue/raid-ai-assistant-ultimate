# RAID AI Assistant – Ultimate (Android)

A strategy and progression helper for RAID: Shadow Legends, based on the screens supplied by the user.

## Included
- Dashboard with beginner progression guidance
- Champion development advice (general and editable champion note)
- Gear/artifact stat priority suggestions by role
- Daily/weekly mission checklist with local in-app state
- Screenshot text extraction using Google ML Kit OCR
- GitHub Actions workflow to build a debug APK artifact

## Limitations / safety
This is a companion planner, not a game bot. It does not automate taps, battles, upgrades, reward claims, or ad skipping. It does not access the game account or guarantee game-specific decisions from screenshots. OCR only reads visible text and the recommendations are general; accurate champion-specific optimization needs current roster, skills, gear and game data.

## Build on GitHub from phone
1. Create a new repository named `RAID-AI-Assistant-Ultimate`.
2. Upload all files from this project ZIP preserving folders.
3. Open **Actions** and enable workflows if prompted.
4. Choose **Build RAID AI Assistant APK** then **Run workflow** (or push to main).
5. Open the successful run → Artifacts → download `RAID-AI-Assistant-APK`.
6. Extract the downloaded artifact ZIP and install `app-debug.apk` on Android.

The workflow uses JDK 17 and Android SDK 35. The APK is a debug build; test it on your device before relying on it.
