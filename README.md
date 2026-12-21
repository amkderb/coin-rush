# Coin Rush - 2.21

A Solo Leveling-inspired 2D side-scrolling action game for Android. Kotlin + Jetpack Compose, every pixel drawn in Compose Canvas (no images, no game engine).

Built by GitHub Actions on every push to main. The APK lands on the `latest` release as `coinrush-<7char sha>.apk` (and `coinrush.apk`).

## What 2.0 is
- Five worlds, all playable: 50 levels (7 normal, 2 mini bosses, 1 world boss each), each world with its own palette, air, hazards and roster.
- World I Ashen Gate, II Sunken Forest (fog, roots), III Flame Crags (lava), IV Frozen Ruins (ice, snow), V Shadow Citadel (void, wisps).
- 20 enemy types and 15 bosses: four mini-boss styles (brute, twin, hydra, golem), five world bosses and two story bosses on a shared attack-pattern engine.
- Gate keys: one per world boss, world boss only, once. Mini bosses never drop a key and a claimed key never replays its cutscene.
- A blade after every world boss: Ashen Fang, Forest Blade, Flame Edge, Frost Fang, Shadow Reaver, then the Master Sword (normal, or enchanted when all three shop tracks are maxed). Throwing a blade away forfeits it for good.
- The final gate (all five keys): boss rush of the five world bosses, then VESPER as the rogue boss, then the first hunter with five phases. Ending cutscene, then the Endless Trial.
- VESPER's betrayal plays once after World III level 5; the hub then shows him gone and stops offering his trials.
- Animated Canvas cutscenes: world intros, boss intros, key pickups, betrayal, final gate, ending.
- Mythic trial: every 5 logins, and up to 6 launches a day count, so it arrives faster.
- Save keeps every old key and adds worlds cleared, keys, swords, betrayal, final and endless state.

## What 2.21 adds
- VESPER's betrayal now fires where the story says it does: clearing World III level 5 (id 25) instead of World IV level 5 (id 35). Old saves that already cleared level 25 or are past World III without having seen the scene get it queued once on load, and the Quest Hub offers a VESPER TURNS button so it can be watched without clearing another stage.
- Every award pays coins once, on unlock (75 to 400 coins a piece). The Awards screen shows each award's coin reward, and the unlock toast names the award and the coins it just paid.
- Main menu NEXT line is a shortcut: tap it to open that stage's world path with its preview card up and the trail scrolled to the node. When all five keys are held it opens the Final Gate sheet instead.
- Save-slot lines are richer and translated: hero name, stages cleared out of 50, play time, coins and the real run state (NEW GAME+ with its difficulty when ngPlus is set, Story cleared otherwise). The 2.20 line showed NG+ from finalCleared by mistake.
- World star totals: each world banner and the world path header show stars earned out of 30 (3 a stage).
- Gauntlet: checks award coin rewards, and adds two seeded saves: `seed_221` (menu NEXT line opens World I level 3's preview; Settings slot lines show hero, time, progress and NG+ Hard) and `seed_221_betray` (a save that cleared World III before the trigger moved gets the Hub's VESPER TURNS button and the traitor Hub after the scene).

## What 2.20 adds
- Records keeps a lifetime counter: the OVERALL card now shows TIME PLAYED and DEATHS beside tries, foes slain, the daily streak and the rest. The shared records card carries the same two lines, in Arabic too.
- Play time is counted in whole seconds while a run is live and saved as it goes (pausing, the death overlay or leaving the stage stop the clock); old saves start both counters at 0. A death counts when the hero dies, so a System Core revive is not one.
- Gauntlet: checks the Records OVERALL card shows TIME PLAYED and DEATHS in English and in Arabic, and adds a seeded save (`seed_records`: 1h 30m played, 7 deaths, four stages cleared) that opens Records and checks the exact numbers.

