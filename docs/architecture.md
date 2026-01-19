# DungeonPlay Architecture

## Core Architecture

### 1. Mod Initialization System
The main mod class handles initialization through the modern Forge event system:
- Uses `@Mod` annotation for mod registration
- Implements event listeners for `FMLCommonSetupEvent` and `ServerStartingEvent`
- Initializes the `GameManager` for game registration
- Uses `DeferredRegister` for block/item registration (NeoForged approach)

### 2. Game Framework (`LootGame<T>`)
The core game framework is built around a generic base class that manages:
- **Game Lifecycle**: Initialization, ticking, win/lose conditions
- **Stage System**: Games progress through different stages with specific behaviors
- **Serialization**: Save/load game state using NBT
- **Networking**: Synchronize game state between server and clients
- **Task Scheduling**: Handle delayed actions and effects
- **Callback System**: Win/lose/end game callbacks

### 3. Stage System (`Stage`)
Games are divided into stages that define different phases of gameplay:
- **Event Registration**: Each stage can register custom event handlers
- **Lifecycle Methods**: `preInit()`, `postInit()`, `onStart()`, `onTick()`, `onEnd()`
- **Serialization**: Stages can serialize their state for persistence
- **Client/Server Sync**: Stages handle both logical sides appropriately

## Block Entity System

### Core Block Entities

#### `TileEntityGameMaster`
- **Purpose**: Manages game instances within rooms
- **Responsibilities**:
  - Game lifecycle management
  - Serialization/deserialization
  - Network synchronization
  - Block interaction handling
- **Features**:
  - Generic type support for different game types
  - Task scheduling integration
  - Client/server state synchronization

#### Game-Specific Block Entities
- **MicroverseManipulatorBlockEntity**: Handles game selection and room setup
- **TransferenceCrystalBlockEntity**: Provides visual feedback and ambiance
- **Board Game Blocks**: Handle individual cell interactions

### Block Entity Architecture
- Uses modern `BlockEntity` system (NeoForged)
- Implements `Tickable` interfaces for update logic
- Handles save/load through `saveAdditional()` and `load()` methods
- Manages client synchronization through `getUpdatePacket()`

## Task Scheduling System

### Task Framework
- **`ITask`**: Interface for schedulable tasks
- **`TaskScheduler`**: Manages task execution timing
- **`TEPostponeTaskScheduler`**: Block entity integrated task scheduling

### Task Types
- **Explosion Tasks**: Create visual/sound effects
- **Particle Tasks**: Spawn decorative particles
- **Sound Tasks**: Play audio feedback
- **State Tasks**: Update game state after delays

### Scheduling Features
- **World-aware**: Tasks execute in appropriate world context
- **Serialization**: Tasks persist across world saves
- **Cancellation**: Tasks can be cancelled if conditions change
- **Performance**: Efficient execution without lag

## Event System

### Game Events
- **Custom Event Bus**: Game-specific event handling
- **Stage Events**: Events tied to game stage changes
- **Player Events**: Input and interaction events
- **World Events**: Block placement, entity interactions

### Event Processing
- **Registration**: Events registered by stages and games
- **Propagation**: Events flow through appropriate channels
- **Cancellation**: Events can be cancelled to prevent default behavior
- **Side-aware**: Different handling for client vs server

## Performance Considerations

### Optimization Strategies
- **Room Scoping**: Games isolated to prevent cross-contamination
- **Efficient Networking**: Minimal packet sizes and smart updates
- **Memory Management**: Proper cleanup of unused resources
- **Tick Management**: Efficient update loops and scheduling

### Scalability Features
- **Multi-room Support**: Multiple simultaneous games
- **Player Load Balancing**: Distribute processing across ticks
- **Chunk Loading**: Smart chunk loading for room generation
- **Entity Limits**: Prevent excessive entity spawning

## Integration Points

### Minecraft Integration
- **Block System**: Full integration with Minecraft's block system
- **Entity System**: Proper entity handling and interactions
- **World Generation**: Native structure generation integration
- **Networking**: Forge networking system compliance

### Mod Compatibility
- **TimeCore Integration**: Advanced animation and utility features
- **Kotlin Compatibility**: Mixed Java/Kotlin codebase
- **NeoForged Ready**: Modern mod loader compatibility
- **Multi-version Support**: Designed for version portability










