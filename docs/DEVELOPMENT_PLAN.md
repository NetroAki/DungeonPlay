# DungeonPlay - Development Plan to Completion

**Goal**: Make the mod fully playable using simple floor block grid (no custom models needed)  
**Status**: Core logic complete, needs world integration and gameplay systems  
**Target**: Functional gameplay first, polish textures later

---

## Current State

✅ **What We Have:**
- All 6 game logic implementations (100% complete)
- Stage management system
- Block entities (GameMaster, BoardCell)
- 47 placeholder textures
- Networking packet definitions
- Renderer code (written but not functional)

❌ **What's Blocking Gameplay:**
- No block registration/models
- No floor grid generation
- No networking implementation
- No player interaction handling
- No attempt/reward/punishment systems

---

## Development Phases

### Phase 1: Basic Block System (CRITICAL PATH)
**Goal**: Get blocks to exist and render in the world  
**Estimated Time**: 2-4 hours  

#### Tasks:
1. **Register Blocks Properly** ✅ Priority 1
   - Fix `ModBlocks.java` to properly register:
     - `GAME_MASTER` block (purple, question mark texture)
     - `BOARD_CELL` block (gray, will change based on game state)
   - Create simple blockstate JSON files (just reference textures)
   - Create simple block model JSONs (standard cube)
   - No custom models needed - just standard Minecraft cube blocks

2. **Block Models/Blockstates** ✅ Priority 2
   ```
   blockstates/game_master.json
   blockstates/board_cell.json
   models/block/game_master.json
   models/block/board_cell.json
   models/item/game_master.json
   models/item/board_cell.json
   ```
   - All use standard cube model
   - Reference existing placeholder textures

3. **Test in Creative Mode** ✅ Priority 3
   - Place Game Master block manually
   - Verify it renders with texture
   - Verify block entity exists
   - Check logs for errors

**Deliverable**: Can place and see Game Master block in creative mode

---

### Phase 2: Floor Grid Generation (CRITICAL PATH)
**Goal**: Generate game board when player interacts with Game Master  
**Estimated Time**: 4-6 hours

#### Tasks:
1. **Grid Generation Logic** ✅ Priority 1
   - In `GameMasterBlockEntity.startRandomGame()`:
     - Clear area around Game Master (15x15)
     - Place `BoardCellBlock` in grid pattern
     - Size based on game type (e.g., 8x8 for Minesweeper)
     - Store grid positions in block entity
   - Example layout:
     ```
     [B][B][B][B][B]
     [B][B][B][B][B]
     [B][B][G][B][B]  <- G = Game Master, B = Board Cell
     [B][B][B][B][B]
     [B][B][B][B][B]
     ```

2. **Board Cell Metadata** ✅ Priority 2
   - Each `BoardCellBlock` needs to know:
     - Its grid position (x, y)
     - Which Game Master it belongs to
   - Store in `BoardCellBlockEntity`
   - Link back to parent GameMaster

3. **Cleanup on Game End** ✅ Priority 3
   - When game ends, don't remove blocks
   - Just reset their state
   - Allow starting new game (regenerate board)

**Deliverable**: Right-clicking Game Master generates a floor grid

---

### Phase 3: Networking Implementation (CRITICAL PATH)
**Goal**: Sync game state between server and client  
**Estimated Time**: 4-6 hours

#### Tasks:
1. **Implement Packet Handlers** ✅ Priority 1
   - `C2SCellClickPacket.handle()`:
     ```java
     - Get GameMaster at position
     - Forward click to game.handlePlayerInput()
     - Game updates state
     - Send S2CGameStatePacket back
     ```
   
   - `S2CGameStatePacket.handle()`:
     ```java
     - Update client-side game instance
     - Trigger re-render
     ```

   - `S2CBoardUpdatePacket.handle()`:
     ```java
     - Update specific cell state
     - Change block appearance
     ```

   - `S2CGameEndPacket.handle()`:
     ```java
     - Show win/loss message
     - Play sound
     - Spawn reward particles
     ```

2. **Network Registration** ✅ Priority 2
   - Verify `NetworkHandler.registerPackets()` is called
   - Test packet flow: Client click → Server → Client update