## What 2.19 adds
- New Game+ now really restarts the story: starting it from the Hub asks for confirmation, resets levels cleared, the unlocked level, gate keys, story scenes, quests, betrayal and the final gate, while coins, blades and their forge tracks, relics, bonuses, the hero, records, awards and the bestiary carry over. The map opens at World I with 0/5 keys and the chosen NG+ difficulty tag.
- Sword Art: land hits to fill the new ART gauge beside the health bar (8 hits). When it is full the ART touch button turns gold, and tapping it (or pressing Y on a controller / L on a keyboard) spends the gauge on a wide elemental burst around the hero: 2.4x sword damage to every enemy in range, with the blade's own element rules (WEAK x2, IMMUNE x0.45, status effects, Master Sword all-element behaviour), a shockwave, screen shake and its own sound.
- Sword Art is rebindable in Settings > Controls alongside move, jump, attack, sprint and pause, and is taught on the final tutorial card.
- Every touch control now has an accessibility label (LEFT, RIGHT, SPRINT, ART, JUMP, ATTACK), and the ART button is on the controls band.
- Achievements expanded from 9 to 18: Relic Hunter, Gate Walker, Golden Edge, Second Cycle, Ecologist, Archivist, Depth Twenty, Thirty Days and Slayer, all in Arabic too.
- Tutorial card moved to the top centre so it no longer covers the HUD clock, best time and blade column or the hero on the ground.
- Gauntlet: checks the ART control exists and taps it, checks the Awards list shows the new achievements, and adds a seeded end-game save (`seed_ngplus_ready`: story cleared, 1234 coins, five blades) that opens the Hub, starts New Game+, confirms the warning, and checks the World Map restarted at World I with 0/5 keys, 0/10 levels, kept coins and the NG+ tag.

## What 2.18 adds
- Tutorial is now five steps: after MOVE, JUMP and ATTACK it teaches SPRINT (hold SPRINT with LEFT or RIGHT to burst forward, clear the widest gaps and outrun charging foes) before the ELEMENTS & THE FORGE card. Step and card counters read n/5.
- In-run HUD, right column under the relic badge: a live stage clock (TIME m:ss), this stage's best time (BEST m:ss, or -:-- before the first clear) and the blade in hand with its element (e.g. ASHEN FANG · LIGHTNING, tinted by the element; the Master Sword reads MASTER SWORD · ALL ELEMENTS). Best time is no longer only visible after the stage ends.
- Pause menu SWITCH SWORD chips name each blade's element under its name and tint it, so the right blade can be picked mid-fight.
- Stage preview names the blade in hand and its element, and against a boss or mini boss says how it fares: WEAK x2 here, IMMUNE x0.45 here or no bonus here.
- Master Sword strikes with all five elements: it gets the WEAK x2 bonus against any foe whose weakness is set, is never IMMUNE, and applies that weakness's status (burn, chill, root, shock). With a foe that has no weakness it behaves as before.
- Records: the shared records card is written in Arabic when the game is in Arabic, and daily runs read Today / Yesterday instead of a raw 2026-12-21 date.
- Gauntlet: checks the level preview shows the equipped blade line, checks the tutorial reaches step 4 of 5 (SPRINT), presses SPRINT and checks the tutorial advances to 5 of 5 before GOT IT.

## What 2.17 adds
- Pause menu has a SETTINGS button: sound, music, assist mode, button size, language and controls open over a paused run, and Settings shows RESUME there so it returns to the same paused run instead of the main menu (the phone Back button does the same). Hub and Records are hidden while a run sits behind Settings.
- Records has a SHARE RECORDS button: a plain-text card with the hero, stages and stars, foes slain, endless best, coins, gate keys and daily streak, sent through the phone's share sheet.
- Gauntlet: pauses, opens SETTINGS from the pause menu, checks the Settings screen opened, taps RESUME there and checks the run is still PAUSED underneath, resumes, then checks SHARE RECORDS sits on the Records screen.

## What 2.16 adds
- World Map header rebuilt as two stacked rows of single-line text (title + coins + hero on top, key slots + KEYS n/5 + NG+ difficulty tag below). Fixes the blank map body reported with NG+ Impossible and 5/5 keys held: the single Row ran out of width, the trailing text was squeezed to almost no width and wrapped into a tall stack that pushed the world list to zero height, while "KEYS 5/5" and "NEW GAME+ IMPOSSIBLE" drew over each other.
- Gate Keys panel capped to 92% of screen height, rows compacted, scrollable as a fallback and padded at the bottom so the "All five keys held - the Final Gate is open." line and CLOSE are never clipped.
- Same one-row header pattern guarded on Quest Hub (Day / Keys / Coins), World Path (world name + levels/trials/keys/coins) and the Forge shop header (single-line, ellipsis, measured widths).
- Gauntlet seed hook: `--ez seed_ngplus_full true` loads a save with NG+ Impossible, 5/5 keys, 22285 coins, all worlds cleared and the story cleared. The Gauntlet screenshots the World Map header and Gate Keys panel in that state (English and Arabic), checks that the world banners render, that header texts do not overlap, and that the all-five-keys line and CLOSE sit on screen.

