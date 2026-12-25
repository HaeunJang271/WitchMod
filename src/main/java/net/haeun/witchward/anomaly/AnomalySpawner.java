package net.haeun.witchward.anomaly;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EliteMobRules;
import net.haeun.witchward.entity.MidBossRules;
import net.haeun.witchward.registry.ModEntities;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

/**
 * 활성 결계석 바깥 지표면에 이변 몹을 소환합니다.
 */
public final class AnomalySpawner {
	private static final EntityType<?>[] WAVE_ONE = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.ZOMBIE};
	private static final EntityType<?>[] WAVE_TWO = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.WITCH};

	private final WardStoneTracker tracker;

	/**
	 * 소환기를 생성합니다.
	 *
	 * @param tracker 결계석 추적기
	 */
	public AnomalySpawner(WardStoneTracker tracker) {
		this.tracker = tracker;
	}

	/**
	 * 지정한 웨이브의 몹을 소환합니다.
	 *
	 * @param world 오버월드
	 * @param wave 웨이브 번호
	 * @param count 소환 수
	 * @return 소환 결과
	 */
	public AnomalySpawnResult spawnWave(ServerWorld world, int wave, int count) {
		return spawnWave(world, wave, count, false);
	}

	/**
	 * 지정한 웨이브의 몹을 소환합니다.
	 *
	 * @param world 오버월드
	 * @param wave 웨이브 번호
	 * @param count 소환 수
	 * @param greater 대이변이면 체력을 올립니다
	 * @return 소환 결과
	 */
	public AnomalySpawnResult spawnWave(ServerWorld world, int wave, int count, boolean greater) {
		AnomalySpawnResult result = new AnomalySpawnResult();
		List<BlockPos> anchors = tracker.getActiveStones(world);
		if (anchors.isEmpty()) {
			WitchWardMod.LOGGER.warn("Skipped anomaly spawn because no active ward stone was found");
			return result;
		}
		EntityType<?>[] pool = wave >= 2 ? WAVE_TWO : WAVE_ONE;
		Random random = world.getRandom();
		for (int i = 0; i < count; i++) {
			BlockPos anchor = anchors.get(i % anchors.size());
			BlockPos spawnPos = findSpawnPos(world, anchor, random);
			if (spawnPos == null) {
				WitchWardMod.LOGGER.warn("Could not find anomaly spawn position around {}", anchor);
				continue;
			}
			MobEntity mob = createMob(world, pool[i % pool.length], spawnPos, greater);
			if (mob == null) {
				continue;
			}
			world.spawnEntity(mob);
			result.add(mob.getUuid(), spawnPos);
			WitchWardMod.LOGGER.info("Spawned anomaly mob {} at {}", mob.getType(), spawnPos);
		}
		spawnAcolytes(world, anchors.get(0), random, result, EliteMobRules.acolyteCount(wave, greater), greater);
		spawnMidBoss(world, anchors.get(0), random, result, wave);
		if (wave >= AnomalyConstants.WAVE_COUNT) {
			spawnBoss(world, anchors.get(0), random, result);
		}
		return result;
	}

	private void spawnAcolytes(ServerWorld world, BlockPos anchor, Random random, AnomalySpawnResult result, int count, boolean greater) {
		for (int i = 0; i < count; i++) {
			BlockPos spawnPos = findSpawnPos(world, anchor, random);
			MobEntity acolyte = spawnPos == null ? null : createMob(world, ModEntities.VOID_ACOLYTE, spawnPos, greater);
			if (acolyte == null) {
				WitchWardMod.LOGGER.warn("Could not add a void acolyte around {}", anchor);
				continue;
			}
			acolyte.setCustomName(Text.translatable("entity.witch_ward.void_acolyte").formatted(Formatting.LIGHT_PURPLE));
			world.spawnEntity(acolyte);
			result.add(acolyte.getUuid(), spawnPos);
		}
	}

	private void spawnMidBoss(ServerWorld world, BlockPos anchor, Random random, AnomalySpawnResult result, int wave) {
		if (wave != MidBossRules.WRAITH_WAVE && wave != MidBossRules.GOLEM_WAVE) {
			return;
		}
		BlockPos spawnPos = findSpawnPos(world, anchor, random);
		if (spawnPos == null) {
			WitchWardMod.LOGGER.warn("Could not find anomaly mid boss spawn position around {}", anchor);
			return;
		}
		MobEntity boss = AnomalyMidBosses.spawn(world, spawnPos, wave);
		if (boss != null) {
			result.add(boss.getUuid(), spawnPos);
		}
	}

	private void spawnBoss(ServerWorld world, BlockPos anchor, Random random, AnomalySpawnResult result) {
		BlockPos spawnPos = findSpawnPos(world, anchor, random);
		if (spawnPos == null) {
			WitchWardMod.LOGGER.warn("Could not find rift guardian spawn position around {}", anchor);
			return;
		}
		MobEntity boss = AnomalyBoss.spawn(world, spawnPos);
		if (boss != null) {
			result.add(boss.getUuid(), spawnPos);
		}
	}

	private BlockPos findSpawnPos(ServerWorld world, BlockPos anchor, Random random) {
		for (int attempt = 0; attempt < AnomalyConstants.SPAWN_ATTEMPTS; attempt++) {
			double angle = random.nextDouble() * Math.PI * 2.0D;
			int distance = AnomalyConstants.SPAWN_RADIUS_MIN
					+ random.nextInt(AnomalyConstants.SPAWN_RADIUS_MAX - AnomalyConstants.SPAWN_RADIUS_MIN + 1);
			int x = anchor.getX() + (int) Math.round(Math.cos(angle) * distance);
			int z = anchor.getZ() + (int) Math.round(Math.sin(angle) * distance);
			if (!world.isChunkLoaded(x >> 4, z >> 4)) {
				continue;
			}
			BlockPos pos = findSurfacePos(world, x, z);
			if (pos != null) {
				return pos;
			}
		}
		return null;
	}

	private BlockPos findSurfacePos(ServerWorld world, int x, int z) {
		int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
		BlockPos feet = new BlockPos(x, topY, z);
		if (!world.getBlockState(feet).isAir()) {
			feet = feet.up();
		}
		BlockPos ground = feet.down();
		BlockState groundState = world.getBlockState(ground);
		boolean valid = AnomalyRules.isSurfaceSpawn(
				world.isSkyVisible(feet),
				world.getBlockState(feet).isAir(),
				world.getBlockState(feet.up()).isAir(),
				groundState.isSideSolidFullSquare(world, ground, Direction.UP),
				!world.getFluidState(feet).isEmpty() || !groundState.getFluidState().isEmpty(),
				feet.getY(),
				world.getSeaLevel()
		);
		return valid ? feet : null;
	}

	private MobEntity createMob(ServerWorld world, EntityType<?> type, BlockPos pos, boolean greater) {
		if (!(type.create(world) instanceof MobEntity mob)) {
			WitchWardMod.LOGGER.warn("Failed to create anomaly mob {}", type);
			return null;
		}
		mob.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.random.nextFloat() * 360.0F, 0.0F);
		mob.initialize(world, world.getLocalDifficulty(pos), SpawnReason.EVENT, null, null);
		mob.setPersistent();
		AnomalyMobTags.mark(mob);
		markVisible(mob);
		if (greater) {
			empower(mob);
		}
		return mob;
	}

	private static void empower(MobEntity mob) {
		var attribute = mob.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH);
		if (attribute == null) {
			WitchWardMod.LOGGER.warn("Could not empower anomaly mob {} because max health was missing", mob.getType());
			return;
		}
		float boosted = net.haeun.witchward.moon.MoonPhaseRules.anomalyHealth(mob.getMaxHealth(), true);
		attribute.setBaseValue(boosted);
		mob.setHealth(mob.getMaxHealth());
	}

	private static void markVisible(MobEntity mob) {
		mob.setCustomName(Text.translatable("entity.witch_ward.anomaly_mob").formatted(Formatting.LIGHT_PURPLE));
		mob.setCustomNameVisible(true);
		mob.setGlowing(true);
	}
}
