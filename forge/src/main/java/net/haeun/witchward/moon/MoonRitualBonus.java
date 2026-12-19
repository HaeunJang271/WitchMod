package net.haeun.witchward.moon;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ritual.AltarRitualEffects;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardEnergy;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 보름달 밤 제단 의식의 추가 보상을 지급합니다.
 */
public final class MoonRitualBonus {
	private MoonRitualBonus() {
	}

	/**
	 * 보름달 밤이면 의식 보상을 한 번 더 줍니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @param ritualId 의식 ID
	 */
	public static void applyIfFullMoon(ServerLevel world, BlockPos pos, ServerPlayer player, String ritualId) {
		if (!MoonPhaseHelper.isFullMoonNight(world)) {
			return;
		}
		switch (ritualId) {
			case "moonlight_purify" -> restoreWard(world, pos, 50);
			case "essence_extract" -> giveShards(world, player, 3);
			case "cycle_element" -> giveShards(world, player, 1);
			default -> giveShards(world, player, 1);
		}
		WitchWardMod.LOGGER.info("Applied full moon ritual bonus for {} at {}", ritualId, pos);
	}

	private static void restoreWard(ServerLevel world, BlockPos pos, int amount) {
		BlockPos wardPos = WardStoneTracker.getInstance().findNearestStone(world, pos, AltarRitualEffects.WARD_RITUAL_RADIUS);
		if (wardPos == null) {
			WitchWardMod.LOGGER.warn("Skipped full moon ward bonus because no ward stone was nearby");
			return;
		}
		BlockEntity blockEntity = world.getBlockEntity(wardPos);
		if (blockEntity instanceof WardStoneBlockEntity wardStone) {
			wardStone.setEnergy(WardEnergy.add(wardStone.getEnergy(), amount));
			if (wardStone.getEnergy() > WardConstants.MAX_ENERGY) {
				wardStone.setEnergy(WardConstants.MAX_ENERGY);
			}
		}
	}

	private static void giveShards(ServerLevel world, ServerPlayer player, int count) {
		Item[] shards = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
		for (int i = 0; i < count; i++) {
			player.getInventory().placeItemBackInInventory(new ItemStack(shards[world.random.nextInt(shards.length)]));
		}
	}
}
