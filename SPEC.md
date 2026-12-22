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
  - **Daily Puzzle**: Today's puzzle (see *Daily Puzzle* below). The subtitle shows "Continue today's puzzle", "✓ Done today · 🔥 N", "🔥 N-day streak — keep it going" or "A new picture every day".
  - **New Puzzle**: Opens the New Puzzle screen.
  - **Statistics**: Opens the Statistics screen.
  - **Exit**: Closes the application activity.
- **Losing a saved game**: if a puzzle is in progress, **New Puzzle** and **Daily Puzzle** first ask **"Start another puzzle?"** with **Start New** (go ahead; the saved game is discarded once the new game starts) or **Keep Current** (stay on the menu, saved game untouched). Daily Puzzle does not ask when the saved game *is* today's daily; it just continues it.

### 3. New Puzzle Screen
All four settings are remembered in `SharedPreferences` and apply to every new puzzle (including **Next Puzzle** and the daily puzzle). A continued game keeps the shape and rotation mode it was started with.
- **Difficulty**: five square grids, so every piece matches the square picture's cells:

  | Level | Grid | Pieces | Help |
  |---|---|---|---|
  | Starter | 3×3 | 9 | hints |
  | Easy | 4×4 | 16 | hints |
  | Normal | 6×6 | 36 | hints |
  | Hard | 8×8 | 64 | peek only |
  | Expert | 10×10 | 100 | peek only |

- **Piece Shape**: **Jigsaw** (default) or **Rectangles**.
- **Rotation**: **Off** (default) or **On**. When on, pieces start turned by a random 0°/90°/180°/270°; tap an already-selected tray piece to turn it a quarter clockwise.
- **Board Background**: six swatches: Midnight (default), Navy, Felt, Wood, Slate, Linen. Applies to every game, including continued ones. Each has its own empty-slot outline colour (dark outlines on Linen).
- **Choose Picture**: opens the Gallery.
- **Surprise Me**: starts a random unsolved picture (see *Unsolved Pool* below).
- **Back to Menu** (also the system back gesture).

### 3a. Gallery
- Grid of all 80 picture thumbnails in 8 category sections (Landmarks, Nature, Animals, Flowers & Gardens, Seasons & Holidays, Cozy Homes, Food, Art). A scrolling row of category chips under the header jumps to each section. The header shows the chosen difficulty and how many pictures have been solved (e.g. `3/80 solved`).
- Each tile shows the picture, its title and either its best time at the chosen difficulty or its location. Pictures ever completed carry a green **✓**.
- Tapping a tile starts that picture at the chosen difficulty. **Back** (or system back) returns to the New Puzzle screen.

### 3b. Statistics
- Tiles: puzzles completed, pictures solved (`n / 80`), total time puzzling, no-mistake solves, current daily streak, best daily streak.
- **By difficulty** table: puzzles solved and best time for each level.

