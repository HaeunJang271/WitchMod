package net.haeun.witchward.ritual;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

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
	public static void announce(ServerWorld world, BlockPos center, List<ServerPlayerEntity> players) {
		world.playSound(null, center, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0F, 1.2F);
		spawnRing(world, center);
		Text message = Text.translatable("message.witch_ward.coop.synergy");
		for (ServerPlayerEntity player : players) {
			player.sendMessage(message, true);
			player.sendMessage(message, false);
		}
		WitchWardMod.LOGGER.info("Coop synergy started at {} with {} players", center, players.size());
	}

	/**
	 * 참여자에게 무작위 원소 파편 1~2개를 추가로 줍니다.
	 *
	 * @param world 서버 월드
	 * @param players 참여자
	 */
	public static void grantBonusShards(ServerWorld world, List<ServerPlayerEntity> players) {
		for (ServerPlayerEntity player : players) {
			int count = ChalkCircleRules.bonusShardCount(world.random.nextBoolean());
			for (int i = 0; i < count; i++) {
				Item shard = SHARDS[world.random.nextInt(SHARDS.length)];
				player.getInventory().offerOrDrop(new ItemStack(shard));
			}
		}
		WitchWardMod.LOGGER.info("Coop synergy granted bonus shards to {} players", players.size());
	}

	private static void spawnRing(ServerWorld world, BlockPos center) {
		double cx = center.getX() + 0.5D;
		double cy = center.getY() + 0.4D;
		double cz = center.getZ() + 0.5D;
		for (int i = 0; i < ChalkCircleRules.PARTICLE_POINTS; i++) {
			double angle = ChalkCircleRules.ringAngle(i, 0);
			double x = cx + Math.cos(angle) * 2.2D;
			double z = cz + Math.sin(angle) * 2.2D;
			world.spawnParticles(i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.WITCH, x, cy, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
	}
}
