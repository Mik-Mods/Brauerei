package org.mikmods.brauerei.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.mikmods.brauerei.registry.ModBlocks;
import org.mikmods.brauerei.registry.ModItems;

public class HopsCropBlock extends ClimbingCropBlock {
    public static final int FIRST_STAGE_MAX_AGE = 3;
    public static final int SECOND_STAGE_MAX_AGE = 4;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;

    public HopsCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.HOPS_SEEDS.get();
    }

    @Override
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return FIRST_STAGE_MAX_AGE + SECOND_STAGE_MAX_AGE;
    }

    @Override
    public int getAge(BlockState state) {
        return state.getValue(AGE);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    	super.createBlockStateDefinition(builder);
        builder.add(AGE);
    }
    
    @Override
    protected void setCropAge(Level level, BlockState state, BlockPos pos, int age) {
    	if (age <= FIRST_STAGE_MAX_AGE) {
            if (level.getBlockState(pos.above()).isAir()) {
                level.setBlock(pos.above(1), getStateForAge(age + 1), 2);
            } else {
                level.setBlock(pos, state.setValue(this.getAgeProperty(), age), 2);
            }
        } else if (age == SECOND_STAGE_MAX_AGE) {
            if (level.getBlockState(pos.above()).isAir() && level.getBlockState(pos.below()).is(ModBlocks.HOPS_CROP)) {
                level.setBlock(pos.above(1), getStateForAge(SECOND_STAGE_MAX_AGE), 2);
            } else {
                level.setBlock(pos, state.setValue(this.getAgeProperty(), age), 2);
            }
        }
    }
}