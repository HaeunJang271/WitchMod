package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightRules;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.ServerWorldAccess;

/**
 * 신규 몹 4종의 자연 스폰 조건과 바이옴 연결입니다.
 * 바이옴 목록은 {@code data/witch_ward/tags/worldgen/biome}의 태그로 바꿀 수 있습니다.
 */
public final class ModSpawns {
	private ModSpawns() {
	}

	/**
	 * 스폰 규칙과 바이옴 스폰을 등록합니다.
	 */
	public static void register() {
		add(ModEntities.CINDER_IMP, "cinder_lands", 25, 1, 3);
		add(ModEntities.SWAMP_WIDOW, "mire_lands", 20, 1, 1);
		add(ModEntities.FROST_REVENANT, "frost_lands", 20, 1, 1);
		add(ModEntities.VOID_ACOLYTE, "void_lands", 15, 1, 1);
		WitchWardMod.LOGGER.info("Registered Witch Ward natural spawns");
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
			EntityType<? extends HostileEntity> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random
	) {
		boolean night = !world.getDimension().hasSkyLight() || NightRules.isNight(world.toServerWorld().getTimeOfDay());
		return night && HostileEntity.canSpawnInDark(type, world, reason, pos, random);
	}

	private static <T extends HostileEntity> void add(EntityType<T> type, String biomeTag, int weight, int min, int max) {
		SpawnRestriction.register(type, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModSpawns::canSpawn);
		BiomeModifications.addSpawn(
				BiomeSelectors.tag(TagKey.of(RegistryKeys.BIOME, WitchWardMod.id(biomeTag))), SpawnGroup.MONSTER, type, weight, min, max
		);
	}
}
