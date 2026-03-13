package org.mikmods.brauerei.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.mikmods.brauerei.registry.ModBlocks;
import org.mikmods.brauerei.registry.ModItems;

public class HopsCropBlock extends ClimbingCropBlock {
    public static final int MAX_AGE = 3;
    public static final int SECOND_STAGE_MAX_AGE = 4;
    public static final int MAX_PLANT_HEIGHT = 5;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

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
        return MAX_AGE;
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

    public int getMaxPlantHeight() {
        return MAX_PLANT_HEIGHT;
    }
    public int getPlantHeight(Level level, BlockPos pos) {
        int height = 0;
        BlockPos nextPos = pos;
        while (level.getBlockState(nextPos).is(Blocks.FARMLAND)) {
            nextPos = nextPos.below();
            height++;
        }
        return height;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) return;
        if (level.getRawBrightness(pos, 0) >= 9) {
            int currentAge = this.getAge(state);

            if (currentAge < this.getMaxAge() && this.getPlantHeight(level, pos) < this.getMaxPlantHeight()) {
                float growthSpeed = getGrowthSpeed(state, level, pos);
                if (net.neoforged.neoforge.common.CommonHooks.canCropGrow(level, pos, state, random.nextInt((int)(25.0F / growthSpeed) + 1) == 0)) {
                    setCropAge(level, state, pos, currentAge);
                    net.neoforged.neoforge.common.CommonHooks.fireCropGrowPost(level, pos, state);
                }
            }
        }
    }

    @Override
    protected void setCropAge(Level level, BlockState state, BlockPos pos, int age) {
    	if (age == MAX_AGE) {
            if (level.getBlockState(pos.above()).is(ModBlocks.PLANT_GROWTH_SUPPORT)) {
                level.setBlock(pos.above(), this.getStateForAge(age + 1), 2);
            }
        } else {
            level.setBlock(pos, this.getStateForAge(age + 1), 2);
        }

    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int i = this.getAge(state) + this.getBonemealAgeIncrease(level);
        int j = this.getMaxAge();
        if (i >= j) {
            i = j;
            if (level.getBlockState(pos.above()).is(ModBlocks.PLANT_GROWTH_SUPPORT)) {
                level.setBlock(pos.above(), this.getStateForAge(0), 2);
            }
        }

        level.setBlock(pos, this.getStateForAge(i), 2);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return this.getMaxPlantHeight() > this.getPlantHeight((Level) level, pos) || !this.isMaxAge(state) ;
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return 1;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState belowState = level.getBlockState(pos.below());
        if (belowState.is(Blocks.FARMLAND)) {
            return super.canSurvive(state, level, pos);
        } else {
            return belowState.is(this);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            Block.dropResources(state, level, pos);

            level.setBlock(pos, ModBlocks.PLANT_GROWTH_SUPPORT.get().withPropertiesOf(state), 3);
        }
        super.tick(state, level, pos, random);
    }
}