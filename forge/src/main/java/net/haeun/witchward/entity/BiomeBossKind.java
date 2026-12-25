package net.haeun.witchward.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;

/**
 * 소환할 수 있는 바이옴 보스와 소환 조건입니다.
 */
public enum BiomeBossKind {
	MIRE(BiomeBossRules.MATRIARCH_ID, "mire_totem", "mire_lands"),
	BOREAL(BiomeBossRules.MONARCH_ID, "frost_crown", "frost_lands"),
	SOLAR(BiomeBossRules.PHARAOH_ID, "sun_scarab", "sun_lands");

	private final String bossId;
	private final String itemId;
	private final TagKey<Biome> biomes;

	BiomeBossKind(String bossId, String itemId, String biomeTag) {
		this.bossId = bossId;
		this.itemId = itemId;
		this.biomes = TagKey.create(Registries.BIOME, WitchWardMod.id(biomeTag));
	}

	/** @return 보스 엔티티 경로 */
	public String bossId() {
		return bossId;
	}

	/** @return 소환 아이템 경로 */
	public String itemId() {
		return itemId;
	}

	/** @return 소환할 수 있는 바이옴 태그 */
	public TagKey<Biome> biomes() {
		return biomes;
	}

	/** @return 제단 의식 ID */
	public String ritualId() {
		return "summon_" + bossId;
	}

	/** @return 보스 엔티티 타입 */
	public EntityType<? extends BiomeBossEntity> type() {
		return switch (this) {
			case MIRE -> ModEntities.MIRE_MATRIARCH;
			case BOREAL -> ModEntities.BOREAL_MONARCH;
			case SOLAR -> ModEntities.SOLAR_PHARAOH;
		};
	}
}
