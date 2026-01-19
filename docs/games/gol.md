# Game of Light Documentation

## Overview
Game of Light is a memory-based pattern recognition game where players must observe and repeat increasingly complex sequences of light patterns. The game tests memory capacity and pattern recognition skills through progressive difficulty scaling.

## Gameplay Mechanics

### Core Concept
- **Sequence Display**: System shows a series of light activations
- **Memory Challenge**: Player must remember and repeat the exact sequence
- **Progressive Difficulty**: Sequences grow longer with each successful round
- **Timing Pressure**: Limited time for sequence reproduction

### Game Structure

#### Sequence Generation
- **Symbol Set**: 8 different colored/symbolic elements
- **Random Ordering**: Unpredictable sequence patterns
- **Length Progression**: Starts at 1, increases by 1 each round
- **Maximum Length**: Configurable upper limit (default: 10)

#### Display Phase
- **Symbol Highlighting**: Individual elements light up in sequence
- **Timing Control**: Fixed display duration per symbol
- **Visual Feedback**: Clear, distinct visual cues
- **Audio Cues**: Optional sound effects for each symbol

#### Input Phase
- **Player Reproduction**: Click symbols in correct order
- **Time Limit**: Pressure to complete sequence quickly
- **Error Tolerance**: Strict sequence accuracy required
- **Input Validation**: Real-time correctness checking

## Technical Implementation

### Stage System Architecture

#### GameOfLight Class
Main game controller implementing:
- **Sequence Management**: Generate and track light sequences
- **Stage Coordination**: Manage display and input phases
- **Win/Lose Logic**: Determine game outcomes
- **Scoring System**: Calculate performance metrics

#### Stage Classes

##### StageUnderExpanding
- **Purpose**: Smooth board expansion animation
- **Duration**: Configurable expansion time
- **Visual Effect**: Board grows from center outward
- **Transition**: Leads to waiting state

##### StageWaitingStart
- **Purpose**: Brief pause before sequence display
- **Duration**: Short delay for player preparation
- **State**: Ready for sequence initiation
- **Transition**: Triggers first sequence display

##### StageShowSequence
- **Purpose**: Display light sequence to player
- **Mechanics**:
  - Iterates through sequence array
  - Highlights each symbol temporarily
  - Progresses through sequence steps
  - Handles sequence completion

##### StageWaitingForSequence
- **Purpose**: Accept player input
- **Mechanics**:
  - Tracks player click sequence
  - Validates input against correct sequence
  - Monitors time limits
  - Determines success/failure

### Sequence Management

#### Data Structures
```java
public class GameOfLight {
    private List<Integer> sequence = new ArrayList<>();
    private List<Integer> userSequence = new ArrayList<>();
    private int currentRound = 1;
    private int currentSymbol = 0;
}
```

#### Sequence Generation
```java
private void generateNextSequence() {
    sequence.clear();
    for (int i = 0; i < currentRound; i++) {
        int symbol = random.nextInt(8); // 8 possible symbols
        sequence.add(symbol);
    }
}
```

## Visual and Audio Systems

### Symbol Representation

#### Visual Design
- **8 Distinct Symbols**: Colored geometric shapes
- **Highlight States**: Normal, highlighted, and pressed states
- **Color Coding**: Intuitive color associations
- **Size Scaling**: Appropriate visual prominence

#### Animation System
- **Highlight Duration**: Configurable symbol display time
- **Transition Effects**: Smooth state changes
- **Pulse Effects**: Attention-grabbing animations
- **Feedback Animations**: Success/failure indicators

### Audio Integration

#### Sound Effects
- **Symbol Sounds**: Unique audio cue per symbol
- **Sequence Audio**: Optional sequence playback
- **Feedback Sounds**: Correct/incorrect action sounds
- **Victory Music**: Triumphant completion audio

#### Audio Configuration
```properties
# Audio Settings
enableSymbolSounds=true
enableSequenceAudio=false
enableBackgroundMusic=true
masterVolume=0.8
```

## Progression and Difficulty

### Round Progression
- **Starting Length**: 1 symbol sequence
- **Increment Rate**: +1 symbol per successful round
- **Maximum Length**: Configurable upper bound
- **Reset Conditions**: Game over resets to round 1

### Timing Mechanics

#### Display Phase Timing
- **Symbol Duration**: Fixed time per symbol display
- **Inter-Symbol Delay**: Brief pause between symbols
- **Sequence Speed**: Consistent pacing for fairness

#### Input Phase Timing
- **Time Limit**: Total time allowed for sequence reproduction
- **Grace Period**: Brief allowance for final inputs
- **Timeout Handling**: Automatic failure on time expiration

### Difficulty Scaling

#### Visual Complexity
- **Sequence Length**: Primary difficulty factor
- **Symbol Similarity**: Potential confusion between symbols
- **Display Speed**: Faster sequences for advanced players

#### Cognitive Load
- **Memory Capacity**: Increasing sequence retention requirements
- **Pattern Recognition**: More complex symbol relationships
- **Timing Pressure**: Reduced input time windows

## Networking Architecture

### Packet System

