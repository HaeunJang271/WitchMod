package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.HerbDryingRackBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 밤의 허브를 걸어 말리는 건조대입니다.
 */
public class HerbDryingRackBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public static final IntegerProperty DRY = IntegerProperty.create("dry", 0, 4);

	/**
	 * 건조대 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public HerbDryingRackBlock(Properties settings) {
		super(settings);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DRY, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, DRY);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(DRY, 0);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return FurnitureShapes.dryingRack(state.getValue(FACING));
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new HerbDryingRackBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		if (type != ModBlockEntities.HERB_DRYING_RACK) {
			return null;
		}
		return (level, pos, blockState, blockEntity) -> HerbDryingRackBlockEntity.tick(
				level,
				pos,
				blockState,
				(HerbDryingRackBlockEntity) blockEntity
		);
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!(world.getBlockEntity(pos) instanceof HerbDryingRackBlockEntity rack)) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (rack.tryCollect(player) || (stack.is(ModItems.NIGHT_HERB) && rack.tryHang(player, stack))) {
			return InteractionResult.CONSUME;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && world.getBlockEntity(pos) instanceof HerbDryingRackBlockEntity rack) {
			rack.dropContents(world);
		}
		super.onRemove(state, world, pos, newState, moved);
	}
}
