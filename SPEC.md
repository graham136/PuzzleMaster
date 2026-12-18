# Puzzle Master - Application Specification

**Puzzle Master** is a modern, self-contained Android jigsaw puzzle application built using Kotlin and Jetpack Compose.

---

## 📱 Application Flow & User Interface

### 1. Splash Screen
- **Visuals**: Features a Phoenix rising with layered yellow, orange, and fiery gold feather gradients, animated wing flap, aura pulse, and floating ember particles.
- **Title**: Scaled **"Puzzle Master"** title banner with gradient gold/amber styling.
- **Subtitle**: "Unleash Your Inner Genius" shown beneath the title.
- **Prompt**: "Tap anywhere to continue" shown at the bottom of the screen.
- **Navigation**: Auto-navigates to the Main Menu after ~2.5 seconds or immediately when tapped.

### 2. Main Menu
- **Title**: Scaled **"Puzzle Master"** title banner.
- **Centered Navigation Options**:
  - **Continue Puzzle**: Displayed **only** when an uncompleted saved puzzle game exists in local storage. Resumes saved puzzle state immediately.
  - **New Puzzle**: Opens the Difficulty Selection Screen. If a puzzle is in progress, first asks **"Start a new puzzle?"** with **Start New** (continue to Difficulty Selection; the saved game is discarded once a difficulty is chosen) or **Keep Current** (stay on the menu, saved game untouched).
  - **Exit**: Closes the application activity.

### 3. Difficulty Selection Screen
- **Piece Shape** picker above the difficulty options: **Jigsaw** (default) or **Rectangles**.
  - The choice is remembered in `SharedPreferences` and applies to every new puzzle (including **Next Puzzle**).
  - A continued game always uses the shape it was started with.
- **Centered Difficulty Options**:
  - **Easy**: 16 pieces (4×4 grid) with hint overlay support.
  - **Normal**: 32 pieces (8×4 grid) with hint overlay support.
  - **Hard**: 64 pieces (8×8 grid) no hints allowed.
  - **Back to Menu**: Returns to Main Menu.

### 4. Game Screen Layout & Controls
- **Orientation**: The app follows the device orientation. Rotating keeps the current screen and game exactly as they are (the activity handles orientation changes itself instead of restarting).
  - **Portrait**: board on top, piece tray along the bottom.
  - **Landscape**: board on the left (~80% width), piece tray down the right-hand side (~20%), scrolling vertically. Side navigation bars and camera cutouts are padded clear.
- **Piece Shapes**:
  - **Jigsaw**: classic interlocking pieces. Each inner edge has a knob on one piece and a matching hole on its neighbour; outer edges are flat. Knobs are 22% of the piece's shorter side and overlap neighbouring cells on the board. The cut is fixed per puzzle and difficulty, so a resumed game matches the saved one. Empty slots show their jigsaw outline.
  - **Rectangles**: plain rectangular tiles; empty slots show a rectangular grid.
- **Top Bar**:
  - Top-left Back button. The system back gesture/button does the same: saves progress and returns to the Main Menu.
  - Puzzle Title & Location info with live progress indicator (e.g. `12 / 16`).
  - Toggleable Hint Button (available on Easy & Normal; hidden on Hard).
  - Padded with `statusBarsPadding()` to sit comfortably below the device status bar and notch.
- **Puzzle Board (Top Area)**:
  - Fills the full screen: 100% of the horizontal width and all of the height between the top bar and the piece tray (~74% screen weight in portrait; in landscape all the space left of the tray). The board does **not** keep the image's square aspect ratio; slots and the image stretch to fill the available space.
  - Displays empty slot outlines and correctly placed pieces.
  - Displays 35% translucent hint overlay when Hint toggle is active.
  - When Hint toggle is active and a tray piece is selected, its correct slot is highlighted (gold outline and orange fill). With hints off, or on Hard, no slot is ever highlighted.
