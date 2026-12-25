package net.haeun.witchward.ritual;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.guide.GuideTracker;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 진행 중인 양초 협동 의식을 월드 틱으로 진행합니다.
 */
public final class CoopRitualManager {
	private static final Map<BlockPos, ActiveRitual> ACTIVE = new ConcurrentHashMap<>();

	private CoopRitualManager() {
	}

	/**
	 * Shift+우클릭으로 협동 의식을 시작합니다.
	 *
	 * @param world 서버 월드
	 * @param center 중앙 위치
	 * @param player 시작한 플레이어
	 * @return 시작했으면 true
	 */
	public static boolean tryStart(ServerWorld world, BlockPos center, ServerPlayerEntity player) {
		BlockPos resolved = ChalkCircleFinder.resolveCenter(world, center);
		if (resolved == null || !ChalkCircleFinder.isLargeCircle(world, resolved)) {
			player.sendMessage(Text.translatable("message.witch_ward.coop.need_circle"), true);
			return false;
		}
		center = resolved;
		BlockPos key = center.toImmutable();
		if (ACTIVE.containsKey(key)) {
			player.sendMessage(Text.translatable("message.witch_ward.coop.already"), true);
			return false;
		}
		if (!ChalkCircleFinder.hasMoonDew(world, center)) {
			player.sendMessage(Text.translatable("message.witch_ward.coop.need_dew"), true);
			return false;
		}
		int players = ChalkCircleFinder.nearbyPlayers(world, center).size();
		if (!ChalkCircleRules.hasEnoughPlayers(players)) {
			player.sendMessage(Text.translatable("message.witch_ward.coop.need_player"), true);
			return false;
		}
		ACTIVE.put(key, new ActiveRitual(world.getRegistryKey(), ChalkCircleRules.hasCoopBonus(players)));
		world.playSound(null, center, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 1.0F, 0.8F);
		WitchVfx.playChalkRitualStart(world, center);
		player.sendMessage(Text.translatable("message.witch_ward.coop.started", players), false);
		List<ServerPlayerEntity> synergyPlayers = ChalkCircleFinder.nearbyPlayers(
				world,
				center,
				ChalkCircleRules.SYNERGY_RADIUS
		);
		if (ChalkCircleRules.hasCoopBonus(synergyPlayers.size())) {
			CoopRitualSynergy.announce(world, center, synergyPlayers);
		}
		WitchWardMod.LOGGER.info("Started coop ritual at {} with {} players", center, players);
		return true;
	}

	/**
	 * 해당 월드의 진행 중 의식을 한 틱 진행합니다.
	 *
	 * @param world 서버 월드
	 */
	public static void tick(ServerWorld world) {
		Iterator<Map.Entry<BlockPos, ActiveRitual>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<BlockPos, ActiveRitual> entry = iterator.next();
			ActiveRitual ritual = entry.getValue();
			if (!ritual.worldKey.equals(world.getRegistryKey())) {
				continue;
			}
			if (!tickOne(world, entry.getKey(), ritual)) {
				iterator.remove();
			}
		}
	}

	/**
	 * 월드 언로드 시 해당 월드 의식을 지웁니다.
	 *
	 * @param world 언로드된 월드
	 */
	public static void onWorldUnload(ServerWorld world) {
		ACTIVE.entrySet().removeIf(entry -> entry.getValue().worldKey.equals(world.getRegistryKey()));
	}

	private static boolean tickOne(ServerWorld world, BlockPos center, ActiveRitual ritual) {
		if (!ChalkCircleFinder.isLargeCircle(world, center)) {
			broadcastNear(world, center, "message.witch_ward.coop.broken");
			WitchWardMod.LOGGER.info("Coop ritual cancelled because the circle broke at {}", center);
			return false;
		}
		ritual.elapsedTicks++;
		spawnRing(world, center, ritual.elapsedTicks);
		if (ChalkCircleRules.shouldRingBell(ritual.elapsedTicks)) {
			world.playSound(null, center, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 0.8F, 1.1F);
		}
		if (!ChalkCircleRules.isComplete(ritual.elapsedTicks)) {
			return true;
		}
		complete(world, center, ritual);
		return false;
	}

	private static void complete(ServerWorld world, BlockPos center, ActiveRitual ritual) {
		if (!ChalkCircleFinder.consumeMoonDew(world, center)) {
			broadcastNear(world, center, "message.witch_ward.coop.need_dew");
			WitchWardMod.LOGGER.warn("Coop ritual finished without moon dew at {}", center);
			return;
		}
		CandleTally tally = ChalkCircleFinder.tallyCandles(world, center);
		var players = ChalkCircleFinder.nearbyPlayers(world, center);
		List<ServerPlayerEntity> synergyPlayers = ChalkCircleFinder.nearbyPlayers(
				world,
				center,
				ChalkCircleRules.SYNERGY_RADIUS
		);
		boolean synergy = ChalkCircleRules.hasCoopBonus(synergyPlayers.size());
		CoopRitualEffects.apply(world, center, tally, players, ritual.coopBonus, synergy);
		if (synergy) {
			CoopRitualSynergy.grantBonusShards(world, synergyPlayers);
		}
		WitchVfx.playRitualComplete(world, center);
		broadcastNear(world, center, "message.witch_ward.coop.complete");
		players.forEach(player -> GuideTracker.complete(player, GuideTask.CIRCLE_RITUAL));
		WitchWardMod.LOGGER.info("Completed coop ritual at {}", center);
	}

	private static void spawnRing(ServerWorld world, BlockPos center, int elapsedTicks) {
		double cx = center.getX() + 0.5D;
		double cy = center.getY() + 0.35D;
		double cz = center.getZ() + 0.5D;
		for (int i = 0; i < ChalkCircleRules.PARTICLE_POINTS; i++) {
			double angle = ChalkCircleRules.ringAngle(i, elapsedTicks);
			double x = cx + Math.cos(angle) * 1.6D;
			double z = cz + Math.sin(angle) * 1.6D;
			world.spawnParticles(i % 2 == 0 ? ParticleTypes.WITCH : ParticleTypes.END_ROD, x, cy, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
	}

	private static void broadcastNear(ServerWorld world, BlockPos center, String key) {
		for (ServerPlayerEntity player : ChalkCircleFinder.nearbyPlayers(world, center)) {
			player.sendMessage(Text.translatable(key), false);
		}
	}

	private static final class ActiveRitual {
		private final net.minecraft.registry.RegistryKey<World> worldKey;
		private final boolean coopBonus;
		private int elapsedTicks;

		private ActiveRitual(net.minecraft.registry.RegistryKey<World> worldKey, boolean coopBonus) {
			this.worldKey = worldKey;
			this.coopBonus = coopBonus;
		}
	}
}
