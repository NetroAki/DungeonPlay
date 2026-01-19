# Public API Documentation

## Overview
DungeonPlay provides a comprehensive API for creating custom minigames and extending mod functionality. The API is designed to be extensible while maintaining compatibility with the core room-based gameplay system.

## Core API Classes

### LootGame<T extends Stage>
Base class for all minigames providing:
- **Lifecycle Management**: Game initialization, updates, and cleanup
- **Stage System**: Progressive game phases with different behaviors
- **Serialization**: Save/load game state across sessions
- **Networking**: Client-server synchronization
- **Event Handling**: Custom event registration and processing

### Stage
Base class for game stages defining:
- **Phase Behavior**: Specific game logic for each stage
- **Event Handling**: Stage-specific event responses
- **Timing**: Update loops and time management
- **Transitions**: Movement between game stages

### ILootGameFactory
Interface for game creation factories:
- **Game Instantiation**: Create game instances in rooms
- **Room Preparation**: Set up room environment for gameplay
- **Resource Management**: Handle game-specific assets

## Game Creation Tutorial

### 1. Create Game Factory
```java
public class MyGameFactory implements ILootGameFactory {
    @Override
    public void genOnPuzzleMasterClick(Level level, BlockPos puzzleMasterPos,
                                      BlockPos bottomPos, BlockPos topPos) {
        // Generate room structure
        // Place game blocks
        // Initialize game state
        MyGame game = new MyGame();
        // Set up game in room
    }
}
```

### 2. Create Game Class
```java
public class MyGame extends LootGame<MyGameStage> {

    @Override
    protected BlockPos getCentralRoomPos() {
        return getMasterTileEntity().getBlockPos().above(2);
    }

    @Override
    protected void setupInitialStage() {
        switchStage(new WaitingStage());
    }

    @Override
    public int getBoardSize() {
        return 8; // For board games
    }
}
```

### 3. Create Game Stages
```java
public class WaitingStage extends Stage {
    @Override
    public void onStart(boolean clientSide) {
        // Initialize stage
    }

    @Override
    protected void onTick() {
        // Update logic
    }

    @Override
    public String getID() {
        return "waiting";
    }
}
```

### 4. Register Game
```java
// In mod initialization
DungeonPlay.gameManager.registerGame(MyGame.class, new MyGameFactory());
```

## Advanced API Features

### Custom Board Games
Extend `BoardLootGame` for grid-based games:

```java
public class MyBoardGame extends BoardLootGame {
    @Override
    protected void onBoardCellClicked(int x, int y, Player player, MouseClickType clickType) {
        // Handle cell interaction
    }

    @Override
    protected boolean isValidBoardPos(int x, int y) {
        // Validate coordinates
        return x >= 0 && x < getBoardSize() && y >= 0 && y < getBoardSize();
    }
}
```

### Custom Environment Generators
Create custom room layouts:

```java
public class MyEnvironmentGenerator implements GameEnvironmentGenerator {
    @Override
    public void generate(ServerLevel level, Room room, LootGame<?> game) {
        // Generate custom room layout
        // Place special blocks
        // Set up lighting/effects
    }
}
```

### Custom Reward Systems
Implement custom reward logic:

```java
public class MyRewardHandler {
    public static void grantRewards(Player player, LootGame<?> game, boolean victory) {
        if (victory) {
            // Give victory rewards
            player.getInventory().add(new ItemStack(Items.DIAMOND));
        }
        // Additional reward logic
    }
}
```

## Event System

### Game Events
Hook into game lifecycle events:

```java
@SubscribeEvent
public void onGameStart(GameStartEvent event) {
    LootGame<?> game = event.getGame();
    Room room = event.getRoom();

    // Custom game start logic
    logGameStart(game, room);
}

@SubscribeEvent
public void onGameEnd(GameEndEvent event) {
    LootGame<?> game = event.getGame();
    boolean victory = event.isVictory();

    // Custom game end logic
    grantRewards(event.getPlayer(), game, victory);
}
```

### Room Events
Monitor room state changes:

```java
@SubscribeEvent
public void onRoomGenerated(RoomGeneratedEvent event) {
    Room room = event.getRoom();

    // Room setup logic
    initializeRoomEffects(room);
}

@SubscribeEvent
public void onPlayerEnterRoom(PlayerEnterRoomEvent event) {
    Player player = event.getPlayer();
    Room room = event.getRoom();

    // Player room entry logic
    sendWelcomeMessage(player, room);
}
```

## Networking API

### Custom Packets
Create custom network packets:

```java
// Server to Client
public class MyGameUpdatePacket implements ServerGamePacket {
    private final int gameData;

    @Override
    public <S extends Stage> void runOnClient(LootGame<S> game) {
        // Handle packet on client
        updateClientGameState(gameData);
    }
}

// Client to Server
public class MyPlayerActionPacket implements ClientGamePacket {
    private final int actionData;

    @Override
    public <STAGE extends Stage> void runOnServer(ServerPlayer sender, LootGame<STAGE> game) {
        // Handle packet on server
        processPlayerAction(sender, game, actionData);
    }
}
```

