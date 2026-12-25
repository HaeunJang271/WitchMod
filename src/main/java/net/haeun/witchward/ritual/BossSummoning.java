package net.haeun.witchward.ritual;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BiomeBossEntity;
import net.haeun.witchward.entity.BiomeBossKind;
import net.haeun.witchward.entity.BiomeBossRules;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;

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
	public static boolean trySummon(ServerWorld world, BlockPos pos, ServerPlayerEntity player, BiomeBossKind kind) {
		if (world.getDifficulty() == Difficulty.PEACEFUL) {
			return fail(player, Text.translatable("message.witch_ward.boss.peaceful"));
		}
		if (!world.getBiome(pos).isIn(kind.biomes())) {
			return fail(player, Text.translatable("message.witch_ward.boss.wrong_biome." + kind.bossId()));
		}
		if (hasBossNearby(world, pos)) {
			return fail(player, Text.translatable("message.witch_ward.boss.already_here"));
		}
		Vec3d spot = findSpot(world, pos, kind.type());
		if (spot == null) {
			return fail(player, Text.translatable("message.witch_ward.boss.no_space"));
		}
		BiomeBossEntity boss = kind.type().create(world);
		if (boss == null) {
			WitchWardMod.LOGGER.warn("Failed to create biome boss {}", kind.bossId());
			return false;
		}
		boss.refreshPositionAndAngles(spot.x, spot.y, spot.z, player.getYaw() + 180.0F, 0.0F);
		boss.initialize(world, world.getLocalDifficulty(boss.getBlockPos()), SpawnReason.MOB_SUMMONED, null, null);
		boss.setPersistent();
		world.spawnEntity(boss);
		playArrival(world, spot);
		for (ServerPlayerEntity nearby : boss.playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
			nearby.sendMessage(Text.translatable("message.witch_ward.boss.awaken." + kind.bossId()), false);
		}
		WitchWardMod.LOGGER.info("{} summoned {} at {}", player.getName().getString(), kind.bossId(), spot);
		return true;
	}

	private static boolean fail(ServerPlayerEntity player, Text reason) {
		player.sendMessage(reason, true);
		return false;
	}

	private static boolean hasBossNearby(ServerWorld world, BlockPos pos) {
		return !world.getEntitiesByClass(
				BiomeBossEntity.class,
				new net.minecraft.util.math.Box(pos).expand(BiomeBossRules.FOLLOW_RANGE),
				BiomeBossEntity::isAlive
		).isEmpty();
	}

	@Nullable
	private static Vec3d findSpot(ServerWorld world, BlockPos pos, EntityType<?> type) {
		for (int[] offset : OFFSETS) {
			for (int dy = 0; dy <= VERTICAL_RANGE; dy++) {
				double x = pos.getX() + 0.5D + offset[0];
				double y = pos.getY() + dy;
				double z = pos.getZ() + 0.5D + offset[1];
				if (world.isSpaceEmpty(type.createSimpleBoundingBox(x, y, z))) {
					return new Vec3d(x, y, z);
				}
			}
		}
		return null;
	}

	private static void playArrival(ServerWorld world, Vec3d spot) {
		LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
		if (lightning != null) {
			lightning.refreshPositionAfterTeleport(spot);
			lightning.setCosmetic(true);
			world.spawnEntity(lightning);
		}
		world.spawnParticles(ParticleTypes.EXPLOSION, spot.x, spot.y + 1.5D, spot.z, 6, 1.0D, 1.0D, 1.0D, 0.0D);
		world.playSound(null, BlockPos.ofFloored(spot), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.0F, 1.2F);
	}
}
