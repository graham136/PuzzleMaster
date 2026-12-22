# Puzzle Master – Competitor Feature Research

*Researched 22 Dec 2026, from the Google Play (US, English) store listings of the top results for "jigsaw puzzle". Features are taken from each listing's description, not from playing the apps. Ratings and installs are as shown on Play on that date.*

---

## 1. Where Puzzle Master stands today (from SPEC.md)

| Area | Puzzle Master today |
|---|---|
| Catalog | 20 photoreal scenes (10 landmarks, 10 nature), random pick from an unsolved pool. The player cannot choose a picture. |
| Difficulty | 3 levels: 16 (4×4), 32 (8×4), 64 (8×8) pieces |
| Piece shapes | Jigsaw or Rectangles (a setting). The cut is fixed per puzzle and difficulty. |
| Play model | Pieces snap into fixed board slots from a tray, by drag or tap-to-place. Wrong placements are rejected with a red flash, a banner and a vibration. |
| Hints | Translucent overlay and target-slot highlight, on Easy and Normal only |
| Progress | One saved game. Continue Puzzle is on the main menu. |
| Other | Rotation-aware layout, fully offline, no ads, no in-app purchases, no sound, no stats |

**Gaps and inconsistencies in the spec itself:**
- **Normal (8×4) pieces are tall rectangles.** The square image is cut into an 8×4 grid that is stretched to the board, so Normal pieces have a different shape from Easy and Hard. Consider 6×6 (36), which is also the most common entry size in competitors.
- **Hard gives no help at all.** There is no peek at the picture. Every competitor keeps some kind of preview at all sizes.
- **Exit button on the main menu.** This is not the usual Android pattern (back or home). It's harmless, but competitors don't have one.
- **The player can't pick a puzzle or replay a solved one.** Every competitor lets you browse a gallery.

---

## 2. Feature report per app

### 2.1 Jigsaw Puzzles – Puzzle Games (Easybrain) · ★4.8 · 100M+ installs
- 30,000+ HD pictures in categories (Colors, Flowers, Nature, Animals, Art, Landmarks, Hard)
- A new **daily puzzle** every day
- **Coins** earned by completing puzzles, spent on exclusive puzzles and collections
- **Mystery puzzles**: the picture is hidden until it is solved
- Offline play (puzzles can be downloaded)
- **Hint**: matches the next piece to the picture
- 36 to 400 pieces
- **Custom backgrounds**

### 2.2 Jigsaw Puzzles HD (Guru Puzzle Game) · ★4.8 · 10M+
- Thousands of HD pictures in collections, with new puzzles daily
- **Daily puzzle** and **Mystery puzzles**
- Coin system to unlock puzzles
- 4 difficulty levels
- **Rotation mode**: pieces must also be turned the right way
- Custom background
- **Multiple puzzles in progress at once**, with progress shown for each
- **Create your own puzzle from a photo**
- **Border mode**: the tray shows only edge pieces
- **Achievements and badges**
- **Bookmark favourites**
- **View the original picture** as often as you like
- Share results on social media

### 2.3 Jigsawscapes (Oakever Games) · ★4.5 · 50M+
- 60,000+ puzzles in 30+ categories, 100+ new puzzles weekly
- **Custom difficulty**: the player sets the number of pieces
- "Authentic" look: realistic wooden pieces, classic shapes, **rotate mode**
- Offline play
- Daily puzzles with rewards
- **Personal collection** and replay of finished puzzles
- **Adjustable background and zoom**
- Premium tier ("Plus") removes ads and unlocks content

### 2.4 Jigsaw Puzzles for Adults (Veraxen) · ★4.5 · 10M+
- 40,000+ puzzles in 40+ categories, aimed at relaxed and older players
- **Easy to use**: clean layout, big buttons, **no timers or pressure**
- 36 to 1,200 pieces
- Offline play
- **Progress saved any time**, so you can leave and resume
- **Zoom and soft backgrounds** to reduce eye strain
- Daily puzzle
- **Gentle sound design** with no jarring noises
- Optional rotation mode
- Favourites gallery

### 2.5 Just Jigsaws (Inertia Software) · ★4.5 · 1M+
- **"Advanced piece shaping"**: every piece is unique
- 1,000+ piece puzzles with no slowdown
- **Create puzzles from any photo** and share them with friends
- Thousands of puzzles; you build your own collection
- **Cloud sync** across devices and desktop

