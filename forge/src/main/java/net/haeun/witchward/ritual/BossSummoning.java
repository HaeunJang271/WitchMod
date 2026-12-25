package net.haeun.witchward.ritual;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BiomeBossEntity;
import net.haeun.witchward.entity.BiomeBossKind;
import net.haeun.witchward.entity.BiomeBossRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 소환 아이템과 제단 의식이 함께 쓰는 바이옴 보스 소환 절차입니다.
 */
public final class BossSummoning {
	private static final int[][] OFFSETS = {{0, 0}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}, {4, 4}, {-4, 4}, {4, -4}, {-4, -4}};
	private static final int VERTICAL_RANGE = 3;

	private BossSummoning() {
	}

	/**
	 * 조건을 확인하고 보스를 소환합니다. 실패하면 이유를 알려 주고 재료를 쓰지 않습니다.
	 *
	 * @param world 서버 월드
	 * @param pos 소환 기준 위치
	 * @param player 소환한 플레이어
	 * @param kind 보스 종류
	 * @return 소환했으면 true
	 */
	public static boolean trySummon(ServerLevel world, BlockPos pos, ServerPlayer player, BiomeBossKind kind) {
		if (world.getDifficulty() == Difficulty.PEACEFUL) {
			return fail(player, Component.translatable("message.witch_ward.boss.peaceful"));
		}
		if (!world.getBiome(pos).is(kind.biomes())) {
			return fail(player, Component.translatable("message.witch_ward.boss.wrong_biome." + kind.bossId()));
		}
		if (hasBossNearby(world, pos)) {
			return fail(player, Component.translatable("message.witch_ward.boss.already_here"));
		}
		Vec3 spot = findSpot(world, pos, kind.type());
		if (spot == null) {
			return fail(player, Component.translatable("message.witch_ward.boss.no_space"));
		}
		BiomeBossEntity boss = kind.type().create(world);
		if (boss == null) {
			WitchWardMod.LOGGER.warn("Failed to create biome boss {}", kind.bossId());
			return false;
		}
		boss.moveTo(spot.x, spot.y, spot.z, player.getYRot() + 180.0F, 0.0F);
		boss.finalizeSpawn(world, world.getCurrentDifficultyAt(boss.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
		boss.setPersistenceRequired();
		world.addFreshEntity(boss);
		playArrival(world, spot);
		for (ServerPlayer nearby : boss.playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
			nearby.displayClientMessage(Component.translatable("message.witch_ward.boss.awaken." + kind.bossId()), false);
		}
		WitchWardMod.LOGGER.info("{} summoned {} at {}", player.getName().getString(), kind.bossId(), spot);
		return true;
	}

	private static boolean fail(ServerPlayer player, Component reason) {
		player.displayClientMessage(reason, true);
		return false;
	}

	private static boolean hasBossNearby(ServerLevel world, BlockPos pos) {
		return !world.getEntitiesOfClass(
				BiomeBossEntity.class,
				new AABB(pos).inflate(BiomeBossRules.FOLLOW_RANGE),
				BiomeBossEntity::isAlive
		).isEmpty();
	}

	@Nullable
	private static Vec3 findSpot(ServerLevel world, BlockPos pos, EntityType<?> type) {
		for (int[] offset : OFFSETS) {
			for (int dy = 0; dy <= VERTICAL_RANGE; dy++) {
				double x = pos.getX() + 0.5D + offset[0];
				double y = pos.getY() + dy;
				double z = pos.getZ() + 0.5D + offset[1];
				if (world.noCollision(type.getAABB(x, y, z))) {
					return new Vec3(x, y, z);
				}
			}
		}
		return null;
	}

	private static void playArrival(ServerLevel world, Vec3 spot) {
		LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world);
		if (lightning != null) {
			lightning.moveTo(spot);
			lightning.setVisualOnly(true);
			world.addFreshEntity(lightning);
		}
		world.sendParticles(ParticleTypes.EXPLOSION, spot.x, spot.y + 1.5D, spot.z, 6, 1.0D, 1.0D, 1.0D, 0.0D);
		world.playSound(null, BlockPos.containing(spot), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.2F);
	}
}
