# Networking System

## Packet Architecture

The DungeonPlay mod uses a sophisticated packet system designed for efficient client-server synchronization in room-based gameplay.

### Core Packet System

#### Packet Hierarchy
```
GamePacket (base interface)
├── ClientGamePacket (client → server)
└── ServerGamePacket (server → client)
```

#### Packet Registration
- **`LGNetwork`**: Central packet registration system
- **`GamePacketRegister`**: Registry for packet types
- **Channel Management**: Dedicated network channels for game traffic

### Packet Types

#### Game State Packets
- **Board Synchronization**: Real-time board state updates
- **Game Events**: Win/lose conditions, stage changes
- **Player Actions**: Input synchronization
- **Effect Triggers**: Particles, sounds, animations

#### Room Management Packets
- **Room Loading**: Room entry/exit synchronization
- **Player Tracking**: Room population updates
- **State Persistence**: Room state restoration

#### UI Update Packets
- **HUD Updates**: Score, timer, progress displays
- **Menu Synchronization**: Game configuration updates
- **Feedback Messages**: Chat notifications and tips

## Synchronization Strategy

### Server Authoritative Design
- **Single Source of Truth**: All game logic executes on server
- **Client Prediction**: Optimistic updates with server correction
- **State-Based Sync**: Full state transmission rather than event streams
- **Room Isolation**: Network traffic scoped to room boundaries

### Efficiency Optimizations

#### Data Compression
- **State Diffing**: Only send changed data
- **Bit Packing**: Efficient boolean and enum encoding
- **Coordinate Compression**: Relative positioning for room-scoped data
- **Type-Specific Encoding**: Optimized serialization per data type

#### Update Batching
- **Tick-Based Updates**: Coalesce multiple changes per tick
- **Priority Queuing**: Critical updates sent immediately
- **Bandwidth Limiting**: Prevent network spam
- **Client Rate Limiting**: Respect client processing limits

## Packet Implementation

### Base Packet Classes

#### GamePacket Interface
```java
interface GamePacket {
    // Base packet contract
}
```

#### ClientGamePacket
```java
interface ClientGamePacket extends GamePacket {
    <STAGE extends Stage> void runOnServer(ServerPlayer sender, LootGame<STAGE> game);
}
```

#### ServerGamePacket
```java
interface ServerGamePacket extends GamePacket {
    <S extends Stage> void runOnClient(LootGame<S> game);
}
```

### Packet Registration System

#### Packet Registry
- **Type Registration**: Unique IDs for each packet type
- **Handler Registration**: Server/client handler assignment
- **Version Compatibility**: Packet format versioning
- **Migration Support**: Handle packet format changes

#### Network Channel Setup
```java
// Channel configuration
SimpleChannel NETWORK_CHANNEL = NetworkRegistry.ChannelBuilder
    .named(new ResourceLocation(MOD_ID, "main"))
    .networkProtocolVersion(() -> "1.0")
    .clientAcceptedVersions("1.0"::equals)
    .serverAcceptedVersions("1.0"::equals)
    .simpleChannel();
```

## Game-Specific Packets

### Minesweeper Packets

#### Board State Packets
- **`SPMSGenBoard`**: Initial board generation and mine placement
- **`SPMSFieldChanged`**: Individual cell reveal/update
- **`SPMSResetFlags`**: Bulk flag state reset

#### Game Event Packets
- **`SPMSSpawnLevelBeatParticles`**: Level completion effects
- **Timer Synchronization**: Game timer updates

### Game of Light Packets

#### Sequence Packets
- **`SPGOLSendDisplayedSymbol`**: Current sequence symbol display
- **`SPGOLSymbolsShown`**: Complete sequence transmission

#### Input Packets
- **`CPGOLSymbolsShown`**: Player sequence input
- **Validation Packets**: Input correctness feedback

#### Visual Effect Packets
- **`SPGOLSpawnStageUpParticles`**: Stage progression effects
- **`SPGOLDrawMark`**: Visual feedback marks