## What 2.15 adds
- Arabic settings header: the version now reads "v2.15" left-to-right instead of the reversed "2.15v".
- Arabic inventory: the hero card reads HP, DMG and "x1.1" in the right order.
- Arabic wrapper for numbers: percentages and other numeric tokens keep the space before them, so hero passives read "less damage by 22%" instead of gluing the number to the word; also keeps "+35%" and similar lines in order.
- Arabic world path level preview: the header reads "العالم I · 1/10" with the roman numeral and stage fraction in order.
- Settings sliders already show "100%" right-to-left correctly (checked in the 2.14 Arabic settings screenshot); no change needed.
- Gauntlet: Assist mode is switched on before the run so the pause menu shows ASSIST ON, and Settings captures the IMPORT confirmation dialog too, alongside PASTE.

## What 2.14 adds
- Forge cards: every track now reads "(base)" at tier 0 instead of noisy "+0%", "+0.0 HP" or "x1.00 (+0%)" text, matching the Swing cooldown card (Arabic too).
- Quest Hub totals row: the " - DMG +" piece was hardcoded in English, so Arabic showed "DMG +0%" in the middle of the line; it now translates and both numbers are isolated.
- Main menu: the RISE FROM THE GATE tagline now shows in Arabic (the pixel font cannot draw Arabic, so it is drawn as a text overlay there).
- Settings: IMPORT and PASTE now ask for confirmation before they replace the whole save slot, so a mis-tap cannot wipe a run. The dialog names the slot action and can be cancelled.
- Gauntlet: taps PASTE in Settings to capture the new confirmation dialog and CANCEL, alongside the existing scrolled Settings and Assist toggle shots.

## What 2.13 adds
- Forge cards: a track at tier 0 no longer reads "Swing cooldown 0.30s (-0%)" - it shows "(base)" until the first tier is bought (Arabic too).
- Settings: both columns get bottom padding so the save-slot backup row (SHARE / COPY / PASTE) and its hint scroll fully clear of the bottom bar.
- Pause menu shows ASSIST ON beside the sword, keys and coins whenever Assist mode is on, so a halved-damage run is never a mystery.
- Gauntlet: Settings is scrolled to the bottom in both languages so the whole backup row is on record, the Assist mode toggle is flipped on and back off, and the Quest Hub panel is scrolled down in both languages to capture the Weekly Hunt line and the totals row.

## What 2.8 adds
- Main menu Arabic fixes: the DAILY / DAILY DONE button and the coins / Gate keys line now translate (they were the last two hardcoded English labels on the menu), and the NEW GAME+ tag and daily streak footer follow the language too.
- Content names in Arabic: the five worlds and their taglines, all 50 level titles, the five secret trials, the six blades and their blurbs, the seven heroes (name, role, passive, weakness), all 32 enemies, the eight relics, the nine achievements, the lore entry titles, the daily modifiers, the six elements and the quest popup and confirm dialogs. Anything left untranslated (lore paragraphs, bestiary tips, cutscene lines) is wrapped in a left-to-right isolate so Arabic UI can never scramble English punctuation or names.
- RTL polish: the world map badge reads "/10" the right way round, the world path PLAY chevron and the map BACK chevron mirror in Arabic, and the gate key panel, world banners, Records, Hub quest cards, Inventory, Shop, Bestiary, Lore and Awards all show translated names instead of mixed English inside Arabic rows.
- Stage preview now shows the boss or mini boss element: WEAK to (x2) and IMMUNE to (x0.45), so the right blade can be picked before the fight.
- Shop has a BLADE strip: any blade you hold can be picked and upgraded there without changing what you have equipped.
- Main menu shows the next objective under the footer (NEXT: World I · 3 · Broken Aqueduct, or that the Final Gate is open / the Endless Trial awaits).
- Bestiary opens with the element rule in one line (WEAK x2, IMMUNE x0.45).
- Gauntlet Arabic pass now also tours the Hub, Shop, Inventory, Records, Lore, Bestiary and Awards in Arabic and screenshots each, checking the app stays alive.

