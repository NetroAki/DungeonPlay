# DungeonPlay - Game Implementation Documentation

This document describes how each of the 6 games should work within the generated dungeon structure.

## Overview

DungeonPlay is an expanded/reimagined version of the original DungeonPlay mod, featuring 6 puzzle and arcade games in procedurally generated dungeon rooms. Each game uses a stage-based architecture for managing game flow and state.

## Dungeon Structure

Each game room contains:
- **Game Master Block**: The central floor block that manages the game instance
- **Board Cell Blocks**: Interactive floor blocks that represent the game board
- **Reward Chests**: Spawn upon successful completion
- **Punishment Systems**: Activate upon failure (zombies, explosions, or lava)

### Room Layout
- Rooms are 15x15x5 blocks (width x depth x height)
- **All games are played on the floor** - the game grid is laid out as floor blocks
- Game Master Block at the center of the floor grid
- Board Cell Blocks arranged in a grid pattern on the floor around the Game Master
- Players walk on the game board and interact by clicking floor blocks
- 3 attempts per game before punishment triggers
- Progressive difficulty levels available

### Floor Grid System
- Each cell is a clickable floor block (custom block type: `BoardCellBlock`)
- Visual state rendered on top surface of blocks
- Players stand on/walk across the game board
- Click detection through block interaction events
- Grid expands from Game Master Block in all 4 directions

### Floor Block Rendering
All game visuals are displayed on the floor:
- **Top Surface**: Shows game state (colors, numbers, symbols)
- **Block Entity Renderer**: `GameMasterBlockEntityRenderer` renders game state across floor blocks
- **Dynamic Textures**: Floor blocks change appearance based on game state
- **Particle Effects**: Emitted from floor blocks for visual feedback
- **Light Emission**: Some game states cause blocks to emit light (Lights Out, Simon Says)
- **Player Height**: Players walk at Y+1, game renders at Y (floor level)

### Floor Block Interaction
- **Left Click**: Primary action (reveal, place, select)
- **Right Click**: Secondary action (flag, mark, deselect)
- **Shift+Click**: Special actions (quick-mark in Minesweeper)
- **Click Detection**: Raytrace from player to floor block
- **Range Limit**: Players must be within 5 blocks to interact
- **Visual Feedback**: Clicked blocks briefly glow/flash

### Example Floor Layout (Side View)
```
         [PLAYER]          <- Player walks on top of blocks (Y+1)
            |
    ════════════════       <- Air (Y+1)
    [R][G][B][G][R]        <- Floor blocks with game textures (Y)
    ════════════════       <- Stone foundation (Y-1)
```

### Example Floor Layout (Top-Down Minesweeper)
```
Player's view looking down at floor:

┌─────┬─────┬─────┬─────┬─────┐
│  ?  │  ?  │  ?  │  ?  │  ?  │  <- Hidden cells (gray floor)
├─────┼─────┼─────┼─────┼─────┤
│  ?  │  1  │  0  │  1  │  ?  │  <- Revealed cells (numbers on floor)
├─────┼─────┼─────┼─────┼─────┤
│  ?  │  0  │ [G] │  0  │  ?  │  <- Game Master in center
├─────┼─────┼─────┼─────┼─────┤
│  ?  │  2  │  0  │  1  │  F  │  <- F = flagged (red floor texture)
├─────┼─────┼─────┼─────┼─────┤
│  ?  │  ?  │  ?  │  ?  │  ?  │
└─────┴─────┴─────┴─────┴─────┘

Each cell is a separate floor block the player can click.
```

---

## 1. Minesweeper

### Game Description
Classic mine-finding deduction puzzle where players must reveal all safe cells and flag all mines.

### Win Condition (Original DungeonPlay Logic)
Players must:
1. **Flag all mines** by right-clicking cells
2. **Reveal all non-mine cells** by left-clicking
3. **Never flag a non-mine** (instant loss)

This differs from traditional Minesweeper where flagging is optional. The original DungeonPlay requires explicit flagging of all mines.