### Room Management Packets

#### Room State Packets
- **`SLoadRoomPacket`**: Room loading and initialization
- **`SLeaveRoomPacket`**: Room exit handling
- **`SSyncGamePacket`**: Game state synchronization

## Packet Flow Examples

### Minesweeper Game Flow

1. **Game Start**:
   - Server: `SPMSGenBoard` → Clients (board setup)
   - Server: Timer synchronization begins

2. **Player Input**:
   - Client: Cell click → Server
   - Server: Process move, validate
   - Server: `SPMSFieldChanged` → All room clients
   - Server: Check win/lose conditions

3. **Game End**:
   - Server: `SPMSSpawnLevelBeatParticles` → Clients
   - Server: Reward distribution
   - Server: Room reset packets

### Game of Light Flow

1. **Sequence Display**:
   - Server: `SPGOLSendDisplayedSymbol` → Client (repeated for sequence)
   - Client: Visual feedback and timing

2. **Player Input Phase**:
   - Client: `CPGOLSymbolsShown` → Server (player sequence)
   - Server: Validate against correct sequence
   - Server: Feedback packets based on accuracy

3. **Stage Progression**:
   - Server: `SPGOLSpawnStageUpParticles` → Client
   - Server: Next sequence generation

## Performance Optimization

### Bandwidth Management

#### Packet Prioritization
- **Critical Packets**: Game state, immediate feedback
- **Background Packets**: Ambient effects, non-essential updates
- **Batchable Packets**: Group similar updates
- **Compression**: Use efficient data representations

#### Network Load Balancing
- **Tick Distribution**: Spread packet sending across ticks
- **Player Distance**: Prioritize nearby players
- **Update Frequency**: Adaptive sending rates
- **Connection Quality**: Adjust based on ping/latency

### Memory Optimization

#### Packet Pooling
- **Object Reuse**: Reuse packet instances
- **Buffer Management**: Efficient byte buffer handling
- **Garbage Collection**: Minimize object creation
- **Cache Management**: Frequently used packet caching

## Error Handling and Reliability

### Packet Loss Recovery
- **Acknowledgment System**: Confirm critical packet receipt
- **Resend Logic**: Automatic retransmission for lost packets
- **State Reconciliation**: Handle desynchronization
- **Timeout Handling**: Graceful degradation on network issues

### Version Compatibility
- **Protocol Versioning**: Handle different client versions
- **Backward Compatibility**: Support older packet formats
- **Migration Paths**: Smooth version transitions
- **Feature Detection**: Client capability detection

## Security Considerations

### Cheat Prevention
- **Server Validation**: All game logic server-side
- **Input Sanitization**: Validate all client inputs
- **Rate Limiting**: Prevent input spam
- **State Verification**: Regular state consistency checks

### Data Integrity
- **Checksum Validation**: Packet integrity verification
- **Encryption**: Secure sensitive data transmission
- **Replay Protection**: Prevent packet replay attacks
- **Authentication**: Verify packet sources

## Debugging and Monitoring

### Network Debugging Tools
- **Packet Logging**: Track all network traffic
- **Latency Monitoring**: Measure packet round-trip times
- **Drop Detection**: Identify lost packets
- **Bandwidth Analysis**: Monitor network usage

### Development Features
- **Packet Inspection**: View packet contents
- **Network Simulation**: Test under poor conditions
- **Replay System**: Record and replay packet streams
- **Performance Profiling**: Network performance analysis

## Future Enhancements

### Advanced Features
- **Delta Synchronization**: Send only changed data
- **Predictive Networking**: Client-side prediction
- **Compression Algorithms**: Advanced data compression
- **Mesh Networking**: Peer-to-peer room communication

### Scalability Improvements
- **Load Balancing**: Distribute network load
- **CDN Integration**: Content delivery optimization
- **Protocol Optimization**: Modern networking protocols
- **Cloud Synchronization**: Cross-server state sync










