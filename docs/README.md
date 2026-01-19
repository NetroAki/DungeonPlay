# DungeonPlay Mod Documentation

## Overview
DungeonPlay is a Minecraft mod that implements dungeon-based minigame mechanics. Players enter specially generated dungeon rooms containing puzzle games that must be solved to progress. The mod features a sophisticated room-based game system with multiple minigames including Minesweeper and Game of Light.

## Architecture Overview

### Core Components
- **Room System**: Self-contained game environments with defined boundaries
- **Minigame Framework**: Extensible game system with stages and lifecycle management
- **Block Entity System**: Modern NeoForged block entity implementations
- **Networking System**: Efficient client-server synchronization
- **World Generation**: Structure-based dungeon room generation
- **Configuration System**: Comprehensive mod configuration

### Key Features
- **Room-based Gameplay**: Isolated game experiences in dedicated dungeon rooms
- **Stage-based Games**: Complex game progression with multiple phases
- **Multiplayer Support**: Room-scoped multiplayer experiences
- **Extensible Framework**: Easy to add new games and mechanics
- **Performance Optimized**: Efficient networking and memory management

## Documentation Structure

### Core Systems
- [Architecture](architecture.md) - Core mod architecture and initialization
- [Games](games.md) - Minigame framework and available games
- [Rooms](rooms.md) - Room system and management
- [Networking](networking.md) - Packet system and synchronization

### Advanced Systems
- [World Generation](worldgen.md) - Dungeon and room generation
- [Configuration](configuration.md) - Mod configuration system
- [API](api.md) - Public API documentation

### Game Documentation
- [Minesweeper](games/minesweeper.md) - Minesweeper game mechanics
- [Game of Light](games/gol.md) - Game of Light memory game

## Getting Started

### For Players
1. Find dungeon structures in the world
2. Enter rooms through designated entry points
3. Interact with "Puzzle Master" blocks to start games
4. Complete minigames to earn rewards and progress

### For Developers
See the [API Documentation](api.md) for information on extending the mod with new games and features.

## Technical Details

- **Minecraft Version**: 1.20.1
- **Mod Loader**: NeoForged 47.1.76
- **Dependencies**: TimeCore 3.11.0.0
- **Language**: Java 17 with Kotlin support
- **Architecture**: Room-based isolated gameplay

## License
All Rights Reserved - This documentation describes the DungeonPlay mod architecture for educational and modpack integration purposes only.










