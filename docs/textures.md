# DungeonPlay Texture Documentation

This document describes all placeholder textures generated for the DungeonPlay mod.

## Texture Generation

All textures are generated using ImageMagick with the `generate_textures.sh` script.

### Requirements
- ImageMagick 7.x (uses `convert` command, works with deprecation warnings)
- DejaVu Sans Bold font (for text rendering)

### Usage
```bash
./generate_textures.sh
```

This generates **47 placeholder textures** at 16x16 pixels in Minecraft texture format.

---

## Texture Categories

### General Blocks (2 textures)

**game_master.png**
- Color: Purple (#8B008B)
- Design: Purple background with white "?" in center
- Use: Central Game Master Block in each game room

**board_cell.png**
- Color: Gray (#808080)
- Design: Gray with subtle 3D border effect
- Use: Default board cell before game-specific texture is applied

---

## Game-Specific Textures

### Minesweeper (12 textures)

**minesweeper_hidden.png**
- Color: Gray (#808080)
- Design: 3D beveled square (unclicked cell)
- Use: Hidden cells that haven't been revealed yet

**minesweeper_flag.png**
- Color: Red flag on gray (#FF0000)
- Design: Red triangular flag with black pole
- Use: Cells marked by player as containing mines

**minesweeper_mine.png**
- Color: Black with red/yellow explosion (#000000, #FF0000, #FFFF00)
- Design: Black background with concentric explosion circles
- Use: Revealed mine (game over state)

**minesweeper_0.png**
- Color: Light gray (#D3D3D3)
- Design: Plain light gray (no number)
- Use: Revealed cell with 0 adjacent mines

**minesweeper_1.png through minesweeper_8.png**
- Colors: Color-coded by number
  - 1: Blue (#0000FF)
  - 2: Green (#008000)
  - 3: Red (#FF0000)
  - 4: Dark Blue (#000080)
  - 5: Maroon (#800000)
  - 6: Cyan (#00FFFF)
  - 7: Black (#000000)
  - 8: Gray (#808080)
- Design: Light gray background with colored number
- Use: Revealed cells showing count of adjacent mines

---

### Tents and Trees (4 textures)

**tents_empty.png**
- Color: Light green (#90EE90)
- Design: Grass-like texture with darker green patches
- Use: Empty cells where tents can be placed

**tents_tree.png**
- Color: Green (#228B22) with brown trunk (#8B4513)
- Design: Simple tree with brown trunk and green foliage circle
- Use: Pre-placed trees in the puzzle

**tents_tent.png**
- Color: Orange (#FFA500, #FF8C00)
- Design: Orange triangle (tent) with darker center line
- Use: Player-placed tents

**tents_marked.png**
- Color: Gray (#C0C0C0) with dark X (#404040)
- Design: Gray background with thick X mark
- Use: Cells marked by player as "no tent here"

---

### Lights Out (2 textures)

**lights_on.png**
- Color: Yellow (#FFFF00) with white center (#FFFFFF)
- Design: Bright yellow with white glowing center circle
- Use: "On" state lights (goal is to turn all off)
- Note: Should emit light level 15 in-game

**lights_off.png**
- Color: Dark gray (#404040) with darker center (#303030)
- Design: Dark with subtle center circle
- Use: "Off" state lights
- Note: No light emission in-game

---

### Whack-a-Mole (3 textures)

**whackamole_hole.png**
- Color: Dark brown (#654321, #3D2817)
- Design: Brown background with dark ellipse (hole)
- Use: Empty holes waiting for moles

**whackamole_mole.png**
- Color: Brown (#8B4513) with black eyes, pink nose
- Design: Brown mole head with two black eyes and pink nose
- Use: Mole popped up (clickable target)

**whackamole_hit.png**
- Color: Bright green (#00FF00) with white flash
- Design: Green background with white center flash
- Use: Visual feedback when mole is successfully clicked

---

### Candy Crush (7 textures)

**candy_red.png**
- Colors: Red (#FF0000) with dark red shadow (#8B0000)
- Design: Circular candy with highlight

**candy_orange.png**
- Colors: Orange (#FFA500) with darker shadow (#FF8C00)
- Design: Circular candy with highlight

**candy_yellow.png**
- Colors: Yellow (#FFFF00) with gold shadow (#FFD700)
- Design: Circular candy with highlight

**candy_green.png**
- Colors: Green (#00FF00) with dark green shadow (#228B22)
- Design: Circular candy with highlight

**candy_blue.png**
- Colors: Blue (#0000FF) with dark blue shadow (#00008B)
- Design: Circular candy with highlight

**candy_purple.png**
- Colors: Purple (#800080) with indigo shadow (#4B0082)
- Design: Circular candy with highlight

**candy_selected.png**
- Color: White border (#FFFFFF) with black inner square
- Design: White frame indicating selection
- Use: Overlay on selected candy during swap

All candy textures:
- Use: Match-3 puzzle pieces
- Design: Circular candies with 3D effect (highlight on top-left)

---

### Simon Says (18 textures)

#### Lit Versions (8 textures)
**simon_chartreuse.png** - #7FFF00 with white center
**simon_white.png** - #FFFFFF with light gray center
**simon_cyan.png** - #00FFFF with white center
**simon_yellow.png** - #FFFF00 with white center
**simon_purple.png** - #800080 with white center
**simon_red.png** - #FF0000 with white center
**simon_green.png** - #00FF00 with white center
**simon_orange.png** - #FFA500 with white center

Design: Solid color background with white center circle (glowing effect)
Use: Active/lit state during pattern display
Note: Should emit light in-game

#### Dimmed Versions (8 textures)
**simon_chartreuse_dim.png** through **simon_orange_dim.png**

Design: Same as lit versions but 50% darker
Use: Inactive/dim state waiting for player input
Note: No light emission

#### Center Block
**simon_center.png**
- Color: Gray (#808080) with white "?"
- Design: Gray background with question mark
- Use: Center Game Master Block for Simon Says

---

## Technical Specifications

### All Textures
- **Resolution**: 16x16 pixels
- **Format**: PNG with transparency support
- **Color Space**: sRGB
- **Bit Depth**: 8-bit per channel (RGBA)
- **Minecraft Compatibility**: 1.20.1 texture format

### File Locations
```
src/main/resources/assets/dungeonplay/textures/block/
├── game_master.png
├── board_cell.png
├── minesweeper_*.png (12 files)
├── tents_*.png (4 files)
├── lights_*.png (2 files)
├── whackamole_*.png (3 files)
├── candy_*.png (7 files)
└── simon_*.png (18 files)
```

### Naming Convention
- Format: `{game}_{state}.png`
- Lowercase with underscores
- Descriptive state names
- Numbered variations where applicable (minesweeper_1 through minesweeper_8)

---

## Usage in Code

These textures are referenced in:

1. **Block Definitions**
   - `ModBlocks.java` - Block registration
   - Block state JSON files

2. **Rendering**
   - `GameMasterBlockEntityRenderer.java` - Dynamic rendering based on game state
   - Texture selection based on cell state

3. **Resource Location**
   ```java
   new ResourceLocation("dungeonplay", "block/minesweeper_1")
   ```

---

## Future Improvements

### Potential Enhancements
1. **Animated Textures**
   - Moles popping up/down
   - Candies sparkle effect
   - Lights pulsing

2. **Higher Resolution**
   - 32x32 or 64x64 for more detail
   - Maintain 16x16 for performance

3. **3D Models**
   - Replace flat textures with block models
   - Add depth to game pieces

4. **Particle Effects**
   - Match texture colors
   - Enhance visual feedback

5. **Custom Fonts**
   - Better number rendering for Minesweeper
   - Stylized symbols for Simon Says

---

## Regenerating Textures

If textures need to be regenerated or modified:

1. Edit `generate_textures.sh`
2. Modify color codes or drawing commands
3. Run: `./generate_textures.sh`
4. Textures will be overwritten in place

### Example Modification
To change Minesweeper flag color to orange:
```bash
# In generate_textures.sh, find:
-fill "#FF0000" -draw "polygon 4,4 4,12 12,8" \

# Change to:
-fill "#FFA500" -draw "polygon 4,4 4,12 12,8" \
```

---

## Credits

**Generated by**: ImageMagick 7.x
**Script**: `generate_textures.sh`
**Design**: Placeholder textures for DungeonPlay mod development
**License**: Same as DungeonPlay mod (All Rights Reserved - to be relicensed)

---

*Last Updated: November 2025*
*Total Textures: 47*