### Room Layout
```
Grid: 8x8 (Easy), 10x10 (Medium), 12x12 (Hard)
Mines: 10 (Easy), 20 (Medium), 35 (Hard)

FLOOR GRID LAYOUT (Top-down view):
[G] = Game Master Block (center floor block)
[?] = Hidden Cell (floor block)
[F] = Flagged Cell (floor block with flag texture)
[0-8] = Revealed Cell (floor block showing number)
[X] = Mine (floor block, only visible when hit)

? ? ? ? ? ? ? ?
? ? ? ? ? ? ? ?
? ? ? G ? ? ? ?  <- Player walks on these floor blocks
? ? ? ? ? ? ? ?
? ? ? ? ? ? ? ?

Players walk across the grid and click individual floor blocks to reveal/flag them.
```

### Player Interaction
- **Left Click**: Reveal a cell
  - If mine: Game Over (lose)
  - If safe: Reveal cell and show adjacent mine count
  - If zero: Auto-reveal surrounding cells
- **Right Click**: Toggle flag on/off
  - Flagged cells cannot be revealed
  - Flagging a non-mine = instant loss when all cells processed

### Stages
1. **MinesweeperSetupStage**: Generate board with mines
2. **MinesweeperPlayingStage**: Handle reveals and flags
3. **MinesweeperGameEndStage**: Display results and spawn rewards

