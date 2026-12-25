package net.haeun.witchward.ritual;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BiomeBossKind;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 제단 의식 레시피 등록소입니다.
 * 이후 단계에서 {@link #register(AltarRitual)}만 호출하면 새 의식을 추가할 수 있습니다.
 */
public final class AltarRitualRegistry {
	private static final List<AltarRitual> RITUALS = new ArrayList<>();

	private AltarRitualRegistry() {
	}

	/**
	 * 기본 의식과 점술 도구 의식을 등록합니다.
	 */
	public static void registerDefaults() {
		register(new SimpleAltarRitual(
				"ward_recharge",
				List.of(ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD),
				"message.witch_ward.ritual.ward_recharge",
				AltarRitualEffects::chargeNearestWard
		));
		register(new SimpleAltarRitual(
				"night_purify",
				List.of(Items.AMETHYST_SHARD, ModItems.WATER_SHARD),
				"message.witch_ward.ritual.night_purify",
				AltarRitualEffects::purifyNight
		));
		register(new SimpleAltarRitual(
				"element_cycle",
				List.of(Items.AMETHYST_SHARD, Items.REDSTONE),
				"message.witch_ward.ritual.element_cycle",
				AltarRitualEffects::cycleElement
		));
		register(new SimpleAltarRitual(
				"rune_stone",
				List.of(ModItems.AIR_SHARD, ModItems.EARTH_SHARD, Items.AMETHYST_SHARD),
				"message.witch_ward.ritual.rune_stone",
				AltarRitualEffects::craftRuneStone
		));
		register(new SimpleAltarRitual(
				"tarot_deck",
				List.of(Items.PAPER, Items.AMETHYST_SHARD, Items.GOLD_NUGGET, ModItems.WATER_SHARD),
				"message.witch_ward.ritual.tarot_deck",
				AltarRitualEffects::craftTarotDeck
		));
		register(new SimpleAltarRitual(
				"witch_broom",
				List.of(Items.STICK, Items.WHEAT, ModItems.AIR_SHARD, Items.AMETHYST_SHARD),
				"message.witch_ward.ritual.witch_broom",
				AltarRitualEffects::craftWitchBroom
		));
		register(new SimpleAltarRitual(
				"nyx_charm",
				List.of(ModItems.NIGHT_HERB, ModItems.MOON_DEW, Items.AMETHYST_SHARD, Items.GOLD_NUGGET),
				"message.witch_ward.ritual.nyx_charm",
				AltarRitualEffects::craftNyxCharm
		));
		register(new SimpleAltarRitual(
				"moonlight_purify",
				List.of(ModItems.MOON_DEW, ModItems.NIGHT_HERB),
				"message.witch_ward.ritual.moonlight_purify",
				AltarRitualEffects::purifyMoonlight
		));
		register(new SimpleAltarRitual(
				"essence_extract",
				List.of(ModItems.NIGHT_HERB, ModItems.MOON_DEW, Items.AMETHYST_SHARD),
				"message.witch_ward.ritual.essence_extract",
				AltarRitualEffects::extractEssence
		));
		register(new SimpleAltarRitual(
				"anomaly_calm",
				List.of(ModItems.MOON_DEW, ModItems.MOON_DEW, ModItems.NIGHT_HERB, ModItems.NIGHT_HERB),
				"message.witch_ward.ritual.anomaly_calm",
				AltarRitualEffects::calmAnomaly
		));
		register(new SimpleAltarRitual(
				"greater_elemental_wand",
				List.of(ModItems.ELEMENTAL_WAND, ModItems.FIRE_SHARD, ModItems.WATER_SHARD, Items.DIAMOND),
				"message.witch_ward.ritual.greater_elemental_wand",
				AltarRitualEffects::craftGreaterWand
		));
		registerSummon(BiomeBossKind.MIRE, ModItems.MIRE_TOTEM);
		registerSummon(BiomeBossKind.BOREAL, ModItems.FROST_CROWN);
		registerSummon(BiomeBossKind.SOLAR, ModItems.SUN_SCARAB);
		WitchWardMod.LOGGER.info("Registered {} altar rituals", RITUALS.size());
	}

	private static void registerSummon(BiomeBossKind kind, Item offering) {
		register(new SimpleAltarRitual(
				kind.ritualId(),
				List.of(offering),
				"message.witch_ward.ritual." + kind.ritualId(),
				(world, pos, player) -> BossSummoning.trySummon(world, pos, player, kind)
		));
	}

	/**
	 * 의식을 등록합니다.
	 *
	 * @param ritual 의식
	 */
	public static void register(AltarRitual ritual) {
		if (ritual == null) {
			WitchWardMod.LOGGER.warn("Skipped registering a null altar ritual");
			return;
		}
		RITUALS.add(ritual);
	}

	/**
	 * 올려진 아이템과 일치하는 의식을 찾습니다.
	 *
	 * @param offered 제단 아이템
	 * @return 일치하는 의식
	 */
	public static Optional<AltarRitual> findMatch(List<Item> offered) {
		List<String> offeredIds = offered.stream().map(item -> BuiltInRegistries.ITEM.getKey(item).toString()).toList();
		for (AltarRitual ritual : RITUALS) {
			List<String> requiredIds = ritual.ingredients().stream()
					.map(item -> BuiltInRegistries.ITEM.getKey(item).toString())
					.toList();
			if (AltarRitualMatcher.matches(offeredIds, requiredIds)) {
				return Optional.of(ritual);
			}
		}
		return Optional.empty();
	}

	/**
	 * 등록된 의식 목록을 반환합니다.
	 *
	 * @return 읽기 전용 목록
	 */
	public static List<AltarRitual> all() {
		return List.copyOf(RITUALS);
	}
}
