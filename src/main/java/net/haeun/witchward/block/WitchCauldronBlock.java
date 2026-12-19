package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.WitchCauldronBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 달빛 이슬과 재료를 끓여 포션을 만드는 마법 가마솥입니다.
 */
public class WitchCauldronBlock extends BlockWithEntity {
	/**
	 * 마법 가마솥을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public WitchCauldronBlock(Settings settings) {
		super(settings);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new WitchCauldronBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return checkType(type, ModBlockEntities.WITCH_CAULDRON, WitchCauldronBlockEntity::tick);
	}

	@Override
	public ActionResult onUse(
			BlockState state,
			World world,
			BlockPos pos,
			PlayerEntity player,
			Hand hand,
			BlockHitResult hit
	) {
		if (!(world.getBlockEntity(pos) instanceof WitchCauldronBlockEntity cauldron)) {
			return ActionResult.PASS;
		}
		ItemStack stack = player.getStackInHand(hand);
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		if (cauldron.tryInteract(player, hand, stack)) {
			return ActionResult.CONSUME;
		}
		return ActionResult.PASS;
	}

	@Override
	public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof WitchCauldronBlockEntity cauldron) {
			cauldron.dropContents();
		}
		super.onStateReplaced(state, world, pos, newState, moved);
	}
}