### Rendering (Floor Block Textures)
All rendering is displayed on the top surface of floor blocks:
- **Hidden cells**: Gray floor texture (#808080)
- **Revealed cells**: Light gray floor with number overlay (1-8)
- **Flagged cells**: Red flag texture on floor (#FF0000)
- **Mines (when revealed)**: Black explosion texture (#000000)
- **Numbers**: Rendered as text on floor surface, color-coded by count

### Rewards
- Easy: 1 chest (basic loot)
- Medium: 2 chests (better loot)
- Hard: 3 chests (best loot)

---

## 2. Tents and Trees

### Game Description
Logical placement puzzle where players place tents adjacent to trees following row and column clues.

### Win Condition
1. Each tree must have exactly one tent adjacent (horizontally or vertically)
2. Each tent must be adjacent to exactly one tree
3. Tents cannot be adjacent to other tents (including diagonally)
4. Row and column clue numbers must match the number of tents

### Room Layout
```
Grid: 6x6 (Small), 8x8 (Medium), 10x10 (Large)

FLOOR GRID LAYOUT (Top-down view):
[G] = Game Master Block (center floor block)
[T] = Tree (floor block with tree texture)
[▲] = Tent (floor block with tent texture)
[·] = Empty cell (plain floor block)
[?] = Marked cell (floor block with X marking)

   2 1 2 1 1 1  <- Column clues (displayed on wall/UI)
1 [·][T][·][·][·][·]
2 [·][·][·][T][▲][·]
1 [·][·][G][·][·][·]  <- Player walks on floor grid
1 [T][·][·][·][·][·]
2 [·][·][▲][·][T][·]
1 [·][·][·][·][·][·]
↑ Row clues (displayed on wall/UI)

Players walk across the floor grid and click blocks to place/remove tents.
```

### Player Interaction
- **Left Click**: Place tent (or cycle through: empty → tent → marked → empty)
- **Right Click**: Mark cell as "no tent here" (player hint)
- Cannot place tents on tree cells
- Visual feedback for invalid placements

### Stages
1. **TentsAndTreesPlayingStage**: Handle placement and validation

### Rendering (Floor Block Textures)
All rendering is displayed on the top surface of floor blocks:
- **Empty cells**: Light green grass-like floor texture (#90EE90)
- **Trees**: Dark green tree texture on floor (#228B22)
- **Tents**: Orange tent texture on floor (#FFA500)
- **Marked cells**: Gray floor with X overlay (#C0C0C0)
- **Clue numbers**: Rendered on room walls or floating text above grid edges

### Puzzle Generation
1. Generate valid tent configuration
2. Place trees adjacent to tents
3. Calculate row and column clues
4. Remove tents for player to solve

### Rewards
- Small: 1 chest
- Medium: 2 chests
- Large: 3 chests

---

## 3. Lights Out

### Game Description
Pattern toggle puzzle where clicking a cell toggles itself and its four adjacent neighbors. Goal: turn all lights off.

### Win Condition
All cells must be in the "off" state (black).

### Room Layout
```
Grid: 3x3 (Small), 5x5 (Medium), 7x7 (Large)

FLOOR GRID LAYOUT (Top-down view):
[G] = Game Master Block (center floor block)
[○] = Light On (glowing floor block - yellow/white)
[●] = Light Off (dark floor block - gray/black)

○ ○ ● ○ ○
○ ● ● ● ○
● ● G ● ●  <- Player walks on floor grid
○ ● ● ● ○
○ ○ ● ○ ○

Players walk across and click any floor block to toggle it and adjacent blocks.
Each block emits light particles when in "on" state.
```

### Player Interaction
- **Click any cell**: Toggle that cell and 4 adjacent cells (up, down, left, right)
- Edge cells only toggle in valid directions
- No limit on number of moves

### Puzzle Generation
1. Start with all lights off
2. Randomly click cells to generate solvable puzzle
3. Ensures solution exists (all Lights Out puzzles are solvable with linear algebra)

### Stages
1. **LightsOutSetupStage**: Generate puzzle pattern
2. **LightsOutPlayingStage**: Handle clicks and toggle logic
3. **LightsOutGameEndStage**: Display results

### Rendering (Floor Block Textures)
All rendering is displayed on the top surface of floor blocks:
- **Lights On**: Bright yellow/white glowing floor blocks (#FFFF00)
  - Emits light level 15 (full brightness)
  - Particle effects: Yellow sparkles rising from block
- **Lights Off**: Dark gray non-glowing floor (#404040)
  - No light emission
- **Toggle animation**: Brief white flash when clicked
- Visual feedback makes it clear which blocks are affecting neighbors

### Rewards
- Small (3x3): 1 chest
- Medium (5x5): 2 chests
- Large (7x7): 3 chests

---

## 4. Whack-a-Mole

### Game Description
Fast-paced arcade game where players must click moles before they disappear.

### Win Condition
Score enough points within the time limit by successfully clicking moles.

### Room Layout
```
Grid: 3x3 holes

FLOOR GRID LAYOUT (Top-down view):
[G] = Game Master Block (center floor block)
[○] = Empty hole (floor block showing hole texture - dark brown)
[M] = Mole (floor block showing mole popping up - brown)

○ M ○
○ G ○  <- Player walks on floor grid
M ○ ○

Time: 60s
Target Score: 30 (Easy), 50 (Medium), 75 (Hard)

Players walk around and quickly click floor blocks when moles pop up.
Each hole is a separate floor block that changes texture when mole appears.
```

### Player Interaction
- **Click mole**: +1 point, mole disappears
- **Miss click**: No penalty
- Moles appear for random duration (0.5-2 seconds)
- Multiple moles can be up simultaneously

### Stages
1. **WhackAMoleSetupStage**: Initialize timer and score
2. **WhackAMolePlayingStage**: Spawn moles and handle clicks
3. **WhackAMoleGameEndStage**: Display final score

### Mole Spawning Logic
- Random selection of holes
- 1-3 moles active at a time
- Spawn rate increases with difficulty
- Each mole stays up for random time

### Rendering (Floor Block Textures)
All rendering is displayed on the top surface of floor blocks:
- **Empty hole**: Dark brown hole texture on floor (#654321)
- **Mole up**: Brown mole popping out of hole texture (#8B4513)
  - Animated: Mole rises from hole
  - Particle effects: Dirt particles when mole appears
- **Mole hit**: Brief green flash on floor block, then returns to empty hole
- **Score display**: Floating text above the grid or on room wall
- **Timer**: Countdown displayed on room wall or as floating text

### Rewards
Based on score:
- Score ≥ target: 3 chests
- Score ≥ 75% target: 2 chests
- Score ≥ 50% target: 1 chest
- Score < 50%: No reward

---

## 5. Candy Crush

### Game Description
Match-3 puzzle where players swap adjacent candies to create matches of 3+ same colors.

### Win Condition
Reach target score within limited moves through matching candies.

### Room Layout
```
Grid: 6x6 (Easy), 7x7 (Medium), 8x8 (Hard)
Candy Types: 6 colors (Red, Orange, Yellow, Green, Blue, Purple)

Target Score: 500 (Easy), 1000 (Medium), 1500 (Hard)
Max Moves: 25 (Easy), 20 (Medium), 15 (Hard)

FLOOR GRID LAYOUT (Top-down view):
[G] = Game Master Block (center floor block)
R/O/Y/G/B/P = Colored candy floor blocks

R O Y G B P
O Y G B P R
Y G B P R O
G B G R O Y  <- Player walks on colorful floor grid
B P R O Y G
P R O Y G B

Players walk across the candy grid and click blocks to select/swap them.
Each floor block displays its candy color/texture on the top surface.
Selected blocks glow with a white outline.
```

### Player Interaction
- **First Click**: Select a candy (highlight)
- **Second Click**: 
  - If adjacent: Attempt swap
  - If creates match: Execute swap, remove matches, drop new candies
  - If no match: Deselect and reselect
  - If not adjacent: Reselect clicked candy

### Match Mechanics
1. **Match Detection**: 3+ horizontal or vertical same-color candies
2. **Removal**: Matched candies disappear
3. **Gravity**: Candies fall down to fill gaps
4. **Refill**: New random candies fall from top
5. **Cascading**: New matches from falling candies score bonus points
6. **Scoring**: 
   - 3-match: 30 points
   - 4-match: 50 points
   - 5-match: 100 points
   - Cascade bonus: +20 points per cascade level

### Stages
1. **CandyCrushPlayingStage**: Handle swaps, matches, and refills

### Rendering (Floor Block Textures)
All rendering is displayed on the top surface of floor blocks:
- **Candy Colors** (as floor block textures):
  - Red candy: #FF0000
  - Orange candy: #FFA500
  - Yellow candy: #FFFF00
  - Green candy: #00FF00
  - Blue candy: #0000FF
  - Purple candy: #800080
- **Selected candy**: White glowing border around floor block
- **Matching animation**: Sparkle particles rising from matched blocks
- **Falling animation**: Smooth transition as candies drop down
- **New candy spawn**: Brief shimmer effect when appearing
- **Score and moves display**: Floating text above grid or on room walls

### Special Features
- **Combo System**: Consecutive matches without player input = combo
- **No Valid Moves**: Auto-shuffle board if no possible matches
- **Animation States**: Brief delays for visual feedback

### Rewards
Based on score vs target:
- Score ≥ target: 3 chests
- Score ≥ 75% target: 2 chests
- Score ≥ 50% target: 1 chest
- Score < 50%: No reward

---

## 6. Simon Says (Game of Light)

### Game Description
Memory pattern matching game where players must repeat increasingly long sequences of colored symbols.

### Win Condition
Successfully repeat 24+ symbols in the pattern (original Game of Light logic).

### Room Layout
```
3x3 floor grid with 8 colored symbols around the edge, question mark in center

FLOOR GRID LAYOUT (Top-down view):
[C] = Chartreuse floor block (top-left)
[W] = White floor block (top)
[Y] = Cyan floor block (top-right)
[Y] = Yellow floor block (right)
[P] = Purple floor block (bottom-right)
[R] = Red floor block (bottom)
[G] = Green floor block (bottom-left)
[O] = Orange floor block (left)
[?] = Game Master Block (center with question mark)

C W Y
O ? Y  <- Player walks on colored floor blocks
G R P

Players walk across the floor and click colored blocks in sequence.
During display phase, blocks light up brightly (glow effect).
During input phase, blocks remain dim until clicked.
Each block is a separate colored floor block that responds to clicks.
```

### Player Interaction
1. **Watch Phase**: Symbols light up in sequence
2. **Repeat Phase**: Player clicks symbols in same order
3. **Correct Input**: Sequence extends by 1 symbol
4. **Wrong Input**: Game over
5. **Timeout**: 5 seconds per input, game over if exceeded

### Stages
1. **SimonSaysSetupStage**: Initialize with 2-symbol sequence
2. **SimonSaysPlayingStage**: Display pattern and handle input
3. **SimonSaysGameEndStage**: Calculate reward based on length

### Pattern Logic
- Start with 2 random symbols
- Add 1 random symbol after each successful round
- Display at 0.5 second intervals
- Each symbol lights up for 0.3 seconds

### Rendering (Floor Block Textures)
All rendering is displayed on the top surface of floor blocks:
- **Symbol colors** (when lit - glowing floor blocks):
  - Chartreuse: #7FFF00 (emits light)
  - White: #FFFFFF (emits light)
  - Cyan: #00FFFF (emits light)
  - Yellow: #FFFF00 (emits light)
  - Purple: #800080 (emits light)
  - Red: #FF0000 (emits light)
  - Green: #00FF00 (emits light)
  - Orange: #FFA500 (emits light)
- **Dimmed state**: Same colors at 50% brightness, no light emission
- **Center block**: Gray floor with "?" symbol texture
- **Sequence counter**: Floating text above grid showing progress (e.g., "8/24")
- **Visual pulse**: Active symbol pulses brighter during display phase
- **Particle effects**: Colored particles rise from lit blocks

### Rewards (Original DungeonPlay Logic)
Based on sequence length achieved:
- 24+ symbols: 5 chests (max reward)
- 18-23 symbols: 4 chests
- 12-17 symbols: 3 chests
- 8-11 symbols: 2 chests
- 4-7 symbols: 1 chest
- 0-3 symbols: No reward

### Difficulty Scaling
- Starts easy (2 symbols)
- Naturally increases with player success
- No artificial speed increase
- Memory is the challenge

---

## Attempt System

All games feature a 3-attempt system:

### Attempt Tracking
1. **First Attempt**: Full game, no penalties
2. **Second Attempt**: Warning message on failure
3. **Third Attempt**: Final warning
4. **Fourth Failure**: Punishment triggered

### Attempt Reset
- Successful completion resets attempts to 0
- Leaving the room maintains attempt count
- Attempts are per-room, not per-player

---

## Punishment System

After exhausting all 3 attempts, punishments activate:

### Punishment Types (Random Selection)
1. **Zombie Spawn**: 5-10 zombies spawn in the room
2. **Explosion**: TNT explosion at Game Master location
3. **Lava Trap**: Lava flows from ceiling

### Punishment Warnings
- Red particle effects on 2nd attempt failure
- Rumbling sound on 3rd attempt failure
- Clear message: "Final attempt remaining!"

---

## Reward System

### Chest Spawning
- Chests spawn in corners of the room
- Number based on performance (1-5 chests)
- Better performance = more chests

### Loot Tables
- **Basic Chest**: Common resources, basic tools
- **Medium Chest**: Rare resources, enchanted items
- **Advanced Chest**: Rare enchanted items, diamonds
- **Master Chest**: Best loot, unique items

### Progressive Difficulty
Each game offers multiple difficulty levels:
- Affects board size, time limits, or complexity
- Higher difficulty = better rewards
- Selectable when entering room (future feature)

---

## Technical Architecture

### Stage Management System
Each game uses stages to separate game logic:

1. **Setup Stage**: Initialize game state, generate puzzles
2. **Playing Stage**: Handle player input, update game state
3. **End Stage**: Calculate rewards, trigger punishments

### State Synchronization
- Server authoritative (prevents cheating)
- Client receives state updates via packets
- Rendering based on stage data

### NBT Serialization
All game states save to NBT for:
- World reload persistence
- Multiplayer synchronization
- Debug/replay features

---

## Future Enhancements

### Planned Features
1. **Difficulty Selection**: UI to choose difficulty before starting
2. **Leaderboards**: Track best scores/times per game
3. **Multiplayer Modes**: Competitive or cooperative gameplay
4. **Custom Puzzles**: Player-created puzzle sharing
5. **Daily Challenges**: Special puzzles with unique rewards
6. **Achievements**: Track milestones across all games

### Balance Considerations
- Monitor completion rates per game
- Adjust difficulty based on player feedback
- Tune reward values for game economy
- Add hints system for struggling players

---

## Comparison to Original DungeonPlay

This is an **expanded and reimagined** version of the original DungeonPlay mod:

### Original Games Kept
- **Minesweeper**: Enhanced with corrected win condition
- **Simon Says (Game of Light)**: Matching original mechanics

### New Games Added
- **Tents and Trees**: Logical puzzle replacement for Chess
- **Lights Out**: Classic toggle puzzle
- **Whack-a-Mole**: Arcade action replacement for Mastermind
- **Candy Crush**: Match-3 puzzle replacement for Connect Four/Sudoku

### Original Games Not Included
- Chess (too complex for dungeon format)
- Mastermind (replaced with Whack-a-Mole)
- Connect Four (replaced with Candy Crush)
- Sudoku (removed for balance - Tetris also removed)
- Tetris (removed for 6-game balance)

### Shared Features
- 3-attempt system
- Punishment on failure
- Chest rewards on success
- Dungeon room generation
- Stage-based architecture

---

## Credits

**Original DungeonPlay Mod**: Time_Conqueror, Socolio, Namikon
**This Version**: Expanded/reimagined implementation for Minecraft 1.20.1

---

*Last Updated: November 2025*

