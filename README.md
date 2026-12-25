# Pocket Kaiju 0.2

You're a giant lizard. Your baby is across town. Unfortunately, your tail is the size of a city block.

Pocket Kaiju is a turn-based pixel-art rescue puzzle written from scratch in Kotlin. Both versions run offline and share the same game rules, sprites and renderer.

**[Download the single-file browser game](https://github.com/Etharialle/pocket-kaiju/raw/refs/heads/main/play/PocketKaiju.html)** · **[Download the Android APK](https://github.com/Etharialle/pocket-kaiju/raw/refs/heads/main/play/PocketKaiju.apk)** · [Backlog](BACKLOG.md)

<p>
  <img src="play/Preview.png" width="30%" alt="Choosing one of three kaiju and a rescue objective">
  <img src="play/GentleGiant.png" width="30%" alt="Mochi must cross two canals without hitting a home">
  <img src="play/AngryMama.png" width="30%" alt="Ember facing three tanks on a Wild map">
</p>

## Start a rescue

Open the downloaded `PocketKaiju.html` in Chrome or Edge. On Android 8.0 or later, the APK is a debug-signed prototype. The APK and HTML file are also in the [play folder](play/). No account or network connection is required to play.

- **Play City** — choose your monster, objective and difficulty. Tap the die to roll another layout.
- **City code** — tap **Code**, enter six digits, then tap **Set** and **Play City**. Try `031250` to play the Gentle Giant map above. Codes include the kaiju, difficulty and objective.
- **Daily Rescue** — everyone gets the same puzzle at midnight UTC. Replays are unlimited. Best stars and the fewest moves at that rating are stored locally. A run started yesterday stays tied to yesterday's score.
- **Classic** — play the original Dockside, Neon Mile and High Tide districts with any kaiju.

Tap the city name to return to the menu. **Resume** takes you back to the current run. Starting a different city replaces it. Scores and the current run save locally when storage is available. The Android and browser versions have separate saves.

## How to play

Swipe or tap a neighboring tile to move. Hold a swipe to preview your destination and tail sweep. Drag back to cancel. Step onto the yellow hatchling under the heart to rescue it.

Yellow X marks show what your tail will hit. Keep the baby clear. Red dotted lanes mark tank fire. After a turn, each tank with a clear shot takes one heart. Reaching the baby ends the turn before the volley. Push tanks into water, buildings or other tanks to take them out. **Undo** works even after a loss.

| Kaiju | Special move |
| --- | --- |
| Mochi | Sweep a wide arc on turns. Stomp a gold tower or hit it with the tail to make a bridge. |
| Ember | Tap **Fire** and swipe to burn up to three tiles in a straight line. A blast costs a turn and takes two steps to recharge. Flames can topple gold towers. |
| Bubbles | Swim through canals and detour around solid gold towers. |

Ember and Bubbles have short tails. A quarter turn hits one tile behind their new facing. Reversing direction with either one avoids a sweep.

## Objectives and stars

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
| Menu shortcuts | D starts the daily. M opens Classic, then 1–3 select a district. Escape resumes. |
| City | Arrows or WASD move. F toggles fire for Ember. Z or U undoes. R restarts. H opens the guide. M opens the menu. |
| Panels | Enter confirms or advances. Escape closes the panel. |

## Build and test

The shared Kotlin code lives in [shared](shared/). Android displays its pixel buffer on a native Canvas. The desktop edition uses Kotlin/JS and an HTML canvas. The prototype has no game engine and currently plays silently.

For the Android build, open this folder in Android Studio or use JDK 17 and Android SDK 35 with build tools 35.0.0. Set `ANDROID_HOME` or specify `sdk.dir` in an untracked `local.properties` file.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
Copy-Item -LiteralPath app/build/outputs/apk/debug/app-debug.apk -Destination play/PocketKaiju.apk
```

The JVM tests verify classic routes, generated objectives, abilities, saves and daily rollover. To regenerate the portable web build on Windows, run the following from this folder. The script defaults to Android Studio's bundled Kotlin compiler and accepts `-KotlinHome` for a different compiler directory. Tested with Kotlin/JS 2.3.10.

```powershell
.\build-web.ps1
```

For the optional browser smoke test, install Playwright in a development environment with Chrome available, then run `node tests/browser-smoke.cjs`. The check launches a temporary offline profile and exercises the packaged HTML with touch, keyboard and pointer input.