3. **State Synchronization** ✅ Priority 3
   - Full sync on game start
   - Incremental updates per cell click
   - Final sync on game end

**Deliverable**: Clicking floor blocks updates game state visibly

---

### Phase 4: Visual Feedback (CRITICAL PATH)
**Goal**: Player sees what's happening  
**Estimated Time**: 3-5 hours

#### Tasks:
1. **Dynamic Block Textures** ✅ Priority 1
   - `BoardCellBlock` changes texture based on cell state
   - Use `BlockState` properties or block entity data
   - Options:
     - **Option A**: Multiple block variants (minesweeper_0, minesweeper_1, etc.)
     - **Option B**: BlockEntityRenderer overlays (current approach)
     - **Recommended**: Option B (already implemented, just needs hookup)

2. **Register BlockEntityRenderer** ✅ Priority 2
   - Fix `ClientEventHandler.registerRenderers()`
   - Ensure `GameMasterBlockEntityRenderer` is registered
   - Test that cell states render correctly

3. **Click Detection** ✅ Priority 3
   - `BoardCellBlock.use()` method:
     ```java
     - Detect left vs right click
     - Get cell position
     - Find parent GameMaster
     - Send C2SCellClickPacket
     ```

**Deliverable**: Clicking cells shows visual changes (numbers, flags, colors)

---

### Phase 5: Gameplay Loop (FEATURE COMPLETE)
**Goal**: Full playable game from start to finish  
**Estimated Time**: 3-4 hours

#### Tasks:
1. **Game Start Flow** ✅ Priority 1
   - Player right-clicks Game Master
   - Random game selected
   - Floor grid generated
   - Game instructions displayed (chat message)
   - Board cells become interactive

2. **Game Playing Flow** ✅ Priority 2
   - Player clicks board cells
   - Game state updates
   - Visual feedback immediate
   - Game checks win/loss conditions each turn

3. **Game End Flow** ✅ Priority 3
   - Win condition met → success message
   - Loss condition met → failure message
   - Board freezes (no more clicks)
   - Can start new game

**Deliverable**: Complete one full game of Minesweeper start to finish

---

### Phase 6: Attempt & Consequence Systems (CORE FEATURES)
**Goal**: Add replayability and stakes  
**Estimated Time**: 3-4 hours

#### Tasks:
1. **Attempt Tracking** ✅ Priority 1
   ```java
   // In GameMasterBlockEntity
   private int attempts = 0;
   private static final int MAX_ATTEMPTS = 3;
   
   public void onGameLost() {
       attempts++;
       if (attempts >= MAX_ATTEMPTS) {
           triggerPunishment();
       }
   }
   
   public void onGameWon() {
       attempts = 0; // Reset on success
   }
   ```

2. **Reward System** ✅ Priority 2
   ```java
   public void spawnRewards(int chestCount) {
       // Find empty spaces around Game Master
       // Spawn chests based on performance
       // Fill with loot (configurable loot tables)
   }
   ```
   - Basic loot tables:
     - 1 chest: Iron, coal, basic tools
     - 2 chests: Gold, diamonds, enchanted items
     - 3+ chests: Rare items, enchanted books

3. **Punishment System** ✅ Priority 3
   ```java
   public void triggerPunishment() {
       int type = random.nextInt(3);
       switch(type) {
           case 0: spawnZombies(5); break;
           case 1: createExplosion(); break;
           case 2: spawnLava(); break;
       }
   }
   ```

**Deliverable**: 3-attempt system with consequences working

---

### Phase 7: Multi-Game Support (COMPLETENESS)
**Goal**: All 6 games playable  
**Estimated Time**: 4-6 hours (30-60 min per game)

#### For Each Game:
1. **Test Core Logic**
   - Start game
   - Play through to completion
   - Verify win/loss detection

2. **Fix Game-Specific Bugs**
   - Minesweeper: Flag placement, mine reveal
   - Tents & Trees: Placement rules, clue checking
   - Lights Out: Toggle mechanics, win detection
   - Whack-a-Mole: Timer, mole spawning, scoring
   - Candy Crush: Match detection, cascading, combos
   - Simon Says: Pattern display, input timing

