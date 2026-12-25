package net.haeun.witchward.registry;

import net.haeun.witchward.night.NightRules;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;

/**
 * 신규 몹 4종의 자연 스폰 조건입니다.
 * 바이옴 연결은 {@code data/witch_ward/forge/biome_modifier}와 바이옴 태그에서 정합니다.
 */
public final class ModSpawns {
	private ModSpawns() {
	}

	/**
	 * 스폰 규칙을 등록합니다.
	 *
	 * @param event 스폰 규칙 등록 이벤트
	 */
	public static void onSpawnPlacement(SpawnPlacementRegisterEvent event) {
		add(event, ModEntities.CINDER_IMP);
		add(event, ModEntities.SWAMP_WIDOW);
		add(event, ModEntities.FROST_REVENANT);
		add(event, ModEntities.VOID_ACOLYTE);
	}

	/**
	 * 오버월드에서는 밤에만, 네더에서는 언제나 어두운 곳에 스폰하게 합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 * @param reason 스폰 원인
	 * @param pos 위치
	 * @param random 난수
	 * @return 스폰할 수 있으면 true
	 */
	public static boolean canSpawn(
			EntityType<? extends Monster> type, ServerLevelAccessor world, MobSpawnType reason, BlockPos pos, RandomSource random
	) {
		boolean night = !world.dimensionType().hasSkyLight() || NightRules.isNight(world.getLevel().getDayTime());
		return night && Monster.checkMonsterSpawnRules(type, world, reason, pos, random);
	}

	private static <T extends Monster> void add(SpawnPlacementRegisterEvent event, EntityType<T> type) {
		event.register(
				type,
				SpawnPlacements.Type.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				ModSpawns::canSpawn,
				SpawnPlacementRegisterEvent.Operation.REPLACE
		);
	}
}
