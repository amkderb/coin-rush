# Coin Rush — Phase 1

A Solo Leveling-inspired 2D side-scrolling action game for Android. Kotlin + Jetpack Compose, every pixel drawn in Compose Canvas (no images, no game engine).

Built by GitHub Actions on every push to main. The APK lands on the `latest` release as `coinrush-<7char sha>.apk` (and `coinrush.apk`).

## Phase 1
- Main menu, character select (7 heroes with stats, passives and weaknesses), world/level select (World 1 open, Worlds 2-5 locked behind keys)
- Data-driven engine: Player, Enemy, Boss, Level, Sword, Inventory, Quest, Save
- Scrolling camera, tile/platform collision, on-screen controls (move, sprint, jump, attack, quest star)
- Sword combat with reach + knockback + crits, enemy contact and ranged attacks, 3 hearts + health bar, i-frames
- Checkpoints, pause, death/retry, level complete screen
- World 1 "Ashen Gate": 10 levels (7 normal, 2 mini bosses, 1 world boss with animated intro)
- Cutscene engine: text scenes with typewriter + animated Canvas scenes (world intro, boss intro, key pickup, betrayal)
- Hub with VESPER the quest giver: quest rarities (common/uncommon/rare/epic/legendary/mythic), legendary every 5 levels, mythic every 5 logins
- Inventory: 10 slots, sword upgrades with coins, relics, Master Sword rules
- Save to SharedPreferences (progress, coins, swords, upgrades, logins, quests)

## Build
Push to main. Workflow: `.github/workflows/build.yml` (Gradle 8.9, AGP 8.7.3, Kotlin 1.9.24, compose compiler 1.5.14, compileSdk 35, minSdk 26). Signing key `coinrush.p12` is committed (store/key password `westconnect`, alias `westconnect`).