3. **Adjust Difficulty**
   - Test if game is too hard/easy
   - Tune parameters (grid size, time limits, etc.)

**Deliverable**: All 6 games fully playable and balanced

---

### Phase 8: World Generation (OPTIONAL - Can be done later)
**Goal**: Dungeon rooms spawn naturally  
**Estimated Time**: 8-12 hours

**Note**: This can be skipped initially. Players can craft/place Game Master blocks in creative mode or via recipe.

#### Tasks (if doing this):
1. Update structure API to 1.20.1
2. Create room templates (NBT structures)
3. Register structures with biome generation
4. Add structure spawning to world gen

**Alternative**: Skip world gen, add crafting recipe:
```
[Stone][Stone][Stone]
[Stone][Diamond][Stone]  → Game Master Block
[Stone][Stone][Stone]
```

---

### Phase 9: Polish & UI (NICE TO HAVE)
**Goal**: Better player experience  
**Estimated Time**: 4-6 hours

#### Tasks:
1. **HUD Elements**
   - Score display
   - Timer (for timed games)
   - Moves remaining
   - Attempt counter (X/3)

2. **Sound Effects**
   - Click sound
   - Success/fail sounds
   - Game-specific sounds (mole pop, explosion, etc.)

3. **Particle Effects**
   - Cell reveal particles
   - Win/loss effects
   - Reward chest spawn particles

4. **Chat Messages**
   - Game start: "Starting [Game Name]! [Instructions]"
   - Game end: "You won/lost!"
   - Attempt warning: "⚠ 2 attempts remaining!"

**Deliverable**: Polished, juice-y gameplay feel

---

## Implementation Order (Recommended)

### Week 1: Get One Game Working
1. ✅ Phase 1: Basic Block System (2-4 hours)
2. ✅ Phase 2: Floor Grid Generation (4-6 hours)
3. ✅ Phase 3: Networking Implementation (4-6 hours)
4. ✅ Phase 4: Visual Feedback (3-5 hours)
5. ✅ Phase 5: Gameplay Loop (3-4 hours)

**Milestone**: Minesweeper playable from start to finish

### Week 2: Complete Core Features
6. ✅ Phase 6: Attempt & Consequence Systems (3-4 hours)
7. ✅ Phase 7: Multi-Game Support (4-6 hours)

**Milestone**: All 6 games playable with full gameplay loop

### Week 3: Polish (Optional)
8. ⏸ Phase 8: World Generation (skip or do later)
9. ✅ Phase 9: Polish & UI (4-6 hours)

**Milestone**: Release-ready mod

---

## Technical Architecture (Simple Approach)

### Block System
```
Game Master Block (purple)
    └── Game Master BlockEntity
        ├── Current Game Instance
        ├── Attempt Counter
        └── Grid Position List

Board Cell Blocks (gray, scattered around)
    └── Board Cell BlockEntity
        ├── Grid Position (x, y)
        └── Parent Game Master Position
```

### Visual System
```
Option 1 (Simple): BlockEntityRenderer
- GameMasterBlockEntityRenderer draws on TOP of blocks
- No need for multiple block variants
- Just change what's rendered based on game state
- Already 80% implemented!

Option 2 (Complex): Multiple Block States
- minesweeper_hidden, minesweeper_1, etc.
- Requires more blockstate/model JSONs
- More work, same result
- Not recommended for first pass
```

**Recommendation**: Use Option 1 (BlockEntityRenderer) - it's already coded!

---

## Minimum Viable Product (MVP) Checklist

### For First Playable Build:
- [ ] Place Game Master block in creative
- [ ] Right-click generates floor grid
- [ ] Click cells to interact
- [ ] See visual feedback
- [ ] Win condition triggers
- [ ] Loss condition triggers
- [ ] Can start new game

### For Full Release:
- [ ] All 6 games working
- [ ] 3-attempt system
- [ ] Reward chests spawn
- [ ] Punishment triggers
- [ ] Basic sounds
- [ ] Chat messages
- [ ] Optional: World gen OR crafting recipe

