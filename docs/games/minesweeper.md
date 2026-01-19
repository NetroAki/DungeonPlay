# Minesweeper Game Documentation

## Overview
Minesweeper is a classic board-based puzzle game implemented as a DungeonPlay minigame. Players must reveal cells on a grid while avoiding hidden mines, using logic to deduce mine locations based on numbered clues.

## Gameplay Mechanics

### Board Structure
- **Grid System**: Rectangular grid of cells
- **Cell States**:
  - **Hidden**: Initial unrevealed state
  - **Revealed**: Shows mine count (0-8) or mine
  - **Flagged**: Player-marked potential mine
  - **Questioned**: Alternative flag state

### Core Mechanics

#### Cell Revelation
- **Left Click**: Reveals cell content
- **Chain Reaction**: Automatically reveals adjacent safe cells when clicking on empty (0) cells
- **Game Over**: Clicking on a mine ends the game
- **Win Condition**: Revealing all non-mine cells

#### Mine Marking
- **Right Click**: Cycles through flag states
- **Flag Protection**: Flagged cells cannot be accidentally revealed
- **Mine Counter**: Tracks remaining unflagged mines

#### Number System
- **Adjacent Counting**: Each revealed cell shows count of adjacent mines
- **Logic Deduction**: Players use numbers to deduce mine locations
- **Safe Zones**: Zero-count cells guarantee no adjacent mines

## Progression System

### Difficulty Levels

#### Beginner
- **Board Size**: 9×9 grid
- **Mine Count**: 10 mines
- **Mine Density**: ~12.3%

#### Intermediate
- **Board Size**: 16×16 grid
- **Mine Count**: 40 mines
- **Mine Density**: ~15.6%

#### Expert
- **Board Size**: 30×16 grid
- **Mine Count**: 99 mines
- **Mine Density**: ~20.6%

### Level Advancement
- **Automatic Progression**: Completing levels unlocks harder difficulties
- **Performance Tracking**: Best times and completion rates
- **Achievement System**: Rewards for consistent performance

## Technical Implementation

### Board Representation
```java
public class MSBoard {
    private final MSCell[][] cells;
    private final int width;
    private final int height;
    private int mineCount;
    private int flagCount;
    private boolean generated;
}
```

### Cell Structure
```java
public class MSCell {
    private CellState state;
    private int adjacentMines;
    private boolean hasMine;
    private boolean revealed;
    private boolean flagged;
}
```

### Generation Algorithm

#### Mine Placement
1. **Random Distribution**: Mines placed randomly across board
2. **First Click Safety**: Ensure first clicked cell has no adjacent mines
3. **Density Control**: Maintain appropriate mine ratios per difficulty

#### Adjacent Calculation
```java
private void calculateAdjacentMines() {
    for (int x = 0; x < width; x++) {
        for (int y = 0; y < height; y++) {
            if (!cells[x][y].hasMine) {
                int count = countAdjacentMines(x, y);
                cells[x][y].adjacentMines = count;
            }
        }
    }
}
```

### Game Flow

#### Initialization
1. **Board Creation**: Generate empty grid
2. **Player Interaction**: Wait for first click
3. **Mine Placement**: Place mines avoiding first click area
4. **Number Calculation**: Compute adjacent mine counts

#### Active Gameplay
1. **Input Processing**: Handle left/right clicks
2. **State Updates**: Reveal cells, place/remove flags
3. **Win/Lose Checking**: Monitor completion conditions
4. **Visual Updates**: Update board display and UI

#### Game End
1. **Result Determination**: Win or lose state
2. **Board Revelation**: Show all mine locations
3. **Statistics Update**: Record performance metrics
4. **Reward Distribution**: Grant appropriate rewards

## Networking Architecture

### Packet Types

#### Board Synchronization
- **`SPMSGenBoard`**: Initial board setup and mine placement
- **`SPMSFieldChanged`**: Individual cell reveal notifications
- **`SPMSResetFlags`**: Bulk flag state synchronization

#### Game Events
- **`SPMSSpawnLevelBeatParticles`**: Level completion effects
- **Timer Updates**: Game progress synchronization

### Client-Server Communication

#### Server-Side Logic
- **Game State Authority**: All game logic runs on server
- **Input Validation**: Verify all player actions
- **State Broadcasting**: Send updates to all room players

