package org.mikmods.brauerei.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public interface ClimbableCropBlock {
	default boolean connectsTo(BlockState state, Direction direction) {
        return !Block.isExceptionForConnection(state) && state.getBlock() instanceof ClimbableCropBlock;
    }
}
