package org.mikmods.brauerei.block;

import java.util.Map;

import org.mikmods.brauerei.registry.ModBlocks;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class ClimbingCropBlock extends CropBlock implements ClimbableCropBlock {
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(Util.make(Maps.newEnumMap(Direction.class), builder -> {
        builder.put(Direction.NORTH, NORTH);
        builder.put(Direction.EAST, EAST);
        builder.put(Direction.SOUTH, SOUTH);
        builder.put(Direction.WEST, WEST);
    }));
    public static final BooleanProperty ON_FARMLAND = PlantGrowthSupportBlock.ON_FARMLAND;
    protected static final VoxelShape POST = Block.box(6.0D, 0.0D, 6.0D, 10.0D, 16.0D, 10.0D);
    protected static final VoxelShape CROP = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D);
    protected static final VoxelShape AABB = Shapes.or(POST, CROP);
	
	public ClimbingCropBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(
				this.stateDefinition.any()
				.setValue(this.getAgeProperty(), Integer.valueOf(0))
				.setValue(NORTH, Boolean.valueOf(false))
				.setValue(EAST, Boolean.valueOf(false))
				.setValue(SOUTH, Boolean.valueOf(false))
				.setValue(WEST, Boolean.valueOf(false))
				.setValue(ON_FARMLAND, Boolean.valueOf(false)));
	}
	
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return AABB;
	}
	
	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return POST;
	}
	
	@Override
	protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context){
		return AABB;
	}
	
	@Override
	public void growCrops(Level level, BlockPos pos, BlockState state) {
		int age = this.getAge(state) + this.getBonemealAgeIncrease(level);
        if (age <= this.getMaxAge()) {
        	this.setCropAge(level, state, pos, age);
        }
	}
	
	@Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) return;
        if (level.getRawBrightness(pos, 0) >= 9) {
            int age = this.getAge(state);
            if (age < this.getMaxAge()) {
                float f = getGrowthSpeed(state, level, pos);
                if (net.neoforged.neoforge.common.CommonHooks.canCropGrow(level, pos, state, random.nextInt((int)(25.0F / f) + 1) == 0)) {
                	this.setCropAge(level, state, pos, age);
                    net.neoforged.neoforge.common.CommonHooks.fireCropGrowPost(level, pos, state);
                }
            }
        }
    }
	
	protected void setCropAge(Level level, BlockState state, BlockPos pos, int age) {
		level.setBlock(pos, state.setValue(this.getAgeProperty(), age), 2);
	}
	
	@Override
	public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest,
			FluidState fluid) {
		return level.setBlock(pos, ModBlocks.PLANT_GROWTH_SUPPORT.get().withPropertiesOf(state), UPDATE_ALL);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {

		BlockState stateAtPos = level.getBlockState(pos);
        BlockState belowState = level.getBlockState(pos.below());
        System.out.println("stateAtPos: " + stateAtPos + " belowState: " + belowState + " canSurvive: " + super.canSurvive(stateAtPos, level, pos) + " " + stateAtPos.is(ModBlocks.PLANT_GROWTH_SUPPORT.get()));
		return super.canSurvive(state, level, pos) && (stateAtPos.is(ModBlocks.PLANT_GROWTH_SUPPORT.get()) || stateAtPos.is(this));
	}
	
	@Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos blockpos = context.getClickedPos();
        BlockPos northPos = blockpos.north();
        BlockPos eastPos = blockpos.east();
        BlockPos southPos = blockpos.south();
        BlockPos westPos = blockpos.west();
        BlockPos belowPos = blockpos.below();
        BlockState northState = level.getBlockState(northPos);
        BlockState eastState = level.getBlockState(eastPos);
        BlockState southState = level.getBlockState(southPos);
        BlockState westState = level.getBlockState(westPos);
        BlockState belowState = level.getBlockState(belowPos);
        return super.getStateForPlacement(context)
            .setValue(NORTH, this.connectsTo(northState, Direction.SOUTH))
            .setValue(EAST, this.connectsTo(eastState, Direction.WEST))
            .setValue(SOUTH, this.connectsTo(southState, Direction.NORTH))
            .setValue(WEST, this.connectsTo(westState, Direction.EAST))
            .setValue(ON_FARMLAND, belowState.is(Blocks.FARMLAND))
            .setValue(this.getAgeProperty(), 0);
    }
	
	@Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (!state.canSurvive(level, currentPos)) {
            level.scheduleTick(currentPos, this, 1);
        }
        return facing.getAxis().getPlane() == Direction.Plane.HORIZONTAL
            ? state.setValue(
                PROPERTY_BY_DIRECTION.get(facing),
                Boolean.valueOf(this.connectsTo(facingState, facing.getOpposite()))
            )
            : facing == Direction.DOWN ? state.setValue(ON_FARMLAND, facingState.is(Blocks.FARMLAND))
            : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }
	
	@Override
	public IntegerProperty getAgeProperty() {
		return super.getAgeProperty();
	}
	
	@Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, WEST, SOUTH, ON_FARMLAND);
    }
}
