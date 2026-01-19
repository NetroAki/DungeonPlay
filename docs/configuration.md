# Configuration System

## Configuration Architecture

### Hierarchical Configuration System
DungeonPlay uses a comprehensive configuration system with multiple layers:

- **Global Configuration**: Core mod settings
- **Game-Specific Configs**: Individual game parameters
- **Reward Systems**: Loot table and reward configurations
- **World Generation**: Room placement and generation settings

### Configuration Types

#### Runtime Configuration
- **Live Updates**: Changes apply without restart
- **Validation**: Input validation and bounds checking
- **Documentation**: Inline comments and descriptions
- **Migration**: Automatic config version handling

#### Game-Specific Settings
- **Difficulty Scaling**: Adjustable challenge levels
- **Time Limits**: Configurable timeouts and delays
- **Reward Multipliers**: Adjustable reward rates
- **Feature Toggles**: Enable/disable specific mechanics

## Core Configuration Files

### General Configuration (`ConfigGeneral`)
Global mod settings affecting all systems:

```properties
# World Generation
roomSpacing=1000
maxRoomsPerChunk=1
generationWeight=10

# Gameplay
defaultGameTimeout=300
allowSpectatorMode=true
enableDebugLogging=false

# Performance
maxConcurrentGames=5
tickRateLimit=20
networkUpdateRate=10
```

### Game Configurations

#### Minesweeper Config (`ConfigMS`)
Minesweeper-specific settings:

```properties
# Board Sizes
beginnerWidth=9
beginnerHeight=9
beginnerMines=10

intermediateWidth=16
intermediateHeight=16
intermediateMines=40

expertWidth=30
expertHeight=16
expertMines=99

# Timing
revealDelay=100
explosionDelay=500
levelTransitionTime=2000

# Rewards
baseReward=50
difficultyMultiplier=1.5
speedBonusMultiplier=0.1
```

#### Game of Light Config (`ConfigGOL`)
Memory game settings:

```properties
# Sequence Settings
minSequenceLength=1
maxSequenceLength=10
sequenceIncrement=1

# Timing
symbolDisplayTime=800
inputTimeout=5000
stageTransitionDelay=1500

# Visual
symbolHighlightDuration=300
feedbackDuration=1000

# Rewards
correctSymbolReward=25
sequenceCompleteBonus=100
speedBonusMultiplier=0.05
```

### Reward Configuration (`ConfigRewards`)
Comprehensive reward system:

```properties
# Base Rewards
gameCompletionReward=100
timeBonusMultiplier=0.1
difficultyBonusMultiplier=0.5

# Loot Tables
enableLootTables=true
lootTableQuality=1.0

# Experience
experienceReward=50
experienceScaling=true

# Special Rewards
enableRareRewards=true
rareRewardChance=0.05
```

## Advanced Configuration Features

### Staged Reward System

#### Reward Progression
Rewards that scale based on player progress:

```properties
# Early Game Rewards
stage1_completionReward=25
stage1_timeBonus=5
stage1_difficultyBonus=10

# Mid Game Rewards
stage2_completionReward=50
stage2_timeBonus=10
stage2_difficultyBonus=25

# Late Game Rewards
stage3_completionReward=100
stage3_timeBonus=20
stage3_difficultyBonus=50
```

#### Unlock System
Rewards tied to achievements:

```properties
# Achievement Rewards
firstWinReward=25
speedDemonReward=50
mineSweeperMasterReward=100

# Unlock Requirements
unlockAdvancedGames=5
unlockExpertMode=10
unlockCustomBoards=25
```

### Dynamic Configuration

#### Runtime Adjustments
Configuration that can change during gameplay:

```properties
# Adaptive Difficulty
enableAdaptiveDifficulty=true
difficultyAdjustmentRate=0.1
maxDifficultyBoost=2.0

# Player Scaling
scaleRewardsByPlayerCount=true
multiplayerBonusMultiplier=0.25
```

#### World-Specific Settings
Configuration that adapts to world conditions:

```properties
# Biome Modifiers
forest_roomDensity=1.2
mountain_roomDensity=0.8
cave_roomDensity=1.5

# Difficulty Scaling
hardcoreMode_multiplier=1.5
peacefulMode_multiplier=0.7
```

## Configuration Management

### Config File Structure
```
config/
├── dungeonplay/
│   ├── general.toml
│   ├── minesweeper.toml
│   ├── gol.toml
│   ├── rewards.toml
│   └── staged_rewards.toml
```

### Config Loading Process
1. **File Discovery**: Locate configuration files
2. **Version Check**: Validate config format versions
3. **Migration**: Update outdated configurations
4. **Validation**: Check configuration values
5. **Application**: Apply settings to game systems