### Packet Registration
Register custom packets:

```java
// In mod initialization
LGNetwork.registerPacket(MyGameUpdatePacket.class, MyGameUpdatePacket::new);
LGNetwork.registerPacket(MyPlayerActionPacket.class, MyPlayerActionPacket::new);
```

## Configuration API

### Accessing Configuration
Read and modify mod configuration:

```java
// Read settings
int timeout = LGConfigs.GENERAL.getDefaultGameTimeout();
boolean debug = LGConfigs.GENERAL.isEnableDebugLogging();

// Modify settings (if runtime configurable)
LGConfigs.MINESWEEPER.setBeginnerMines(15);

// Save changes
LGConfigs.save();
```

### Custom Configuration
Add custom configuration options:

```java
public class MyGameConfig {
    public static final ForgeConfigSpec.BooleanValue ENABLE_SPECIAL_FEATURE =
        BUILDER.comment("Enable special game feature")
               .define("enableSpecialFeature", true);

    public static final ForgeConfigSpec.IntValue SPECIAL_DIFFICULTY =
        BUILDER.comment("Special difficulty multiplier")
               .defineInRange("specialDifficulty", 1, 1, 10);
}
```

## Room API

### Custom Room Types
Create specialized room implementations:

```java
public class MyCustomRoom extends ServerRoom {
    @Override
    public void tick() {
        super.tick();
        // Custom room logic
        updateSpecialEffects();
    }

    @Override
    public void generate(GameDefinition gameDefinition) {
        super.generate(gameDefinition);
        // Custom generation logic
        addSpecialBlocks();
    }
}
```

### Room Templates
Define custom room structures:

```java
public class MyRoomTemplate {
    public static void generateRoom(ServerLevel level, RoomCoords coords) {
        // Generate custom room structure
        placeWalls(level, coords);
        placeSpecialBlocks(level, coords);
        setupLighting(level, coords);
    }
}
```

## Utility APIs

### Math and Position Utilities
```java
// Vector operations
Vector2i pos = new Vector2i(x, y);
pos.add(1, 1);

// Block position calculations
BlockPos center = room.getCoords().getCenter();
BlockPos offset = center.offset(0, 5, 0);

// Angle calculations
float yaw = MathUtils.calculateYaw(from, to);
```

### Event Bus System
```java
// Register custom event handlers
EventBus eventBus = game.getEventBus();
eventBus.register(new MyGameEventHandler());

// Post custom events
eventBus.post(new MyCustomEvent(data));
```

### Sound and Particle Systems
```java
// Play sounds
level.playSound(null, pos, LGSounds.GAME_WIN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);

// Spawn particles
level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                   pos.getX(), pos.getY(), pos.getZ(),
                   10, 0.5, 0.5, 0.5, 0.1);
```

## Best Practices

### Game Design
- **Stage Separation**: Use stages for distinct game phases
- **State Management**: Keep game state serializable
- **Performance**: Avoid expensive operations in tick methods
- **User Feedback**: Provide clear visual and audio feedback

### Networking
- **Server Authority**: Keep all game logic server-side
- **Efficient Updates**: Only send necessary data
- **Validation**: Always validate client input server-side
- **Rate Limiting**: Prevent spam from malicious clients

### Compatibility
- **Version Checks**: Handle different Minecraft versions
- **Mod Detection**: Check for required dependencies
- **Configuration**: Make settings user-customizable
- **Error Handling**: Graceful failure when things go wrong

## Extension Points

### Game Types
- **Board Games**: Extend `BoardLootGame`
- **Timing Games**: Use stage-based timing systems
- **Puzzle Games**: Implement custom interaction logic
- **Co-op Games**: Support multiple players per room

### Integration Hooks
- **Event System**: Listen to game and room events
- **API Extensions**: Add new configuration options
- **Custom Blocks**: Create specialized game blocks
- **UI Components**: Add custom game interfaces

### Advanced Features
- **Custom Rendering**: Implement special visual effects
- **Physics Integration**: Add complex physical interactions
- **AI Systems**: Create NPC opponents or assistants
- **Save System**: Extend persistence capabilities

## Troubleshooting

### Common Issues
- **Game Not Starting**: Check room generation and game registration
- **Networking Problems**: Verify packet registration and handlers
- **Performance Issues**: Profile tick methods and optimize expensive operations
- **Serialization Errors**: Ensure all game state is properly serializable

### Debug Tools
- **Room Debugging**: Enable room boundary visualization
- **Network Logging**: Track packet transmission
- **Performance Monitoring**: Monitor tick rates and memory usage
- **State Inspection**: Examine game and room state in real-time

## Future API Extensions

### Planned Features
- **Scripting Support**: Lua/Python scripting for custom games
- **Mod Integration API**: Better compatibility with other mods
- **Cloud Synchronization**: Cross-server game state
- **Advanced AI**: NPC opponents with configurable difficulty

### Community Contributions
- **Game Packs**: Community-created game collections
- **Template System**: Shareable room and game templates
- **API Extensions**: Third-party API enhancements
- **Documentation**: Community-maintained guides and tutorials