#### Client-Side Prediction
- **Optimistic Updates**: Immediate visual feedback
- **Server Correction**: Handle discrepancies
- **Latency Compensation**: Smooth gameplay despite network delay

## Visual and Audio Systems

### Visual Feedback

#### Cell Rendering
- **State-Based Colors**: Different colors for each cell state
- **Number Display**: Clear, readable mine count numbers
- **Animation Effects**: Smooth transitions between states
- **Particle Effects**: Celebration effects for wins

#### UI Elements
- **Mine Counter**: Real-time mine tracking
- **Timer Display**: Game duration tracking
- **Level Indicator**: Current difficulty display
- **Progress Bar**: Completion percentage

### Audio System

#### Sound Effects
- **Cell Reveal**: Satisfying click for safe cells
- **Mine Detonation**: Dramatic explosion sound
- **Flag Placement**: Distinct flag toggle sound
- **Victory Fanfare**: Triumphant completion music

#### Spatial Audio
- **Position-Based**: Sounds originate from board location
- **Volume Scaling**: Appropriate sound levels
- **Effect Layering**: Multiple simultaneous sounds

## Configuration Options

### Board Parameters
```properties
# Size Settings
beginnerWidth=9
beginnerHeight=9
intermediateWidth=16
intermediateHeight=16
expertWidth=30
expertHeight=16

# Difficulty Settings
beginnerMines=10
intermediateMines=40
expertMines=99
```

### Timing Configuration
```properties
# Animation Delays
revealDelay=100
explosionDelay=500
levelTransitionTime=2000

# Game Limits
maxGameTime=1800
firstClickTimeout=30
```

### Reward System
```properties
# Base Rewards
completionReward=100
timeBonusMultiplier=0.1
difficultyBonusMultiplier=0.5

# Achievement Bonuses
firstWinReward=25
speedDemonReward=50
perfectGameReward=200
```

## Performance Optimizations

### Memory Management
- **Object Pooling**: Reuse cell and board objects
- **Lazy Initialization**: Generate board elements on demand
- **Garbage Collection**: Minimize GC pressure during gameplay

### Update Efficiency
- **Selective Rendering**: Only update changed cells
- **Batched Updates**: Group network updates
- **Tick Optimization**: Efficient game loop processing

### Scalability
- **Board Size Limits**: Prevent excessive resource usage
- **Player Limits**: Manage concurrent players per game
- **Cleanup Systems**: Proper resource disposal

## Extension Points

### Custom Board Generators
```java
public class CustomBoardGenerator {
    public MSBoard generateBoard(int width, int height, int mineCount) {
        // Custom mine placement logic
        // Pattern-based generation
        // Themed board layouts
    }
}
```

### Mod Integration
```java
public class MinesweeperIntegration {
    public void onGameWin(Player player, MSBoard board, long timeTaken) {
        // Custom reward logic
        // Achievement triggers
        // Statistics tracking
    }
}
```

## Advanced Features

### Statistics Tracking
- **Win Rate**: Success percentage across games
- **Average Time**: Mean completion time per difficulty
- **Best Times**: Personal records for each level
- **Streak Tracking**: Consecutive win counters

### Difficulty Modes
- **Adaptive Difficulty**: Dynamic mine placement based on player skill
- **Custom Boards**: Player-defined board configurations
- **Time Attack**: Speed-focused challenge modes
- **Puzzle Mode**: Pre-designed challenging layouts

## Troubleshooting

### Common Issues

#### Board Generation Problems
- **Mine Density**: Ensure appropriate mine-to-cell ratios
- **First Click Safety**: Verify safe starting area
- **Edge Case Handling**: Proper boundary validation

#### Network Synchronization
- **State Consistency**: Ensure client-server state matching
- **Input Lag**: Optimize for network latency
- **Reconnection Handling**: Graceful handling of disconnections

#### Performance Issues
- **Large Boards**: Memory usage for big grids
- **Particle Effects**: Performance impact of celebrations
- **Sound Overlap**: Managing multiple audio cues

## Future Enhancements

### Planned Features
- **Multiplayer Minesweeper**: Co-op mine clearing
- **Custom Mine Types**: Different mine behaviors
- **Power-ups**: Special abilities and tools
- **Campaign Mode**: Story-driven mine clearing

### Mod Compatibility
- **Resource Pack Support**: Custom textures and sounds
- **Addon Framework**: Third-party board generators
- **API Extensions**: Public modification APIs










