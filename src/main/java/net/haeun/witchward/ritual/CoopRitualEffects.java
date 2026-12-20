package net.haeun.witchward.ritual;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * 양초 색 조합에 따른 협동 의식 효과를 적용합니다.
 */
public final class CoopRitualEffects {
	private static final Item[] SHARDS = {
			ModItems.FIRE_SHARD,
			ModItems.WATER_SHARD,
			ModItems.AIR_SHARD,
			ModItems.EARTH_SHARD
	};

	private CoopRitualEffects() {
	}

	/**
	 * 집계된 양초와 참가 인원에 따라 효과를 발동합니다.
	 *
	 * @param world 서버 월드
	 * @param center 중앙 위치
	 * @param tally 양초 집계
	 * @param players 반경 안 플레이어
	 * @param startedWithBonus 시작 시 2인 이상인지
	 * @param synergy 반경 5블록 협동 시너지인지
	 */
	public static void apply(
			ServerWorld world,
			BlockPos center,
			CandleTally tally,
			List<ServerPlayerEntity> players,
			boolean startedWithBonus,
			boolean synergy
	) {
		if (tally.matchesCalm()) {
			applyCalm(world, players, startedWithBonus);
		}
		if (tally.matchesWard()) {
			applyWard(world, center, players, synergy);
		}
		if (tally.matchesGift()) {
			applyGift(world, players);
		}
		if (!tally.hasAnyEffect()) {
			broadcast(players, "message.witch_ward.coop.no_color");
		}
	}

	private static void applyCalm(ServerWorld world, List<ServerPlayerEntity> players, boolean startedWithBonus) {
		AnomalyManager manager = AnomalyManager.get(world);
		boolean stopped = manager.stopByCommand();
		if (stopped) {
			broadcast(players, "message.witch_ward.coop.calm");
			WitchWardMod.LOGGER.info("Coop ritual calmed the anomaly");
		} else {
			broadcast(players, "message.witch_ward.coop.calm_idle");
			WitchWardMod.LOGGER.info("Coop ritual calm requested with no running anomaly");
		}
		if (startedWithBonus) {
			for (ServerPlayerEntity player : players) {
				player.getInventory().offerOrDrop(new ItemStack(ModItems.WARD_OIL));
			}
			broadcast(players, "message.witch_ward.coop.oil_bonus");
		}
	}

	private static void applyWard(ServerWorld world, BlockPos center, List<ServerPlayerEntity> players, boolean synergy) {
		int filled = 0;
		for (BlockPos stonePos : WardStoneTracker.getInstance().getLoadedStones(world)) {
			if (!ChalkCircleRules.withinRadius(stonePos.getSquaredDistance(center), ChalkCircleRules.WARD_RADIUS)) {
				continue;
			}
			BlockEntity blockEntity = world.getBlockEntity(stonePos);
			if (blockEntity instanceof WardStoneBlockEntity wardStone) {
				wardStone.setEnergy(WardConstants.MAX_ENERGY);
				filled++;
			}
		}
		for (ServerPlayerEntity player : players) {
			player.addStatusEffect(new StatusEffectInstance(
					StatusEffects.REGENERATION,
					ChalkCircleRules.buffTicks(ChalkCircleRules.REGEN_TICKS, synergy),
					ChalkCircleRules.REGEN_AMPLIFIER,
					false,
					true,
					true
			));
		}
		broadcast(players, "message.witch_ward.coop.ward");
		WitchWardMod.LOGGER.info("Coop ritual filled {} ward stones near {}", filled, center);
	}

	private static void applyGift(ServerWorld world, List<ServerPlayerEntity> players) {
		for (ServerPlayerEntity player : players) {
			for (int i = 0; i < ChalkCircleRules.SHARDS_PER_PLAYER; i++) {
				Item shard = SHARDS[world.random.nextInt(SHARDS.length)];
				player.getInventory().offerOrDrop(new ItemStack(shard));
			}
			player.getInventory().offerOrDrop(new ItemStack(ModItems.MOON_DEW, ChalkCircleRules.MOON_DEW_REWARD));
		}
		broadcast(players, "message.witch_ward.coop.gift");
		WitchWardMod.LOGGER.info("Coop ritual granted shards and moon dew to {} players", players.size());
	}

	private static void broadcast(List<ServerPlayerEntity> players, String key) {
		for (ServerPlayerEntity player : players) {
			player.sendMessage(Text.translatable(key), false);
		}
	}
}