### 2.6 Magic Jigsaw Puzzles (Bandagames) · ★4.7 · 100M+
- 40,000+ HD pictures, including artist and brand packs
- Daily puzzles, quests and seasonal packs all year round
- **Six difficulty levels**, up to 1,200 pieces
- **Zoom** to enlarge part of the picture
- **Photo puzzles** from your own pictures, shared with a community
- **Atmospheric music**
- Online community

### 2.7 Jigsaw Puzzle Explorer (PlaySimple) · ★4.8 · 5M+
- Thousands of puzzles, with themed collections to unlock
- **Beat your best time** as a personal challenge, but **no time limits**
- Choose the difficulty and **rotate pieces** for extra challenge
- Special challenges with rewards
- **Short puzzles** for quick sessions

### 2.8 Jigsaw Puzzles Epic (Kristanix) · ★4.6 · 10M+
- 20,000+ puzzles in 400+ packs, updated for over 10 years
- **11 difficulty settings**, up to 625 pieces
- Offline play
- **Custom puzzles from your photos**
- **Different piece shapes every time**, and optional rotated pieces
- **Saves all puzzles in progress**
- **Goals** to complete
- **Zoom in and out**

### 2.9 Jigsort: Solitaire (Oakever Games) · ★4.9 · 10M+
A different take on the genre:
- Square "cards" with straight edges, shuffled on the board
- **Slide pieces around the board.** When correct neighbours touch they **snap together and move as one group**.
- The picture itself is the only clue, since there are no knob shapes to help.
- Calm, no-pressure play

### 2.10 Jigsaw Puzzle – Daily Puzzles (Critical Hit Software) · ★4.1 · 5M+
- 25,000+ hand-picked puzzles, with new packs weekly
- 9 to 400 pieces on phones, up to 1,024 on tablets
- **Daily free puzzle**
- **Credits** earned by completing puzzles, used to unlock packs
- Custom puzzles from photos
- **Music soundtracks**
- **Scatter pieces on the puzzle area**, sort pieces and fill in the edges first
- Rotation option
- **Multiple puzzles at once**, and **every solved puzzle is kept**
- Share completed puzzles
- **Leaderboards** and 40+ objectives

*All 10 apps show ads, and 9 of the 10 have in-app purchases.*

---

## 3. Feature matrix

App columns, in the order of section 2:
- **EB**: Easybrain
- **GU**: Guru HD
- **JS**: Jigsawscapes
- **VX**: Veraxen
- **JJ**: Just Jigsaws
- **MJ**: Magic
- **EX**: Explorer
- **EP**: Epic
- **JG**: Jigsort
- **CH**: Critical Hit

**PM** is Puzzle Master. ✓ means the listing mentions the feature.

| Feature | EB | GU | JS | VX | JJ | MJ | EX | EP | JG | CH | Count | PM |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Browse gallery / categories | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 10 | ✗ (random only) |
| Daily puzzle | ✓ | ✓ | ✓ | ✓ | | ✓ | | ✓ | | ✓ | 7 | ✗ |
| Piece counts above 100 | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | | ✓ | 9 | ✗ (max 64) |
| Rotation mode | | ✓ | ✓ | ✓ | | | ✓ | ✓ | | ✓ | 6 | ✗ |
| Puzzle from own photo | | ✓ | | | ✓ | ✓ | | ✓ | | ✓ | 5 | ✗ |
| Zoom / pan | | | ✓ | ✓ | | ✓ | | ✓ | | | 4 | ✗ |
| Background choice | ✓ | ✓ | ✓ | ✓ | | | | | | | 4 | ✗ |
| Several puzzles in progress | | ✓ | | | | | | ✓ | | ✓ | 3 | ✗ (one save) |
| Coins / unlock currency | ✓ | ✓ | ✓ | | | | ✓ | | | ✓ | 5 | ✗ (not wanted) |
| Achievements / goals | | ✓ | | | | | ✓ | ✓ | | ✓ | 4 | ✗ |
| Favourites / replay solved | | ✓ | ✓ | ✓ | ✓ | | | | | ✓ | 5 | ✗ |
| Share result | | ✓ | | | ✓ | ✓ | | | | ✓ | 4 | ✗ |
| Music / sound | | | | ✓ | | ✓ | | | | ✓ | 3 | ✗ |
| Hint / view original | ✓ | ✓ | | | | | | | | | 2+ | ✓ (not on Hard) |
| Edge-only filter | | ✓ | | | | | | | | ✓ | 2 | ✗ |
| Mystery (hidden picture) | ✓ | ✓ | | | | | | | | | 2 | ✗ |
| Unique cut every game | | | | | ✓ | | | ✓ | | | 2 | ✗ (fixed cut) |
| Free board, pieces snap into groups | | | | | | | | | ✓ | ✓ | 2 | ✗ (slot-based) |
| Best time / timer | | | | | | | ✓ | | | | 1 | ✗ |
| Offline | ✓ | | ✓ | ✓ | | | | ✓ | | | 4 | ✓ (fully) |
| No ads, no IAP | | | | | | | | | | | 0 | ✓ |