#### Sequence Transmission
- **`SPGOLSendDisplayedSymbol`**: Individual symbol display notifications
- **Sequence State**: Current symbol and position tracking
- **Timing Synchronization**: Coordinated display across clients

#### Input Handling
- **`CPGOLSymbolsShown`**: Player sequence input transmission
- **Validation Requests**: Server-side sequence checking
- **Result Broadcasting**: Success/failure notifications

#### Visual Effects
- **`SPGOLSpawnStageUpParticles`**: Round progression effects
- **`SPGOLDrawMark`**: Visual feedback markers
- **State Synchronization**: Game state updates

### Synchronization Challenges

#### Timing Coordination
- **Server Authority**: Sequence generation and validation
- **Client Prediction**: Optimistic display updates
- **Latency Compensation**: Handling network delays
- **State Reconciliation**: Resolving timing discrepancies

#### Multiplayer Considerations
- **Shared Sequences**: All players see same patterns
- **Individual Timing**: Personal input windows
- **Fairness Systems**: Equal opportunity mechanics
- **Spectator Mode**: Watch other players' attempts

## Configuration System

### Game Parameters
```properties
# Sequence Settings
minSequenceLength=1
maxSequenceLength=10
sequenceIncrement=1

# Timing Configuration
symbolDisplayTime=800
inputTimeout=5000
stageTransitionDelay=1500

# Visual Settings
symbolHighlightDuration=300
feedbackDuration=1000
boardExpansionTime=2000
```

### Difficulty Options
```properties
# Progression Settings
enableAdaptiveDifficulty=false
speedIncreaseRate=0.95
timeReductionRate=0.9

# Accessibility
enableColorblindMode=false
enableSoundCues=true
enableVibrationFeedback=false
```

### Reward Structure
```properties
# Scoring System
correctSymbolReward=25
sequenceCompleteBonus=100
speedBonusMultiplier=0.05

# Achievement Rewards
firstSequenceReward=50
longSequenceReward=200
perfectMemoryReward=500
```

## Performance Optimization

### Memory Management
- **Sequence Storage**: Efficient list-based storage
- **Object Reuse**: Reusable symbol and effect objects
- **Cleanup Systems**: Proper resource disposal

### Rendering Optimization
- **Selective Updates**: Only update active symbols
- **Batched Rendering**: Group similar visual operations
- **LOD System**: Reduced detail for distant elements

### Network Efficiency
- **Compressed Sequences**: Efficient symbol transmission
- **State Diffing**: Minimal update packets
- **Prediction Systems**: Reduce perceived latency

## Extension Points

### Custom Symbol Sets
```java
public class CustomSymbolSet {
    public List<GameSymbol> getSymbols() {
        // Return custom symbol definitions
        // Alternative visual themes
        // Themed symbol collections
    }
}
```

### Advanced Game Modes
```java
public class AdvancedGameOfLight extends GameOfLight {
    @Override
    protected void generateNextSequence() {
        // Custom sequence generation
        // Pattern-based sequences
        // Mathematical progressions
    }
}
```

### Mod Integration
```java
public class GameOfLightIntegration {
    public void onSequenceCompleted(Player player, int sequenceLength, long timeTaken) {
        // Custom reward systems
        // Achievement triggers
        // Statistics tracking
    }
}
```

## Advanced Features

### Statistics and Analytics

#### Performance Tracking
- **Best Sequences**: Longest completed sequences
- **Average Times**: Mean completion times per length
- **Success Rates**: Accuracy percentages
- **Improvement Tracking**: Progress over time

#### Achievement System
- **Sequence Milestones**: Length-based achievements
- **Speed Records**: Fastest completion times
- **Consistency Awards**: Consecutive success streaks
- **Mastery Levels**: Overall skill progression

### Accessibility Features

#### Visual Accessibility
- **High Contrast**: Improved visibility options
- **Colorblind Support**: Alternative color schemes
- **Size Options**: Adjustable symbol sizes
- **Animation Controls**: Customizable animation speeds

#### Input Accessibility
- **Extended Time**: Longer input windows
- **Repeat Sequences**: Allow sequence replay
- **Hint System**: Progressive assistance
- **Alternative Input**: Keyboard or other input methods

## Troubleshooting

### Common Issues

#### Sequence Display Problems
- **Timing Issues**: Ensure consistent symbol display times
- **Visual Clarity**: Verify symbol distinctiveness
- **Network Sync**: Check client-server timing alignment

#### Input Validation Issues
- **Sequence Matching**: Accurate input sequence comparison
- **Timing Windows**: Appropriate input time limits
- **Error Handling**: Clear feedback for mistakes

#### Performance Problems
- **Memory Usage**: Efficient sequence storage
- **Rendering Lag**: Optimize visual effects
- **Network Latency**: Minimize synchronization delays

## Future Enhancements

### Planned Features
- **Co-op Mode**: Multiplayer sequence challenges
- **Custom Sequences**: Player-designed patterns
- **Rhythm Integration**: Music-based timing challenges
- **3D Sequences**: Spatial pattern recognition

### Technical Improvements
- **AI Opponents**: Computer-generated sequences
- **Cloud Saving**: Cross-session progress tracking
- **Mobile Support**: Touch-optimized interfaces
- **VR Integration**: Immersive 3D experiences










