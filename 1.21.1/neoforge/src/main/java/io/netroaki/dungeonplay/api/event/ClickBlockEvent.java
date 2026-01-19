package io.netroaki.dungeonplay.api.event;

import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import io.netroaki.dungeonplay.api.room.RoomLocalPos;
import io.netroaki.dungeonplay.utils.MouseClickType;

/**
 * Event fired when a block is clicked within a game room
 */
public final class ClickBlockEvent {
    private final Level level;
    private final Player player;
    private final BlockState state;
    private final RoomLocalPos localPos;
    private final InteractionHand hand;
    private final Direction face;
    private final MouseClickType clickType;
    private boolean isAccepted;

    public ClickBlockEvent(Level level, Player player, BlockState state, RoomLocalPos localPos,
                          InteractionHand hand, Direction face, MouseClickType clickType) {
        this.level = level;
        this.player = player;
        this.state = state;
        this.localPos = localPos;
        this.hand = hand;
        this.face = face;
        this.clickType = clickType;
        this.isAccepted = false;
    }

    public Level getLevel() {
        return level;
    }

    public Player getPlayer() {
        return player;
    }

    public BlockState getState() {
        return state;
    }

    public RoomLocalPos getLocalPos() {
        return localPos;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public Direction getFace() {
        return face;
    }

    public MouseClickType getClickType() {
        return clickType;
    }

    public boolean isAccepted() {
        return isAccepted;
    }

    public void setAccepted(boolean accepted) {
        this.isAccepted = accepted;
    }
}