## What 2.7 adds
- Stage preview now names the level kind properly: "Enemies [icons] · stage 3", "mini boss" or "world boss" instead of a bare "stage".
- World map, world path header and the locked-world toast now translate their counts and lock line into Arabic ("0/10 مراحل", "0/5 تجارب", "0/5 مفاتيح · 0 عملات", "مغلقة - تحتاج مفتاح البوابة ...").
- The BACK button on the world map hides while the Gate Keys or Final Gate sheet is open (it used to draw over the scrim and stay tappable), and the "Next key" line uses the translated key label.
- Arabic coverage finished on the settings toggles and dialogs, Records totals, Awards/Lore/Bestiary headers and badges, the shop cards' labels and blurbs, inventory empty slots and the Hub trial chrome.
- Gauntlet adds an Arabic pass: switches the game to العربية, screenshots the settings, world map, Gate Keys panel, world path and level preview, then checks the app is still alive with no crash.

## What 2.6 adds
- The five Gate Key slots on the world map redrawn as proper horizontal keys (they used to read as tiny "9." marks), larger and with a held/empty frame; tapping the key row opens a Gate Keys panel listing each world, its boss, which keys you hold and which key is next.
- In-game gate keys moved into slot frames under the quest-star and pause buttons so all five stay visible instead of hiding behind them; the relic badge moved below the key row.
- Stage preview wording fixed ("Best time -", "Enemies [icons] · stage") and the missing Arabic entries for preview, key panel and final gate filled in, with the final gate card and sheet now translated too.
- Gauntlet now opens and closes the Gate Keys panel on the world map.

## What 2.4 and 2.5 add
- 2.4: daily briefing card before the daily stage, overall totals on Records, secret trials listed, NOT CLEARED rows, enemy art in the Bestiary, in-app art credits and a REPLAY TUTORIAL button.
- 2.5: the phone's Back button now walks the screens and pauses a run (never closes the app mid-stage), leaving the app pauses a live run and silences the music until you come back, the screen stays awake during play, and Arabic covers every screen including the 2.4 additions.

## Build
Push to main. Workflow: `.github/workflows/build.yml` (Gradle 8.9, AGP 8.7.3, Kotlin 1.9.24, compose compiler 1.5.14, compileSdk 35, minSdk 26). Signing key `coinrush.p12` is committed (store/key password `westconnect`, alias `westconnect`).

## The Gauntlet
`.github/workflows/gauntlet.yml` boots a virtual Android phone on GitHub Actions (API 33, x86_64 default AOSP image, Pixel 2 profile, 4 cores, display downsized to 720x1280 @ 240 dpi so the software renderer keeps up), installs the newest APK from the `latest` release, and taps through the game with `tools/gauntlet.py`:

- main menu, hero select, world map, World I path, level 1 preview, story and opening cutscenes
- World I level 1: run right, jump, attack, then pause, resume and quit back to the map
- every main-menu button (Play, Quest Hub, Shop, Inventory, Hero, Daily, Records, Settings, Lore, Bestiary, Awards) and back
- an Arabic pass at the end: switch language in Settings, then screenshot the Arabic world map, Gate Keys panel, world path and level preview, then tour the Hub, Shop, Inventory, Records, Lore, Bestiary and Awards in Arabic

It screenshots each step as numbered PNGs in `gauntlet/`, streams logcat to `logcat.txt`, fails loudly when logcat shows `FATAL EXCEPTION` in `com.ace.coinrush` or the app/emulator drops out, uploads everything as the `gauntlet-screenshots` workflow artifact (30 days) and attaches it to the `gauntlet` release. It runs automatically after every successful Build APK, or by hand from Actions -> Gauntlet -> Run workflow.

## Credits

Hero knight sprites: Knight of Finlandia / Knight in Templar Colors and Orc sprite sheet by Master484 (CC-BY 3.0).
Enemy sprites: Redshrike, Emcee Flesher, Ansimuz, Calciumtrice, surt, Balmer, Puffolotti, Sparky (OpenGameArt, CC-BY 3.0).
Sunken Forest background kit by ArtByte (CC-BY).
Free Ice Forest pack by LudicArts (CC-BY).
Kenney 1-bit Platformer Pack (CC0).
