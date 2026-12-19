package net.haeun.witchward.ritual;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 사진 배치의 중앙에 달빛 이슬을 올려 협동 의식을 시작합니다.
 */
public final class CoopRitualStart {
	private CoopRitualStart() {
	}

	/**
	 * 중앙 바닥 우클릭으로 의식 시작을 받습니다.
	 */
	public static void register() {
		MinecraftForge.EVENT_BUS.register(CoopRitualStart.class);
		WitchWardMod.LOGGER.info("Registered coop ritual center start");
	}

	/**
	 * 의식 중앙 우클릭 Forge 이벤트를 시작 로직으로 넘깁니다.
	 *
	 * @param event 블록 우클릭 이벤트
	 */
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		InteractionResult result = onUseBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
		if (result.consumesAction()) {
			event.setCanceled(true);
			event.setCancellationResult(result);
		}
	}

	/**
	 * Shift+우클릭으로 중앙에 이슬을 올리거나, 이미 있는 이슬로 의식을 시작합니다.
	 *
	 * @param player 플레이어
	 * @param world 월드
	 * @param hand 손
	 * @param hit 클릭 결과
	 * @return 처리했으면 SUCCESS, 아니면 PASS
	 */
	public static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
		if (!player.isShiftKeyDown() || player.isSpectator()) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		boolean holdingDew = stack.is(ModItems.MOON_DEW);
		if (!holdingDew && !stack.isEmpty()) {
			return InteractionResult.PASS;
		}
		BlockPos center = ChalkCircleFinder.resolveCenter(world, hit.getBlockPos());
		if (center == null) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (!(world instanceof ServerLevel serverWorld) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}
		try {
			if (holdingDew && !ChalkCircleFinder.hasMoonDew(serverWorld, center)) {
				placeDew(serverWorld, serverPlayer, hand, stack, center);
			}
			CoopRitualManager.tryStart(serverWorld, center, serverPlayer);
			return InteractionResult.SUCCESS;
		} catch (RuntimeException exception) {
			WitchWardMod.LOGGER.error("Failed to start coop ritual at {}", center, exception);
			return InteractionResult.FAIL;
		}
	}

	private static void placeDew(
			ServerLevel world,
			ServerPlayer player,
			InteractionHand hand,
			ItemStack stack,
			BlockPos center
	) {
		ItemStack dew = stack.copy();
		dew.setCount(1);
		ItemEntity entity = new ItemEntity(
				world,
				center.getX() + 0.5D,
				center.getY() + 0.15D,
				center.getZ() + 0.5D,
				dew
		);
		entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
		entity.setPickUpDelay(ChalkCircleRules.DEW_PICKUP_DELAY);
		world.addFreshEntity(entity);
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		player.swing(hand);
		WitchWardMod.LOGGER.info("Placed moon dew at ritual center {}", center);
	}
}
