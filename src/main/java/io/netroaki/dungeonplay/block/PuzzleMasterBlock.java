package io.netroaki.dungeonplay.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PuzzleMasterBlock extends Block implements EntityBlock {
    public PuzzleMasterBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new io.netroaki.dungeonplay.block.entity.PuzzleMasterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level,
            BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return type == io.netroaki.dungeonplay.init.ModBlocks.PUZZLE_MASTER_ENTITY.get()
                ? (lvl, pos, st, be) -> ((io.netroaki.dungeonplay.block.entity.PuzzleMasterBlockEntity) be).tick()
                : null;
    }
}
