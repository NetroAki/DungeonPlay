# Room System

## Room Concept

Rooms are self-contained game environments that provide isolated gameplay experiences within Minecraft's world. Each room represents a dedicated space where a single minigame can be played without interference from the outside world.

### Key Characteristics
- **Physical Boundaries**: Defined collision boxes prevent interaction with outside world
- **Game Containment**: Each room contains exactly one active game instance
- **Player Management**: Tracks which players are currently inside the room
- **State Isolation**: Game state is contained within room boundaries
- **Lifecycle Management**: Rooms handle their own creation, management, and cleanup

## Room Architecture

### Core Interfaces

#### `Room` Interface
Defines the contract for all room implementations:
```java
interface Room {
    RoomCoords getCoords();
    AABB getRoomBox();
    List<Player> getPlayers();
    LootGame<?> getGame();
    RoomProgress getProgress();
    void tick();
    void syncGame();
}
```

#### `ServerRoom` Implementation
Server-side room implementation with full functionality:
- **Game Management**: Creates and manages game instances
- **Player Tracking**: Monitors player entry/exit
- **State Persistence**: Saves room state across world loads
- **Network Coordination**: Handles client synchronization

### Room Components

#### RoomCoords
Coordinate system for room positioning and boundary calculation:
- **World Position**: Absolute coordinates in the world
- **Size Calculation**: Room dimensions and boundaries
- **Block Containment**: Position validation within room bounds
- **Neighbor Detection**: Adjacent room awareness

#### RoomProgress
State machine for room lifecycle:
- **NOT_GENERATED**: Room space allocated but not built
- **GENERATED**: Room structure created, ready for gameplay
- **STARTED**: Game active, players engaged

#### RoomBox (AABB)
Physical collision boundaries:
- **Collision Detection**: Prevents players from leaving/entering improperly
- **Player Queries**: Efficient player finding within room bounds
- **Entity Filtering**: Room-scoped entity management

## Room Generation

### Structure-Based Generation
Rooms are created using Minecraft's structure generation system:
- **Template Pieces**: Pre-defined room layouts
- **Piece Assembly**: Modular room construction
- **Biome Integration**: Appropriate world placement
- **Collision Avoidance**: Prevents overlapping rooms

### Room Layout Components

#### Border System
Physical boundaries around rooms:
- **Wall Blocks**: Solid barriers preventing movement
- **Entry Points**: Controlled access locations
- **Technical Blocks**: Invisible collision blocks
- **Decoration**: Aesthetic boundary elements

#### Puzzle Master Block
Central activation mechanism:
- **Game Trigger**: Initiates random game selection
- **Room Validation**: Ensures room is properly generated
- **Player Verification**: Checks player eligibility
- **Cooldown Management**: Prevents spam activation

#### Game Field
Interactive gameplay area:
- **Block Placement**: Game-specific block arrangements
- **Entity Spawning**: Room-appropriate entity placement
- **Effect Zones**: Particle and sound effect areas
- **Reset Mechanisms**: Cleanup between games

## Room Management

### Player Handling

#### Room Entry
Process for players entering rooms:
1. **Detection**: Player movement into room boundaries
2. **Validation**: Check room state and player eligibility
3. **Transition**: Smooth teleportation and state sync
4. **Registration**: Add player to room's active list

#### Room Exit
Process for players leaving rooms:
1. **Detection**: Player movement outside boundaries
2. **Cleanup**: Remove player from active lists
3. **State Sync**: Update client room state
4. **Game Impact**: Handle interrupted games appropriately

#### Multiplayer Coordination
Managing multiple players in rooms:
- **Player Lists**: Track all players in room
- **Game Participation**: Determine active participants
- **Synchronization**: Ensure all players see same state
- **Fairness**: Prevent cheating or unfair advantages

### Game Lifecycle in Rooms

#### Game Creation
When a player activates a Puzzle Master:
1. **Room Validation**: Ensure room is ready
2. **Game Selection**: Random game from available pool
3. **Game Initialization**: Create game instance
4. **Block Generation**: Place game-specific blocks
5. **State Synchronization**: Send initial state to clients

#### Game Execution
During active gameplay:
- **Tick Management**: Regular game updates
- **Player Input**: Process player interactions
- **State Updates**: Synchronize game progress
- **Event Handling**: Process game events

#### Game Completion
When game ends:
- **Win/Lose Processing**: Handle outcomes
- **Reward Distribution**: Give appropriate rewards
- **Cleanup**: Reset room to playable state
- **Statistics**: Update player/game statistics

## Room Storage and Persistence

### Room Persistence
Saving room state across world loads:
- **Room Registry**: Central room tracking system
- **State Serialization**: Save room progress and configuration
- **Game Preservation**: Maintain active games across sessions
- **Player Session**: Restore player room associations

### Room Discovery
Finding and loading existing rooms:
- **Chunk Scanning**: Locate room structures in loaded chunks
- **State Restoration**: Reconstruct room state from saves
- **Validation**: Ensure room integrity
- **Migration**: Handle room format updates

## Advanced Room Features

### Room Effects
Environmental enhancements:
- **Lighting**: Dynamic lighting for ambiance
- **Particles**: Atmospheric particle effects
- **Audio**: Background music and ambient sounds
- **Weather**: Localized weather effects

### Room Customization
Configurable room properties:
- **Size Options**: Different room dimensions
- **Theme Variations**: Visual style variations
- **Difficulty Scaling**: Room-based difficulty adjustments
- **Content Packs**: Modpack-specific room variants

### Performance Optimization

#### Chunk Loading
Efficient world loading for rooms:
- **Lazy Loading**: Load rooms only when needed
- **Chunk Tickets**: Force-load room chunks
- **Distance Culling**: Unload distant rooms
- **Memory Management**: Clean up unused room data

#### Network Efficiency
Optimized multiplayer synchronization:
- **Room Scoping**: Only sync relevant players
- **State Compression**: Minimize network traffic
- **Update Batching**: Group related updates
- **Client Prediction**: Reduce perceived latency

## Room Integration

### World Generation Integration
How rooms fit into world generation:
- **Biome Selection**: Appropriate generation locations
- **Density Control**: Prevent room overcrowding
- **Structure Spacing**: Maintain exploration balance
- **Integration Rules**: Avoid conflicting with other structures

### Mod Compatibility
Ensuring rooms work with other mods:
- **Block ID Conflicts**: Handle block replacement gracefully
- **Entity Interactions**: Coordinate with other entity systems
- **World Gen Conflicts**: Resolve with other generation mods
- **API Hooks**: Provide integration points for other mods

## Debugging and Development

### Debug Tools
Room debugging capabilities:
- **Boundary Visualization**: Show room collision boxes
- **State Inspection**: Display room status information
- **Player Tracking**: Monitor player room associations
- **Performance Metrics**: Room loading and update statistics

### Development Features
Tools for room development:
- **Room Templates**: Pre-built room configurations
- **Testing Commands**: Administrative room manipulation
- **Validation Tools**: Room integrity checking
- **Generation Preview**: Visual room layout tools










