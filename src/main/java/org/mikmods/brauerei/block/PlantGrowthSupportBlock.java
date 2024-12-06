package org.mikmods.brauerei.block;

import java.util.Map;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlantGrowthSupportBlock extends Block implements SimpleWaterloggedBlock, ClimbableCropBlock {
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(Util.make(Maps.newEnumMap(Direction.class), builder -> {
        builder.put(Direction.NORTH, NORTH);
        builder.put(Direction.EAST, EAST);
        builder.put(Direction.SOUTH, SOUTH);
        builder.put(Direction.WEST, WEST);
    }));
    public static final BooleanProperty ON_FARMLAND = BooleanProperty.create("on_farmland");
	protected static final VoxelShape AABB = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);

	public PlantGrowthSupportBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(
				this.stateDefinition.any()
				.setValue(NORTH, Boolean.valueOf(false))
				.setValue(EAST, Boolean.valueOf(false))
				.setValue(SOUTH, Boolean.valueOf(false))
				.setValue(WEST, Boolean.valueOf(false))
				.setValue(WATERLOGGED, Boolean.valueOf(false))
				.setValue(ON_FARMLAND, Boolean.valueOf(false)));
	}
	
	@Override
	protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
		return (!useContext.getItemInHand().is(this.asItem())
				&& useContext.getItemInHand().getItem() instanceof BlockItem item
				&& item.getBlock() instanceof ClimbableCropBlock)
				|| super.canBeReplaced(state, useContext);
	}
	
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return AABB;
	}
	
	@Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
        return !state.getValue(WATERLOGGED);
    }
	
	@Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
	
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.isAreaLoaded(pos, 1)) return;
		this.growCropFromBelow();
	}
	
	private void growCropFromBelow(BlockState state, ServerLevel level, BlockPos pos) {
		BlockState belowState = level.getBlockState(pos.below());
		
        if (level.getRawBrightness(pos, 0) >= 9) {
            int age = this.getAge(state);
            if (age < this.getMaxAge()) {
                float f = getGrowthSpeed(state, level, pos);
                if (net.neoforged.neoforge.common.CommonHooks.canCropGrow(level, pos, state, random.nextInt((int)(25.0F / f) + 1) == 0)) {
                	level.setBlock(pos, state.setValue(this.getAgeProperty(), age), 2);
                    net.neoforged.neoforge.common.CommonHooks.fireCropGrowPost(level, pos, state);
                }
            }
        }
	}
	
	@Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos blockpos = context.getClickedPos();
        FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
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
            .setValue(NORTH, Boolean.valueOf(this.connectsTo(northState, Direction.SOUTH)))
            .setValue(EAST, Boolean.valueOf(this.connectsTo(eastState, Direction.WEST)))
            .setValue(SOUTH, Boolean.valueOf(this.connectsTo(southState, Direction.NORTH)))
            .setValue(WEST, Boolean.valueOf(this.connectsTo(westState, Direction.EAST)))
            .setValue(WATERLOGGED, Boolean.valueOf(fluidstate.getType() == Fluids.WATER))
            .setValue(ON_FARMLAND, Boolean.valueOf(belowState.is(Blocks.FARMLAND)));
    }
	
	@Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return facing.getAxis().getPlane() == Direction.Plane.HORIZONTAL
            ? state.setValue(
                PROPERTY_BY_DIRECTION.get(facing),
                Boolean.valueOf(this.connectsTo(facingState, facing.getOpposite()))
            )
            : facing == Direction.DOWN ? state.setValue(ON_FARMLAND, Boolean.valueOf(facingState.is(Blocks.FARMLAND)))
            : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }
	
	@Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED, ON_FARMLAND);
    }
}
