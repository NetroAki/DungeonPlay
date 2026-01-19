package io.netroaki.dungeonplay;

public enum GameType {
    MINESWEEPER("Minesweeper"),
    LIGHTS_OUT("Lights Out"),
    TENTS_AND_TREES("Tents and Trees"),
    WHACK_A_MOLE("Whack-a-Mole"),
    CANDY_CRUSH("Candy Crush"),
    SIMON_SAYS("Simon Says"),
    MASTERMIND("Mastermind");

    private final String displayName;

    GameType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getTranslationKey() {
        return "game.dungeonplay." + name().toLowerCase().replace("_", "_");
    }
}