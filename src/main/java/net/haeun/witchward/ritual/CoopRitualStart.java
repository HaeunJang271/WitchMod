package net.haeun.witchward.ritual;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.ItemEntity;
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
 * 사진 배치의 중앙에 달빛 이슬을 올려 협동 의식을 시작합니다.
 */
public final class CoopRitualStart {
	private CoopRitualStart() {
	}

	/**
	 * 중앙 바닥 우클릭으로 의식 시작을 받습니다.
	 */
	public static void register() {
		UseBlockCallback.EVENT.register(CoopRitualStart::onUseBlock);
		WitchWardMod.LOGGER.info("Registered coop ritual center start");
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
	public static ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
		if (!player.isSneaking() || player.isSpectator()) {
			return ActionResult.PASS;
		}
		ItemStack stack = player.getStackInHand(hand);
		boolean holdingDew = stack.isOf(ModItems.MOON_DEW);
		if (!holdingDew && !stack.isEmpty()) {
			return ActionResult.PASS;
		}
		BlockPos center = ChalkCircleFinder.resolveCenter(world, hit.getBlockPos());
		if (center == null) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		if (!(world instanceof ServerWorld serverWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) {
			return ActionResult.PASS;
		}
		try {
			if (holdingDew && !ChalkCircleFinder.hasMoonDew(serverWorld, center)) {
				placeDew(serverWorld, serverPlayer, hand, stack, center);
			}
			CoopRitualManager.tryStart(serverWorld, center, serverPlayer);
			return ActionResult.SUCCESS;
		} catch (RuntimeException exception) {
			WitchWardMod.LOGGER.error("Failed to start coop ritual at {}", center, exception);
			return ActionResult.FAIL;
		}
	}

	private static void placeDew(
			ServerWorld world,
			ServerPlayerEntity player,
			Hand hand,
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
		entity.setVelocity(0.0D, 0.0D, 0.0D);
		entity.setPickupDelay(ChalkCircleRules.DEW_PICKUP_DELAY);
		world.spawnEntity(entity);
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		player.swingHand(hand);
		WitchWardMod.LOGGER.info("Placed moon dew at ritual center {}", center);
	}
}