---

## 4. Recommendations for Puzzle Master

Ranked by value against effort. Everything here works offline with no backend, which keeps the app ad-free and self-contained.

### Tier 1 — quick wins (small, self-contained changes)
1. **Puzzle gallery.** A grid of the 20 thumbnails with a ✓ on solved ones; tap one to play it. Keep **Surprise Me** for the current random pick. This is the only feature all 10 competitors share.
2. **More difficulty levels.**
   - Suggested set: 9 (3×3), 16, 36 (6×6), 64, 100 (10×10).
   - Square grids fix the stretched Normal pieces.
   - 100 pieces probably needs Zoom (item 9).
3. **"Edges only" tray filter.** A toggle that shows only border pieces, the way real puzzlers work. The edge flags already exist in the jigsaw cut.
4. **Peek button on Hard.** Hold to see the picture for a moment. This keeps Hard hard but humane; Guru lets you "check the original picture as many times as you like".
5. **Timer, best times and stats.** Show the time and move count on the victory dialog, keep the best per puzzle and difficulty, and add a simple Stats screen. Never make it a time limit; competitors stress "no pressure".
6. **Board background choice.** 4 to 6 colours or textures in Settings. It also helps with contrast for dark images such as Northern Lights.

### Tier 2 — medium features (a strong match with what competitors offer)
7. **Rotation mode.** An optional setting: pieces start at 90° multiples, and a tap rotates one. 6 of 10 apps have it, and it adds difficulty without needing more images.
8. **Daily puzzle.**
   - Pick a scene and difficulty from the date with a fixed seed, so it works offline.
   - Show a streak counter.
   - It's cheap with our catalog but limited by having only 20 images.
9. **Zoom and pan on the board.** Pinch to zoom. It's needed once pieces go past about 64.
10. **Several puzzles in progress.** Save per puzzle ID instead of one global slot. Continue becomes a "Resume (3)" list. This also removes the "Start a new puzzle?" prompt.
11. **A new cut each game.** Seed the knob layout per game and store the seed in the save. This matches Epic and Just Jigsaws, and replaying a scene feels fresh.
12. **Puzzle from your own photo.** Use Android's Photo Picker (no storage permission), crop to the board's aspect ratio, and save a copy to app storage.
13. **Achievements.** Examples: "First puzzle", "All landmarks", "Hard with no mistakes", "7-day streak". Store them locally and show them as badges.
14. **Gentle sound.** A click when a piece snaps, a soft chime on completion, and a sound on/off toggle. Veraxen highlights "no jarring noises".

### Tier 3 — large or optional
15. **Bigger catalog and categories.** More Gemini scenes, using the existing pipeline: Animals, Cities, Art, Seasonal. Watch APK size; about 165 KB per 800×800 image.
16. **Free-board mode.** Pieces scattered on the table, snapping to neighbours and moving in groups (Jigsort, Critical Hit). This is the most "real jigsaw" feel but a major rewrite of the game screen. Do it as a separate mode, not a replacement.
17. **Mystery puzzle.** The picture is hidden: no preview, and the thumbnail is blurred until solved. This is trivial once the gallery exists.
18. **Share completed puzzle.** Use the Android share sheet with the finished image and the time.

### Not recommended
- **Coins, unlock currencies, ads and in-app purchases.** Competitors use these to make money. Puzzle Master's ad-free, offline design is a selling point in its own right.
- **Cloud sync, community features and leaderboards.** They need a backend and accounts.

### Suggested first release
Tier 1 items 1 to 6, plus Rotation mode (7) and Daily puzzle (8).
