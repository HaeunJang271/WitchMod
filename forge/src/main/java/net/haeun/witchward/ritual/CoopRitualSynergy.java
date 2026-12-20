package net.haeun.witchward.ritual;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 2인 이상 마법진 협동 의식의 연출과 추가 보상입니다.
 */
public final class CoopRitualSynergy {
	private static final Item[] SHARDS = {
			ModItems.FIRE_SHARD,
			ModItems.WATER_SHARD,
			ModItems.AIR_SHARD,
			ModItems.EARTH_SHARD
	};

	private CoopRitualSynergy() {
	}

	/**
	 * 협동 의식 시작 연출을 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param center 중앙
	 * @param players 반경 안 생존 플레이어
	 */
	public static void announce(ServerLevel world, BlockPos center, List<ServerPlayer> players) {
		world.playSound(null, center, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
		spawnRing(world, center);
		Component message = Component.translatable("message.witch_ward.coop.synergy");
		for (ServerPlayer player : players) {
			player.displayClientMessage(message, true);
			player.displayClientMessage(message, false);
		}
		WitchWardMod.LOGGER.info("Coop synergy started at {} with {} players", center, players.size());
	}

	/**
	 * 참여자에게 무작위 원소 파편 1~2개를 추가로 줍니다.
	 *
	 * @param world 서버 월드
	 * @param players 참여자
	 */
	public static void grantBonusShards(ServerLevel world, List<ServerPlayer> players) {
		for (ServerPlayer player : players) {
			int count = ChalkCircleRules.bonusShardCount(world.random.nextBoolean());
			for (int i = 0; i < count; i++) {
				Item shard = SHARDS[world.random.nextInt(SHARDS.length)];
				player.getInventory().placeItemBackInInventory(new ItemStack(shard));
			}
		}
		WitchWardMod.LOGGER.info("Coop synergy granted bonus shards to {} players", players.size());
	}

	private static void spawnRing(ServerLevel world, BlockPos center) {
		double cx = center.getX() + 0.5D;
		double cy = center.getY() + 0.4D;
		double cz = center.getZ() + 0.5D;
		for (int i = 0; i < ChalkCircleRules.PARTICLE_POINTS; i++) {
			double angle = ChalkCircleRules.ringAngle(i, 0);
			double x = cx + Math.cos(angle) * 2.2D;
			double z = cz + Math.sin(angle) * 2.2D;
			world.sendParticles(i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.WITCH, x, cy, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
	}
}