- **Puzzle Piece Tray (Bottom Area)**:
  - Taller scroll container (~26% screen weight with `navigationBarsPadding()`) providing a large touch contact surface for horizontal scrolling.
  - Smooth scrolling through remaining unplaced puzzle pieces (horizontal in portrait, vertical in landscape).
  - **Dual Controls**:
    - **Drag & Drop**: Touch and drag a piece towards the board (upwards in portrait, leftwards in landscape). Floating preview piece appears at exact root touch coordinates and snaps into place when released over the correct grid slot.
    - **Tap to Place**: Tap a piece in the tray to select it (gold outline), then tap a grid slot on the board to place it.
  - **Wrong Placement Feedback**: Dropping or tapping a piece onto the wrong slot (or an already-filled one) leaves the piece in the tray and:
    - flashes that slot red (outline and fill, in the slot's jigsaw or rectangular shape) for about 1 second,
    - shows a "Not quite — that piece goes somewhere else" banner at the top of the board,
    - gives a haptic vibration.
    - A piece dropped outside the board simply returns to the tray with no feedback.
- **Victory Dialog**:
  - Celebratory completion message upon placing the final piece.
  - Options for **Next Puzzle** or **Main Menu**.

---

## 🎨 Puzzle Art Catalog (20 Detailed Illustrated Scenes)

All puzzle art is drawn in code as detailed illustrations, with zero external asset dependencies (no image files). Each scene includes every element listed below and uses multi-stop atmospheric sky gradients, sun and light glows, light beams and god rays, shaded stone, marble and rock, texture (sand, foliage, cobbles, stars), mirror reflections on water, and a soft camera vignette.

- Rendered at 800×800 from a 1000×1000 design space (`data/art/`: `Art.kt` drawing toolkit, `BuildingScenes.kt`, `NatureScenes.kt`).
- Each scene uses a fixed random seed, so it looks identical every time it is drawn.

### 🏛️ Popular Buildings (10)
1. **Eiffel Tower** (Paris, France) - Twilight gradient sky, river Seine, illuminated tower spire & searchlight beam.
2. **Taj Mahal** (Agra, India) - Morning pastel sky, central reflecting pool, white marble domes & minarets.
3. **The Colosseum** (Rome, Italy) - Mediterranean azure sky, golden sandstone arches & ruins.
4. **Big Ben** (London, UK) - Dusk skyline, Thames river reflections, glowing clock tower face.
5. **Great Wall of China** (Huairou, China) - Winding stone wall & watchtowers along rolling green mountain ridges.
6. **Statue of Liberty** (New York, USA) - Fiery sunset harbor, copper Lady Liberty holding glowing torch.
7. **Pyramids of Giza** (Giza, Egypt) - Crimson desert sunset, Great Pyramid & Khafre pyramid with sand dunes.
8. **Sydney Opera House** (Sydney, Australia) - Harbour blue waters & white sail shell structures.
9. **Leaning Tower of Pisa** (Pisa, Italy) - Tuscan lawn & ringed white marble leaning campanile.
10. **Burj Khalifa** (Dubai, UAE) - Twilight Dubai skyline & soaring needle spire with LED beacon.

### 🌲 Nature Scenes (10)
11. **Enchanted Forest** (Deep Woodland) - Emerald canopy, god rays, Redwood trunks & glowing magic mushrooms.
12. **Tropical Beach** (Maldives) - Turquoise ocean waves, golden sand, palm trees & sunset.
13. **Alpine Mountain & Lake** (Swiss Alps) - Jagged snowcapped peak reflected in crystal mirror lake.
14. **Majestic Waterfall** (Iguazu Falls) - Cascading white falls, jungle cliffs & rainbow mist.
15. **Golden Desert Dunes** (Sahara) - Fluid sand dunes with sharp windward & shadow contrast.
16. **Northern Lights Aurora** (Norway) - Green/violet dancing aurora curtains over arctic snow peaks.
17. **Grand Canyon** (Arizona, USA) - Red/terracotta rock strata layers & Colorado river.
18. **Golden Autumn Woods** (Vermont, USA) - Crimson, orange, and gold leaf canopy with forest path.
19. **Volcanic Lava Lake** (Hawaiʻi, USA) - Smoldering crater, basalt rock & glowing orange lava streams.
20. **Cherry Blossom Garden** (Kyoto, Japan) - Pink Sakura blossoms, red bridge & koi pond pagoda.

---

## 💾 State Persistence & Logic

- **Unsolved Pool Randomization**:
  - Saved in `SharedPreferences`.
  - Picks random unsolved puzzle from catalog.
  - Prevents repeating solved puzzles until all 20 are complete, then resets pool.
- **Mid-Game Saved State**:
  - Stores active puzzle ID, difficulty, piece shape, placed piece slots, and remaining piece tray list. (Games saved before piece shapes existed resume as Rectangles.)
  - Automatically saved after every piece placement or when exiting to main menu (Back button or system back).
  - Cleared automatically upon puzzle completion.

---

## 🖼️ Android Adaptive Icon
- **Background**: Deep indigo diagonal gradient (`#3A0F52` → `#1C0628` → `#0D0214`) with subtle grid overlay (`ic_launcher_background.xml`).
- **Foreground**: Interlocking puzzle pieces in gold (`#FFD54F`), orange (`#FF9800`), deep red (`#FF5722`), and yellow (`#FFE082`) with clean white outlines (`ic_launcher_foreground.xml`).