---

## Testing Strategy

### Per Phase:
1. **Manual Testing** (primary)
   - Start game in dev environment
   - Test each interaction
   - Check logs for errors
   - Verify visual output

2. **Edge Case Testing**
   - Click outside grid
   - Multiple players
   - Game reload
   - Rapid clicking

3. **Performance Testing**
   - Large grids (10x10+)
   - Multiple games active
   - Particle effects

---

## Development Commands

### Start Dev Server
```bash
./gradlew runServer
```

### Start Dev Client
```bash
./gradlew runClient
```

### Build Mod
```bash
./gradlew build
```

### Clean Build
```bash
./gradlew clean build --no-daemon
```

---

## Current Priorities (Next 3 Steps)

### IMMEDIATE:
1. **Create blockstate/model JSONs** ← START HERE
   - Just basic cube models
   - Reference existing textures
   - Get blocks visible in-game

### NEXT:
2. **Implement floor grid generation**
   - Code the grid placement logic
   - Test with Minesweeper (8x8)

### THEN:
3. **Hook up networking**
   - Implement packet handlers
   - Get click → update working

---

## Time Estimates

### Minimum to Playable (MVP):
- **20-30 hours** of focused development
- Phases 1-5 only
- 1 game (Minesweeper) fully working

### Complete Feature Set:
- **35-45 hours** total
- All 6 games + attempt/reward systems
- Ready for beta testing

### Polished Release:
- **45-60 hours** total
- Including UI, sounds, particles
- Optional world gen

---

## Success Metrics

### Phase 1 Success:
✅ Game Master block exists in creative menu  
✅ Block places and shows purple texture  
✅ No errors in logs

### Phase 2 Success:
✅ Right-clicking Game Master generates 8x8 gray block grid  
✅ Grid is centered around Game Master  
✅ Grid doesn't interfere with existing blocks

### Phase 3 Success:
✅ Clicking gray block sends packet to server  
✅ Server processes click  
✅ Client receives update packet  
✅ Block changes appearance

### Phase 5 Success (MVP):
✅ Can play complete game of Minesweeper  
✅ Reveal cells by clicking  
✅ Flag mines by right-clicking  
✅ Win condition triggers correctly  
✅ Loss condition triggers correctly  
✅ Can start new game after completion

---

## Risk Mitigation

### Potential Issues:

**"Blocks don't render"**
- Solution: Check blockstate/model JSON syntax
- Verify texture paths
- Check resource location strings

**"Grid doesn't generate"**
- Solution: Add debug logging
- Verify server-side vs client-side execution
- Check world.setBlock() calls

**"Clicks don't work"**
- Solution: Verify packet registration
- Check network channel ID matches
- Add logging to packet handlers

**"Renderer doesn't show"**
- Solution: Verify ClientEventHandler is called
- Check @Mod.EventBusSubscriber annotation
- Ensure dist = Dist.CLIENT

---

## Notes

### No Custom Models Needed:
- ✅ All blocks are standard cubes
- ✅ Rendering done via BlockEntityRenderer (overlay)
- ✅ No need for complex model JSONs
- ✅ Simpler and faster to implement

### Texture Development:
- ⏸ Use placeholder textures initially
- ⏸ Polish textures after gameplay works
- ✅ ImageMagick script ready for regeneration
- ✅ 47 placeholders already generated

### Code Quality:
- ✅ All game logic already clean and complete
- ✅ Stage system properly architected
- ✅ Just needs "glue" code to connect to Minecraft

---

## Final Thoughts

**This is very doable!** The hard part (game logic) is done. Now we just need to:
1. Make blocks exist
2. Generate grids
3. Connect clicks to logic
4. Show visual feedback

Most of this is straightforward Minecraft modding. The architecture is solid, so it's mostly about implementing the standard patterns for blocks, networking, and rendering.

**Estimated Total Time to First Playable**: 20-30 hours  
**Recommended Approach**: Focus on Minesweeper first, then copy the pattern to other games.

---

*Ready to start with Phase 1: Block System?*