### 3c. Daily Puzzle
- One picture per day, picked from the date alone (days since 1970 in the device's time zone, seeded random), so it works offline. It is never the same picture two days running.
- Always played at **Normal** (36 pieces) with the player's current shape and rotation settings. The top bar title reads `Daily · <title>`.
- Completing it on the same day extends the streak (a streak survives if the last daily was completed yesterday, otherwise it restarts at 1). Replaying it after it is done doesn't change the streak.

### 4. Game Screen Layout & Controls
- **Orientation**: The app follows the device orientation. Rotating keeps the current screen and game exactly as they are (the activity handles orientation changes itself instead of restarting).
  - **Portrait**: board on top, piece tray along the bottom.
  - **Landscape**: board on the left (~80% width), piece tray down the right-hand side (~20%), scrolling vertically. Side navigation bars and camera cutouts are padded clear.
- **Piece Shapes**:
  - **Jigsaw**: classic interlocking pieces. Each inner edge has a knob on one piece and a matching hole on its neighbour; outer edges are flat. Knobs are 22% of the piece's shorter side and overlap neighbouring cells on the board. The cut is fixed per puzzle and difficulty, so a resumed game matches the saved one. Empty slots show their jigsaw outline.
  - **Rectangles**: plain rectangular tiles; empty slots show a rectangular grid.
- **Top Bar**:
  - Top-left Back button. The system back gesture/button does the same: saves progress and returns to the Main Menu.
  - Puzzle Title & Location info with live progress indicator and timer (e.g. `Paris, France • 12 / 16 • ⏱ 3:41`).
  - **Timer**: counts only while the game screen is open and the app is in the foreground. It is saved with the game, so it carries on when a game is continued.
  - Toggleable **Hint** Button on Starter, Easy and Normal.
  - **Peek** button (eye) in the same place on Hard and Expert: while held, the full picture covers the board; releasing hides it.
  - Padded with `statusBarsPadding()` to sit comfortably below the device status bar and notch.
- **Puzzle Board (Top Area)**:
  - Fills the full screen: 100% of the horizontal width and all of the height between the top bar and the piece tray (~74% screen weight in portrait; in landscape all the space left of the tray). The board does **not** keep the image's square aspect ratio; slots and the image stretch to fill the available space.
  - Displays empty slot outlines and correctly placed pieces.
  - Background colour from the **Board Background** setting.
  - Displays 35% translucent hint overlay when Hint toggle is active.
  - When Hint toggle is active and a tray piece is selected, its correct slot is highlighted (gold outline and orange fill). With hints off, or on Hard and Expert, no slot is ever highlighted.
- **Puzzle Piece Tray (Bottom Area)**:
  - Taller scroll container (~26% screen weight with `navigationBarsPadding()`) providing a large touch contact surface for horizontal scrolling.
  - Smooth scrolling through remaining unplaced puzzle pieces (horizontal in portrait, vertical in landscape).
  - **Edges** toggle at the start of the tray (left in portrait, top in landscape): when on, the tray shows only border pieces. Once those are all placed it shows "All edge pieces placed!".
  - In rotation mode, tray pieces (and the dragged preview) are drawn at their current turn; turning animates.
  - **Dual Controls**:
    - **Drag & Drop**: Touch and drag a piece towards the board (upwards in portrait, leftwards in landscape). Floating preview piece appears at exact root touch coordinates and snaps into place when released over the correct grid slot.
    - **Tap to Place**: Tap a piece in the tray to select it (gold outline), then tap a grid slot on the board to place it.
  - **Wrong Placement Feedback**: Dropping or tapping a piece onto the wrong slot (or an already-filled one) leaves the piece in the tray and:
    - flashes that slot red (outline and fill, in the slot's jigsaw or rectangular shape) for about 1 second,
    - shows a "Not quite — that piece goes somewhere else" banner at the top of the board,
    - gives a haptic vibration,
    - counts one **mistake**.
    - In rotation mode, the right piece in the right slot but not yet the right way up is also refused, with the banner "Right spot — turn the piece to fit" (not counted as a mistake).
    - A piece dropped outside the board simply returns to the tray with no feedback.
- **Victory Dialog**:
  - Celebratory completion message upon placing the final piece.
  - Shows the time and mistake count, then "First solve at this level!", "🏆 New best time! (was m:ss)" or "Best time: m:ss" for this picture and difficulty.
  - After today's daily puzzle it also shows "🔥 Daily streak: N days".
  - Options for **Next Puzzle** (a random unsolved picture at the same difficulty) or **Main Menu**.

---

## 🎨 Puzzle Art Catalog (80 Scenes in 8 Categories)

All puzzle art is generated with Google Gemini, one square image per scene matching the description below: photorealistic photographs for the first seven categories, and original paintings and artworks for **Art**. The gallery shows each category as a section, in this order, with a row of category chips at the top that jump to each section.

- Bundled as 800×800 JPEGs in `res/drawable-nodpi/` (`scene_01_eiffel_tower.jpg` … `scene_80_abstract_colours.jpg`; scene file number = puzzle id + 1), loaded by `data/PuzzleImages.kt`. The three most recent full-size pictures and all gallery thumbnails (200×200, 16-bit colour) are cached.
- The 2048×2048 Gemini originals are kept in `gemini_originals/` (git-ignored) so the bundled copies can be re-exported at another size.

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

### 🐾 Animals (10)
21. **Red Fox in Snow** (Yellowstone, USA) - A red fox sitting in fresh snow in a winter forest, soft morning light, snowflakes falling.
22. **Elephants at Sunset** (Serengeti, Tanzania) - A family of African elephants walking across the savanna at golden sunset with acacia trees.
23. **Cat on the Windowsill** (Cozy Cottage) - A fluffy ginger cat curled up on a sunny windowsill beside potted geraniums and lace curtains.
24. **Golden Retriever Meadow** (English Countryside) - A happy golden retriever running through a meadow of wildflowers on a summer afternoon.
25. **Bengal Tiger** (Ranthambore, India) - A Bengal tiger walking through tall grass beside a forest stream, dappled sunlight.
26. **Rainforest Macaws** (Amazon, Brazil) - A pair of scarlet macaws perched on a branch in a lush green rainforest.
27. **Sea Turtle Reef** (Great Barrier Reef, Australia) - A green sea turtle swimming over a colourful coral reef with tropical fish in clear blue water.
28. **Emperor Penguins** (Antarctica) - Emperor penguins with fluffy chicks on the ice under a pastel polar sky with icebergs.
29. **Highland Cow** (Scottish Highlands) - A shaggy Highland cow with long horns standing in purple heather, misty mountains behind.
30. **Hummingbird** (Costa Rica) - A hummingbird hovering beside bright red tropical flowers, wings in motion, blurred green background.

### 🌷 Flowers & Gardens (10)
31. **Tulip Fields** (Lisse, Netherlands) - Endless rows of red, yellow and pink tulips leading to a traditional windmill under a blue sky.
32. **Lavender Fields** (Provence, France) - Rows of purple lavender in bloom leading to a stone farmhouse at sunset.
33. **Sunflower Field** (Tuscany, Italy) - A vast field of sunflowers facing the sun with rolling hills and cypress trees.
34. **English Rose Garden** (Kent, UK) - A romantic English rose garden with pink and white climbing roses over a wooden arch and a gravel path.
35. **Wisteria Tunnel** (Kitakyushu, Japan) - A long tunnel of hanging purple and white wisteria blossoms with a path underneath.
36. **Cottage Garden** (Cotswolds, UK) - A stone cottage with a colourful cottage garden of foxgloves, delphiniums and hollyhocks.
37. **Alpine Wildflowers** (Dolomites, Italy) - An alpine meadow full of colourful wildflowers with jagged mountain peaks behind.
38. **Lotus Pond** (Hangzhou, China) - Pink lotus flowers and large green leaves on a calm pond with a stone bridge in the distance.
39. **Poppy Field** (Tuscany, Italy) - A field of red poppies swaying in the breeze with a farmhouse on a hill at golden hour.
40. **Flower Market Stall** (Amsterdam, Netherlands) - A flower market stall overflowing with buckets of tulips, peonies and roses in many colours.

### ❄️ Seasons & Holidays (10)
41. **Christmas Village** (Alsace, France) - A snowy Christmas market square at dusk with timber-framed houses, string lights and a tall decorated tree.
42. **Winter Cabin** (Lapland, Finland) - A snow-covered log cabin with glowing windows in a pine forest at blue hour, smoke from the chimney.
43. **Pumpkin Harvest** (Vermont, USA) - A farm stand piled with pumpkins, gourds and hay bales in front of a red barn, autumn trees.
44. **Spring Blossom Lane** (Bonn, Germany) - A quiet street lined with pink cherry blossom trees forming a canopy over the road in spring.
45. **Beach Huts in Summer** (Cornwall, UK) - A row of colourful wooden beach huts on a sandy beach with blue sea and summer sky.
46. **Reindeer in the Snow** (Norway) - A reindeer in a snowy landscape with frosted birch trees and a pink winter sunrise.
47. **Autumn Lake** (Ontario, Canada) - A calm lake reflecting maple trees in red and orange autumn colours with a red canoe on the shore.
48. **Spring Meadow** (Bavaria, Germany) - A green spring meadow with daffodils, a small chapel and snowy alpine peaks behind.
49. **Lantern Festival** (Hoi An, Vietnam) - A riverside old town at night decorated with hundreds of colourful silk lanterns reflecting on the water.
50. **Christmas by the Fire** (Family Living Room) - A cozy living room with a decorated Christmas tree, wrapped presents and a crackling stone fireplace.

### 🏡 Cozy Homes (10)
51. **Thatched Cottage** (Devon, UK) - A white thatched-roof cottage with roses around the door and a picket fence.
52. **Farmhouse Kitchen** (Country Farmhouse) - A sunny farmhouse kitchen with a wooden table, fresh bread, copper pans and herbs on the windowsill.
53. **Reading Nook** (Cozy Library) - A cozy window seat reading nook with cushions, a knitted blanket, a cup of tea and tall bookshelves on a rainy day.
54. **Summer Porch** (Georgia, USA) - A wraparound porch of a white house with rocking chairs, hanging ferns and a glass of lemonade.
55. **Mediterranean Terrace** (Santorini, Greece) - A whitewashed terrace with blue doors, bougainvillea and a view over the sea at sunset.
56. **Canal Houses** (Amsterdam, Netherlands) - Tall narrow canal houses with bicycles on a bridge and flower boxes, reflected in the canal.
57. **Alpine Chalet** (Grindelwald, Switzerland) - A wooden chalet with red geraniums in window boxes on a green alpine slope with mountains behind.
58. **Lakeside Cabin** (British Columbia, Canada) - A wooden cabin with a dock on a calm lake surrounded by pine forest, morning mist.
59. **Colourful Houses** (Burano, Italy) - Brightly painted houses along a small canal with boats and laundry hanging between windows.
60. **Garden Greenhouse** (Backyard Garden) - A Victorian glass greenhouse full of plants, terracotta pots and a potting bench in warm sunlight.

### 🍰 Food (10)
61. **Fruit Market** (Barcelona, Spain) - A market stall with neatly stacked colourful fruit: oranges, berries, mangoes, grapes and melons.
62. **Macarons** (Paris Patisserie) - Rows of pastel macarons in many flavours on a patisserie counter.
63. **Breakfast Table** (Sunny Kitchen) - A breakfast table with pancakes, berries, croissants, orange juice and coffee in morning sunlight.
64. **Wood-Fired Pizza** (Naples, Italy) - A fresh margherita pizza coming out of a glowing wood-fired brick oven.
65. **Sushi Platter** (Tokyo, Japan) - A beautifully arranged sushi and sashimi platter on a dark wooden board.
66. **Spice Market** (Marrakech, Morocco) - Cones and baskets of colourful spices piled high in a souk market.
67. **Cupcake Display** (Bakery Window) - A bakery display of colourful frosted cupcakes with sprinkles on cake stands.
68. **Garden Harvest** (Kitchen Garden) - A wicker basket overflowing with fresh garden vegetables: tomatoes, carrots, peppers and lettuce on a rustic table.
69. **Gelato Counter** (Florence, Italy) - A gelato shop counter with many colourful tubs of Italian ice cream decorated with fruit.
70. **Afternoon Tea** (London, UK) - An afternoon tea set with a three-tier stand of sandwiches, scones and cakes, porcelain teapot and roses.

### 🎨 Art (10)
71. **Impressionist Garden** (Oil Painting) - An original impressionist-style oil painting of a garden pond with water lilies and a footbridge, visible brushstrokes.
72. **Watercolour Harbour** (Watercolour) - An original watercolour painting of a small fishing harbour with colourful boats and houses.
73. **Moonlit Village** (Oil Painting) - An original oil painting of a hillside village with glowing windows under a full moon and a deep blue night sky, thick expressive brushstrokes.
74. **Stained Glass Window** (Stained Glass) - An original colourful stained glass window design with flowers and birds, light shining through.
75. **Mountain Woodblock** (Woodblock Print) - An original Japanese woodblock print style scene of a red arched bridge over a mountain stream with pine trees and a snowy peak.
76. **Peacock Mosaic** (Mosaic) - An original detailed tile mosaic of a peacock with its tail spread in blue, green and gold.
77. **Art Nouveau Seasons** (Art Nouveau) - An original Art Nouveau style illustration of a woman with flowing hair surrounded by flowers and ornamental frames, no text.
78. **Folk Art Village** (Folk Painting) - An original naive folk art painting of a colourful village with houses, trees, animals and people at a summer fair.
79. **Still Life with Fruit** (Oil Painting) - An original classical oil painting still life of fruit, a jug and flowers on a table with dramatic lighting.
80. **Abstract Colours** (Abstract) - An original vibrant abstract painting of overlapping geometric shapes and bold colours.

---

## 💾 State Persistence & Logic

- **Unsolved Pool Randomization**:
  - Saved in `SharedPreferences`.
  - Picks random unsolved puzzle from catalog.
  - Prevents repeating solved puzzles until all 80 are complete, then resets pool.
- **Mid-Game Saved State**:
  - Stores active puzzle ID, difficulty, piece shape, rotation mode and each tray piece's turn, placed piece slots, remaining piece tray list, elapsed time, mistakes, and the day number if it is a daily puzzle. (Games saved before piece shapes existed resume as Rectangles.)
  - Automatically saved after every piece placement, when exiting to main menu (Back button or system back) and when the app goes to the background.
  - A save that no longer fits its difficulty's grid (an old 8×4 Normal game) is discarded on load.
  - Cleared automatically upon puzzle completion.
- **Statistics**: per picture and difficulty best time; per difficulty completion count and best time; total time; no-mistake solves; every picture ever completed (including those in the unsolved-pool record from before statistics existed); daily last-completed day, streak and best streak.

---

## 🖼️ Android Adaptive Icon
- **Background**: Deep indigo diagonal gradient (`#3A0F52` → `#1C0628` → `#0D0214`) with subtle grid overlay (`ic_launcher_background.xml`).
- **Foreground**: Interlocking puzzle pieces in gold (`#FFD54F`), orange (`#FF9800`), deep red (`#FF5722`), and yellow (`#FFE082`) with clean white outlines (`ic_launcher_foreground.xml`).
