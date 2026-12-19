package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.ritual.ChalkCircleFinder;
import net.haeun.witchward.ritual.CoopRitualManager;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 공물을 올려 의식을 발동하는 제단 블록입니다.
 */
public class AltarBlock extends BlockWithEntity {
	/**
	 * 제단 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public AltarBlock(Settings settings) {
		super(settings);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new AltarBlockEntity(pos, state);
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
		if (!(world.getBlockEntity(pos) instanceof AltarBlockEntity altar)) {
			return ActionResult.PASS;
		}
		ItemStack stack = player.getStackInHand(hand);
		if (player.isSneaking() && stack.isEmpty() && isMainOrEmptyOffhand(player, hand)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			if (world instanceof ServerWorld serverWorld
					&& player instanceof ServerPlayerEntity serverPlayer
					&& ChalkCircleFinder.resolveCenter(world, pos) != null) {
				CoopRitualManager.tryStart(serverWorld, pos, serverPlayer);
				return ActionResult.CONSUME;
			}
			altar.tryRitual(player);
			return ActionResult.CONSUME;
		}
		if (!stack.isEmpty()) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return altar.tryInsert(player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
		}
		if (isMainOrEmptyOffhand(player, hand)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return altar.tryExtract(player) ? ActionResult.CONSUME : ActionResult.PASS;
		}
		return ActionResult.PASS;
	}

	@Override
	public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof AltarBlockEntity altar) {
			altar.dropInventory();
		}
		super.onStateReplaced(state, world, pos, newState, moved);
	}

	private static boolean isMainOrEmptyOffhand(PlayerEntity player, Hand hand) {
		return hand == Hand.MAIN_HAND || player.getMainHandStack().isEmpty();
	}
}
