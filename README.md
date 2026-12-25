# Sequence Royale

An **offline** luxury parlor-themed Android implementation of the classic **Sequence** board game, built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**.

## Features

- **100% Offline** — Zero network permissions, zero accounts, zero tracking, zero ads.
- **Game Modes**:
  - **1 vs Computer** — Play against a smart tactical AI with 3 difficulty levels (`Casual`, `Sharp`, `Master`).
  - **Team vs Team (Pass & Play)** — Local human multiplayer from **1v1** up to **4v4** (2, 4, 6, or 8 players) with optional **Pass-Screen Privacy** curtain between turns.
- **Selectable Win Goal** — Choose **1 Sequence** (Quick Match) or **2 Sequences** (Classic Rules) before every game.
- **Official Rules & Board**:
  - Authentic 10×10 spiral Sequence board (4 wild `FREE` corners + exactly 2 copies of all 48 non-Jack cards).
  - Double 52-card deck (104 cards) with automatic discard reshuffling.
  - Official hand sizes (`1v1`: 7 cards, `2v2`: 6 cards, `3v3`: 5 cards, `4v4`: 4 cards).
  - **Two-Eyed Jacks (`J♣`, `J♦`)**: Wild chip placement on any open space.
  - **One-Eyed Jacks (`J♠`, `J♥`)**: Remove any unlocked opponent chip.
  - **Sequence Locking**: Chips inside completed sequences are locked in antique gold and cannot be removed; a second sequence may share at most 1 chip with an existing sequence.
  - **Dead Card Exchange**: Swap any unplayable card for a fresh draw once per turn.
  - **Drag Card to Chip**: Drag any card from your hand onto the board—it morphs into your team's glowing 3D poker chip and snaps only to valid matching locations.
- **Eye-Candy Special Effects & Procedural Audio**:
  - **Two-Eyed Jack Wild Surge**: Expanding cyan/emerald/gold shockwave rings, rotating sunbeams, glittering diamond bursts, board recoil, and crystalline arpeggio audio.
  - **One-Eyed Jack Shatter**: Diagonal fiery slash beam, spinning ceramic shard explosion, impact flash, recoil shake, and synthesized shatter SFX.
  - **Royal Sequence Celebration**: Sweeping laser-gold beam connecting all 5 winning chips, cascading starburst pulses, metallic confetti fountain, and triumphant chord fanfare.
  - **Victory Fireworks**: Sustained multi-burst fireworks overlay with full match stats.
  - Pure offline PCM sound synthesis via `AudioTrack` (with instant mute toggle).
- **Adaptive & Accessible**:
  - Full edge-to-edge UI with `WindowInsets.safeDrawing`.
  - Side-by-side canonical layout on tablets and foldables (`>= 720dp`).
  - Color-blind friendly chip emblems (Diamond vs Ring-Dot) and pulsing target highlights.
  - Zoom toggle for effortless reading on smaller displays.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Typography**: Locally bundled Google Fonts (`Cinzel` & `Plus Jakarta Sans`)
- **State Management**: MVVM with `ViewModel` + `StateFlow`
- **Image Loading**: Coil 2 (`AsyncImage` for local drawables)
- **Audio**: Procedural `AudioTrack` PCM synthesizer
- **Testing**: JUnit 4 (`SequenceGameEngineTest`)

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host activity
├── ai/
│   └── SequenceAi.kt                # Multi-difficulty tactical AI
├── audio/
│   └── SoundEffectsManager.kt       # Procedural offline sound synthesizer
├── engine/
│   ├── BoardLayout.kt               # Official 10x10 spiral board definition
│   └── SequenceGameEngine.kt        # Complete game rules & sequence detection
├── model/
│   ├── CardModels.kt                # Suits, ranks, Jacks, grid positions
│   └── GameModels.kt                # Config, players, teams, GameState, effects
└── ui/
    ├── GameViewModel.kt             # State management & AI turn orchestration
    ├── components/
    │   ├── PlayingCardView.kt       # Tactile playing card composable
    │   ├── RulesBottomSheet.kt      # In-game rules reference
    │   └── SequenceBoard.kt         # Interactive 10x10 board & poker chips
    ├── effects/
    │   └── SpecialEffectsOverlay.kt # Particle, beam, shockwave & fireworks Canvas
    ├── screens/
    │   ├── GameScreen.kt            # Active match HUD, board, hand, victory modal
    │   └── LobbyScreen.kt           # Mode, team size, win goal & AI setup lobby
    └── theme/
        ├── Color.kt                 # Luxury parlor emerald/gold/team palette
        ├── Theme.kt                 # Material 3 theme & shapes
        └── Type.kt                  # Bundled Cinzel & Plus Jakarta Sans typography
```

## Download APK via GitHub Actions

This repository includes `.github/workflows/build-apk.yml`, which automatically runs unit tests and builds an installable debug APK on every push to `main`/`master` (or when triggered manually):

1. Open the **Actions** tab in your GitHub repository.
2. Select the latest **Build Downloadable APK** workflow run.
3. Under **Artifacts**, download **`sequence-royale-debug-apk`** and extract the `.apk`.
4. Transfer and install it on your Android device (API 24+).

## Build & Run Locally

1. Open the repository in **Android Studio** (or build via Gradle CLI).
2. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. Build debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. Install on any Android device or emulator (API 24+). No API keys, Firebase config, or internet access required.
