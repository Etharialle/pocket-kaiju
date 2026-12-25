# Pocket Kaiju 0.4

You're a giant lizard. Your baby is across town. Unfortunately, your tail is the size of a city block.

Pocket Kaiju is a turn-based pixel-art rescue puzzle written from scratch in Kotlin. Both versions run offline and share the same game rules, sprites and renderer.

**New in 0.4** — Bring rescued hatchlings home to the Sanctuary. Raise a favorite, give it a place on your team and let it rescue the next baby.

**[Download the single-file browser game](https://github.com/Etharialle/pocket-kaiju/raw/refs/heads/main/play/PocketKaiju.html)** · **[Download the Android APK](https://github.com/Etharialle/pocket-kaiju/raw/refs/heads/main/play/PocketKaiju.apk)** · [Backlog](BACKLOG.md)

<p>
  <img src="play/Sanctuary.png" width="30%" alt="Residents meeting on the island at sunset">
  <img src="play/Collection.png" width="30%" alt="The Sanctuary album of rescued kaiju">
  <img src="play/IslandBuild.png" width="30%" alt="Choosing an unlocked item for the island">
</p>

## Start a rescue

Open the downloaded `PocketKaiju.html` in Chrome or Edge. On Android 8.0 or later, the APK is a debug-signed prototype. The APK and HTML file are also in the [play folder](play/). No account or network connection is required to play.

- **Expedition** — pick a kaiju on the route map, then tap **Start Expedition**. Rescue ten hatchlings in one life.
- **Play City** — choose your monster, objective and difficulty. Tap the die to roll another layout.
- **City code** — tap **Code**, enter six digits, then tap **Set** and **Play City**. Try `031250` for [Gentle Giant](play/GentleGiant.png). Codes include the kaiju, difficulty and objective.
- **Daily Rescue** — everyone gets the same puzzle at midnight UTC. Replays are unlimited. Best stars and the fewest moves at that rating are stored locally. A run started yesterday stays tied to yesterday's score.
- **Classic** — play the original Dockside, Neon Mile and High Tide districts with Mochi, Ember or Bubbles.
- **Sanctuary** — visit your island from the menu or a successful rescue. **Back** returns to where you left off, including a pending Expedition upgrade.

Tap the city name to return to the [main menu](play/Preview.png). **Resume** reopens the current game. Starting another game replaces the current single-city puzzle. An Expedition stays saved while you play other modes. Saves and scores are local to the device and browser profile when storage is available. Keep the HTML file at the same path when updating.

## Sanctuary and collection

**Your first adult** — Win a city, open **Sanctuary** and tap **Play**. Win a different city, return to **Family** and select your first hatchling. Tap **Grow up**, then **Team up**. Pick **Play City** to take your new adult out for a rescue.

Each first win in a Classic district, generated city code, daily date or Expedition stop adds a resident until the album holds 24. Meet the objective for the win. Undoing the last move or replaying that same puzzle gives no extra credit. A fresh Expedition has its own stops.

| Tab | What you can do |
| --- | --- |
| Family | Tap a roaming resident or use the arrows. New arrivals start with one heart. The first play together adds one, and each new rescue adds one to every baby, up to three. You can keep playing just for fun. |
| Album | Choose any resident to visit its beach group of six. Each group of eight arrivals includes one rare mutation. Look for star wings, an ice horn or a bloom. |
| Build | Choose a habitat, decoration or toy and tap **Place**. Each category has one spot. Use **Pack away** to clear it. The first item of each type appears automatically. All nine unlock by rescue 12. |
| Awards | Tap a cup to see the achievement and its requirements. Try a Gentle Giant city with Bubbles to earn **That Was Already Like That** without breaking a single building. |

At three hearts you can grow a baby into an adult or keep it small. One adult at a time can wear the heart pin on your team. Its name, colors and mutation appear in the matching Mochi, Ember or Bubbles slot. Its moves follow that slot's rules, including in shared codes and daily rescues. Tap **Rest** in Family to bring back the original kaiju.

The last arrivals can finish growing with two more distinct wins after the album fills. Hearts, decorations and trophies never expire. The island needs no account, upkeep or visits on a schedule.

**Updating from 0.3** — The game credits stored Classic wins, each scored free-play objective, retained daily wins and your best Expedition progress. Older saves only kept a best score for each free-play objective, so the game cannot recover every past city code. Keep the same browser profile and file path, or install the APK over your previous version to retain the save.

## How to play

Swipe or tap a neighboring tile to move. Hold a swipe to preview your destination and tail sweep. Drag back to cancel. Step onto the yellow hatchling under the heart to rescue it.

Yellow X marks show what your tail will hit. Keep the baby clear. Red dotted lanes mark tank fire. After a turn, each tank with a clear shot takes one heart. Reaching the baby ends the turn before the volley. Push tanks into water, buildings or other tanks to take them out. In single-city modes, **Undo** works even after a loss.

| Kaiju | Special move |
| --- | --- |
| Mochi | Sweep a wide arc on turns. Stomp a gold tower or hit it with the tail to make a bridge. |
| Ember | Tap **Fire** and swipe to burn up to three tiles in a straight line. A blast costs a turn and takes two steps to recharge. Flames can topple gold towers. |
| Bubbles | Swim through canals and detour around solid gold towers. |

Ember, Bubbles and the unlockable Static have short tails. A quarter turn hits one tile behind their new facing. Reversing direction avoids a sweep.

## Expedition

[Route map](play/Expedition.png) · [Upgrade choices](play/Upgrades.png) · [Iron Guard](play/Boss.png)

Start at Salt Pier and work your way to Cape Nova. The first three cities are Calm, the next four are Bold and the last three are Wild. Every stop has the same goal of reaching the hatchling alive. Your health and gear carry over. There is no undo or restart. Running out of hearts or hitting the baby with your tail ends the run.

After each of the first nine rescues, choose one of three upgrades. Each card previews your health in the next city. Tap **Gear** to check supplies or arm a skill, then swipe to use it. Tap the same skill again to cancel.

| Upgrade | Effect |
| --- | --- |
| Reinforced Scales | Gain one heart and increase maximum health by one, up to six. |
| Regeneration | Heal one heart per rank between cities, starting immediately. |
| Little Swimmer | Step onto water once per rank per city. Bubbles can already swim. |
| Protective Instinct | Absorb one hit each turn within two steps of the baby. Each extra rank extends the radius by one. |
| Extra Vertebrae | Arm a two-tile tail sweep for your next turn. Check the yellow marks first. |
| Thick Skull | Charge through two consecutive buildings in a single move. Bubbles still has to go around gold towers. |
| Terrifying Roar | Silence tanks within three steps of your starting tile for three volleys, including this turn. Each rank grants a use per city. |

**Beat the boss before reaching the hatchling.** Walk into a boss to ram it from your tile, or hit it with a tail sweep or Ember's fire. A hit cancels its attack. Dodge the pink tiles while its shield is up, then strike again. Iron Guard alternates rows and columns in city five. City ten brings either Sky Lance's moving missile lanes or Wild Fang's expanding shock rings.

Clear three cities in one run for the **Sun Scarf**, five for **Static** and ten for the **Crown**. Static is exclusive to Expedition and starts with two hearts and one free roar per city. Change cosmetics with **Outfit** on the route map. Your best rescue count and unlocks survive defeat or retirement. Upgrades last one run.

Progress saves after each move and upgrade. **Save run** leaves a choice pending. Open **Expedition → Continue run** to return to the same board or choices, even after a daily puzzle. To start over early, open **Route → Retire** and confirm.

## Single-city objectives and stars

Rescue the baby and meet the selected objective for the first star. Keep all three hearts for another star and finish within the move target for the third. In Classic, the rescue itself earns the first star.

| Objective | Requirement |
| --- | --- |
| Gentle Giant | Spare all residential buildings. Gold towers are fair game. |
| Angry Mama | Take out every tank. |
| Speed Demon | Meet the move target. |
| Untouchable | Keep all three hearts. |
| Urban Renewal | Demolish every building, including gold towers. |
| Pacifist | Leave every tank intact. Shoving is allowed. |

Calm, Bold and Wild change canal layouts, tank counts and move allowances. The generator builds a crossing, places obstacles and replays a route against the same turn rules used for play. Each accepted city has a full-health solution within its move target.

## Keyboard

| Screen | Controls |
| --- | --- |
| Menu | 1–3 pick a kaiju. Left/right change the objective. Up/down cycle difficulty. R rolls a layout. C enters a code. Enter starts. |
| Menu shortcuts | E opens Expedition. D starts the daily. M opens Classic, then 1–3 select a district. Escape resumes. |
| Sanctuary | I opens or closes the island from the menu or a win. 1–4 select Family, Album, Build and Awards. Left/right browse. M goes home. |
| Family and collection | P plays. Enter grows a ready baby, teams up or rests an adult. In Album, Enter opens the profile. In Build it places or packs an item. |
| City | Arrows or WASD move. F toggles fire for Ember. H opens the guide. M opens the menu. In single cities, Z or U undoes and R restarts. |
| Route map | Left/right pick a kaiju before starting. C cycles outfits. Enter starts or continues. X opens the retirement confirmation. |
| Expedition | E opens the route. G opens Gear. T arms the long tail, X the charge and Q the roar. Escape cancels an armed skill. Pick upgrades with 1–3. |
| Panels | Enter confirms or advances. Escape closes the panel. |

## Build and test

The shared Kotlin code lives in [shared](shared/). Android displays its pixel buffer on a native Canvas. The desktop edition uses Kotlin/JS and an HTML canvas. The prototype has no game engine and currently plays silently.

For the Android build, open this folder in Android Studio or use JDK 17 and Android SDK 35 with build tools 35.0.0. Set `ANDROID_HOME` or specify `sdk.dir` in an untracked `local.properties` file.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
Copy-Item -LiteralPath app/build/outputs/apk/debug/app-debug.apk -Destination play/PocketKaiju.apk
```

The JVM tests cover classic routes, generated objectives, abilities, saves and daily rollover. Sanctuary tests exercise migration, duplicate wins, growth, inherited moves, item placement, trophies and island controls. Expedition tests check upgrade choices, defeat, permanent rewards and 200 full routes with just one heart at the start of every city. Boss generation checks for a safe approach and falls back to a small arena if repeated layouts fail.

To regenerate the portable web build on Windows, run the following from this folder. The script defaults to Android Studio's bundled Kotlin compiler and accepts `-KotlinHome` for a different compiler directory. Tested with Kotlin/JS 2.3.10.

```powershell
.\build-web.ps1
```

For the optional browser smoke test, install Playwright in a development environment with Chrome available, then run `node tests/browser-smoke.cjs`. The check launches a temporary offline profile and exercises the packaged HTML with touch, keyboard and pointer input. It completes an Expedition, grows a resident, places sunflowers and checks that the next run survives a visit to the island.
