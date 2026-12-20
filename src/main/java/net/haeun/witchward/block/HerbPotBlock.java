package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.HerbPotBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * 밤의 허브를 심고 다시 수확하는 약초 화분입니다.
 */
public class HerbPotBlock extends Block implements BlockEntityProvider {
	public static final int STAGE_EMPTY = 0;
	public static final int STAGE_GROWING = 1;
	public static final int STAGE_MATURE = 2;
	public static final IntProperty STAGE = IntProperty.of("stage", STAGE_EMPTY, STAGE_MATURE);

	/**
	 * 약초 화분을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public HerbPotBlock(Settings settings) {
		super(settings);
		setDefaultState(getStateManager().getDefaultState().with(STAGE, STAGE_EMPTY));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return FurnitureShapes.HERB_POT;
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new HerbPotBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		if (type != ModBlockEntities.HERB_POT) {
			return null;
		}
		return (world1, pos1, state1, blockEntity) -> HerbPotBlockEntity.tick(
				world1,
				pos1,
				state1,
				(HerbPotBlockEntity) blockEntity
		);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (!(world.getBlockEntity(pos) instanceof HerbPotBlockEntity pot)) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		ItemStack stack = player.getStackInHand(hand);
		if (pot.tryHarvest(player)) {
			return ActionResult.CONSUME;
		}
		if (stack.isOf(ModItems.NIGHT_HERB) && pot.tryPlant(player, stack)) {
			return ActionResult.CONSUME;
		}
		if ((stack.isOf(Items.BONE_MEAL) || stack.isOf(ModItems.MOON_DEW)) && pot.tryBoost(player, stack)) {
			return ActionResult.CONSUME;
		}
		return ActionResult.PASS;
	}

	@Override
	public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof HerbPotBlockEntity pot) {
			pot.dropContents(world);
		}
		super.onStateReplaced(state, world, pos, newState, moved);
	}
}
