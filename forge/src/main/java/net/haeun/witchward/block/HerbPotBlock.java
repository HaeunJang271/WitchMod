package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.HerbPotBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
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
 * 밤의 허브를 심고 다시 수확하는 약초 화분입니다.
 */
public class HerbPotBlock extends Block implements EntityBlock {
	public static final int STAGE_EMPTY = 0;
	public static final int STAGE_GROWING = 1;
	public static final int STAGE_MATURE = 2;
	public static final IntegerProperty STAGE = IntegerProperty.create("stage", STAGE_EMPTY, STAGE_MATURE);

	/**
	 * 약초 화분을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public HerbPotBlock(Properties settings) {
		super(settings);
		registerDefaultState(stateDefinition.any().setValue(STAGE, STAGE_EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return FurnitureShapes.HERB_POT;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new HerbPotBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		if (type != ModBlockEntities.HERB_POT) {
			return null;
		}
		return (level, pos, blockState, blockEntity) -> HerbPotBlockEntity.tick(
				level,
				pos,
				blockState,
				(HerbPotBlockEntity) blockEntity
		);
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!(world.getBlockEntity(pos) instanceof HerbPotBlockEntity pot)) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (pot.tryHarvest(player)) {
			return InteractionResult.CONSUME;
		}
		if (stack.is(ModItems.NIGHT_HERB) && pot.tryPlant(player, stack)) {
			return InteractionResult.CONSUME;
		}
		if ((stack.is(Items.BONE_MEAL) || stack.is(ModItems.MOON_DEW)) && pot.tryBoost(player, stack)) {
			return InteractionResult.CONSUME;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && world.getBlockEntity(pos) instanceof HerbPotBlockEntity pot) {
			pot.dropContents(world);
		}
		super.onRemove(state, world, pos, newState, moved);
	}
}
