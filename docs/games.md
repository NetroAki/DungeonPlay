# Minigame System

## Game Framework

### Game Registration
Games are registered through a factory pattern:
- **`ILootGameFactory`**: Interface for game creation factories
- **`GameManager`**: Central registry for all available games
- Random game selection when players interact with puzzle masters

### Game Lifecycle
All games follow a consistent lifecycle:
1. **Creation**: Factory creates game instance in room
2. **Initialization**: Game sets up initial state and stages
3. **Execution**: Game runs through stages until completion
4. **Termination**: Win/lose condition met, cleanup performed

### Stage Management
Games use a stage-based progression system:
- **Stage Registration**: Games define available stages
- **Stage Transitions**: Controlled movement between stages
- **Stage Persistence**: Current stage saved with game state
- **Stage Synchronization**: Client receives stage updates

## Available Games

### Minesweeper (`GameMineSweeper`)

#### Overview
- **Type**: Board-based puzzle game
- **Difficulty**: Progressive levels
- **Win Condition**: Reveal all non-mine cells
- **Lose Condition**: Detonate a mine

#### Gameplay Mechanics
- **Board Generation**: Random mine placement with difficulty scaling
- **Cell States**:
  - Hidden: Initial state
  - Revealed: Shows mine count or mine
  - Flagged: Player-marked potential mines
  - Questioned: Alternative flag state
- **Interaction**:
  - Left-click: Reveal cell
  - Right-click: Cycle flag states
  - Chain reveal: Auto-reveal adjacent safe cells

#### Progression System
- **Level Scaling**: Increasing board sizes and mine counts
- **Difficulty Tiers**: Multiple difficulty levels unlock progressively
- **Performance Tracking**: Completion time and accuracy metrics
- **Reward Scaling**: Better rewards for higher difficulties

#### Technical Features
- **Board Representation**: Efficient 2D grid data structure
- **Mine Calculation**: Adjacent mine counting algorithms
- **State Synchronization**: Real-time board state updates to clients
- **Sound Effects**: Audio feedback for actions and game events
- **Particle Effects**: Visual feedback for game progression

### Game of Light (`GameOfLight`)

#### Overview
- **Type**: Memory-based pattern recognition game
- **Difficulty**: Sequence length progression
- **Win Condition**: Correctly repeat displayed sequence
- **Lose Condition**: Incorrect sequence entry

#### Gameplay Mechanics
- **Sequence Display**: System shows progressively longer light patterns
- **Input Phase**: Player must repeat the exact sequence
- **Timing**: Time-limited input windows
- **Stages**:
  - **ShowSequence**: Display pattern to player
  - **WaitingForSequence**: Accept player input
  - **Validation**: Check input accuracy

#### Progression System
- **Sequence Length**: Starts at 1, increases with successful rounds
- **Speed Scaling**: Faster display/input timing at higher levels
- **Difficulty Modes**: Different pattern complexities
- **Combo System**: Bonus points for consecutive successes

#### Technical Features
- **Sequence Generation**: Random pattern creation algorithms
- **Input Validation**: Real-time sequence checking
- **Timing Systems**: Precise timing for display and input phases
- **Visual Feedback**: Light animations and particle effects
- **Audio Cues**: Sound effects for sequence display and feedback

### Board Game Framework (`BoardLootGame`)

#### Overview
Base class for grid-based games providing common functionality:
- **Grid Management**: 2D coordinate system handling
- **Cell State Tracking**: Individual cell state management
- **Player Input**: Mouse and keyboard interaction handling
- **Visual Rendering**: Board display and updates

#### Core Features
- **Coordinate System**: Row/column based positioning
- **Cell Registry**: Cell type registration and management
- **Input Processing**: Click detection and processing
- **State Persistence**: Board state serialization
- **Client Synchronization**: Efficient board state updates

#### Extensibility
- **Cell Types**: Custom cell implementations
- **Game Rules**: Configurable win/lose conditions
- **Visual Themes**: Customizable board appearances
- **Input Modes**: Alternative input methods

## Game Creation Process

### 1. Game Factory Implementation
```java
public class MyGameFactory implements ILootGameFactory {
    @Override
    public void genOnPuzzleMasterClick(Level level, BlockPos puzzleMasterPos,
                                      BlockPos bottomPos, BlockPos topPos) {
        // Create room boundaries
        // Generate game blocks
        // Initialize game instance
    }
}
```

### 2. Game Class Implementation
```java
public class MyGame extends LootGame<MyStage> {
    @Override
    protected BlockPos getCentralRoomPos() {
        // Return room center for broadcasts
    }

    @Override
    protected void setupInitialStage() {
        // Set starting game stage
    }
}
```

### 3. Stage Implementation
```java
public class MyStage extends Stage {
    @Override
    public void onStart(boolean clientSide) {
        // Stage initialization
    }

    @Override
    protected void onTick() {
        // Stage update logic
    }

    @Override
    public String getID() {
        return "my_stage";
    }
}
```

### 4. Registration
```java
gameManager.registerGame(MyGame.class, new MyGameFactory());
```

## Game Configuration

### Difficulty Scaling
- **Board Size**: Adjustable grid dimensions
- **Time Limits**: Configurable timeouts
- **Complexity**: Adjustable difficulty parameters
- **Rewards**: Scaling reward systems

### Balance Systems
- **Progression Gates**: Difficulty unlocks
- **Time Bonuses**: Speed-based rewards
- **Accuracy Bonuses**: Perfect play rewards
- **Combo Multipliers**: Consecutive success bonuses

## Networking Architecture

### Game State Synchronization
- **Server Authoritative**: All logic runs on server
- **State-Based Updates**: Full state sync rather than event streams
- **Room-Scoped**: Updates target players in specific rooms
- **Efficient Compression**: Minimal data transmission

### Packet Types
- **Board Updates**: Cell state changes
- **Game Events**: Win/lose notifications
- **Stage Transitions**: Phase change notifications
- **Player Actions**: Input synchronization










