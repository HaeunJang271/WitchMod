package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.ritual.ChalkCircleFinder;
import net.haeun.witchward.ritual.CoopRitualManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 공물을 올려 의식을 발동하는 제단 블록입니다.
 */
public class AltarBlock extends BaseEntityBlock {
	/**
	 * 제단 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public AltarBlock(Properties settings) {
		super(settings);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AltarBlockEntity(pos, state);
	}

	@Override
	public InteractionResult use(
			BlockState state,
			Level world,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hit
	) {
		if (!(world.getBlockEntity(pos) instanceof AltarBlockEntity altar)) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (player.isShiftKeyDown() && stack.isEmpty() && isMainOrEmptyOffhand(player, hand)) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			if (world instanceof ServerLevel serverWorld
					&& player instanceof ServerPlayer serverPlayer
					&& ChalkCircleFinder.resolveCenter(world, pos) != null) {
				CoopRitualManager.tryStart(serverWorld, pos, serverPlayer);
				return InteractionResult.CONSUME;
			}
			altar.tryRitual(player);
			return InteractionResult.CONSUME;
		}
		if (!stack.isEmpty()) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			return altar.tryInsert(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		if (isMainOrEmptyOffhand(player, hand)) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			return altar.tryExtract(player) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && world.getBlockEntity(pos) instanceof AltarBlockEntity altar) {
			altar.dropInventory();
		}
		super.onRemove(state, world, pos, newState, moved);
	}

	private static boolean isMainOrEmptyOffhand(Player player, InteractionHand hand) {
		return hand == InteractionHand.MAIN_HAND || player.getMainHandItem().isEmpty();
	}
}