### Config Validation
- **Type Checking**: Ensure correct data types
- **Range Validation**: Check value bounds
- **Dependency Checking**: Validate interrelated settings
- **Sanity Checks**: Prevent impossible configurations

## Reward System Architecture

### Loot Table Integration
Standard Minecraft loot table system integration:

```json
{
  "type": "dungeonplay:game_completion",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "item",
          "name": "minecraft:diamond",
          "weight": 10
        }
      ]
    }
  ]
}
```

### Reward Calculation Engine
Complex reward computation system:

- **Base Rewards**: Fixed amounts per game type
- **Performance Bonuses**: Time, accuracy, difficulty modifiers
- **Streak Multipliers**: Consecutive win bonuses
- **Luck Factors**: Random chance elements
- **Scaling Factors**: Player level and progress adjustments

### Reward Distribution
Multiple reward delivery methods:

- **Inventory**: Direct item placement
- **Experience**: XP orb spawning
- **Effects**: Potion effects and status changes
- **Commands**: Custom command execution
- **Titles**: Achievement notifications

## Performance Configuration

### Tick Rate Management
Control update frequencies:

```properties
# Update Rates
gameTickRate=20
roomTickRate=10
networkSyncRate=5

# Performance Limits
maxActiveRooms=10
maxPlayersPerRoom=4
maxConcurrentEffects=50
```

### Memory Optimization
Resource usage controls:

```properties
# Caching
enableTemplateCaching=true
enableRoomStateCaching=true
maxCachedRooms=25

# Cleanup
roomCleanupDelay=300
effectCleanupDelay=60
networkBufferSize=1024
```

## Debug Configuration

### Logging Controls
Comprehensive logging system:

```properties
# Log Levels
enableGameLogging=true
enableNetworkLogging=false
enablePerformanceLogging=true

# Debug Features
showRoomBoundaries=false
enablePacketInspection=false
logRoomGeneration=true
```

### Development Tools
Tools for mod development:

```properties
# Testing
enableTestMode=false
skipGenerationCooldown=true
forceRoomGeneration=false

# Debugging
showDebugOverlays=false
enableProfiling=true
logMemoryUsage=true
```

## Configuration API

### Programmatic Configuration
Code-based configuration access:

```java
// Get configuration values
int gameTimeout = LGConfigs.GENERAL.getDefaultGameTimeout();
boolean debugMode = LGConfigs.GENERAL.isEnableDebugLogging();

// Modify settings
LGConfigs.MINESWEEPER.setBeginnerMines(15);
LGConfigs.REWARDS.setBaseReward(75);
```

### Configuration Events
Forge event system integration:

```java
@SubscribeEvent
public void onConfigReload(ModConfigEvent.Reloading event) {
    if (event.getConfig().getModId().equals(DungeonPlay.MOD_ID)) {
        // Handle configuration reload
        updateGameSettings();
        refreshRewardTables();
    }
}
```

## Migration and Compatibility

### Version Migration
Handle configuration format changes:

```java
public void migrateConfig(ForgeConfigSpec.Builder builder, String oldVersion) {
    if (compareVersions(oldVersion, "1.0.0") < 0) {
        // Migrate from pre-1.0.0 format
        migrateLegacySettings(builder);
    }
}
```

### Backward Compatibility
Support older configuration formats:

- **Automatic Migration**: Convert old configs to new format
- **Graceful Degradation**: Use defaults for missing settings
- **Version Detection**: Identify config file versions
- **Migration Logging**: Track configuration updates

## Advanced Features

### Conditional Configuration
Settings that depend on other factors:

```properties
# Conditional Settings
enableHardMode=playerLevel > 10
spawnRareMobs=difficulty == "hard"
unlockBossRooms=completedGames > 50
```

### Profile-Based Configuration
Different settings for different play styles:

```properties
# Casual Profile
casual_timeLimit=600
casual_difficultyMultiplier=0.8

# Competitive Profile
competitive_timeLimit=180
competitive_difficultyMultiplier=1.5
```

## Quality Assurance

### Configuration Testing
Automated testing of configuration systems:

- **Unit Tests**: Individual setting validation
- **Integration Tests**: Full configuration loading
- **Performance Tests**: Configuration loading speed
- **Compatibility Tests**: Multi-version support

### User Experience
Configuration user interface considerations:

- **Tooltips**: Helpful descriptions for all settings
- **Validation Messages**: Clear error messages
- **Preview Systems**: Show configuration effects
- **Reset Options**: Restore defaults easily










