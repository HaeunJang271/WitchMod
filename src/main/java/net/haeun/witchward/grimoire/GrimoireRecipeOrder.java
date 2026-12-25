package net.haeun.witchward.grimoire;

import java.util.Comparator;
import java.util.List;

/**
 * 그리모어 조합법 탭에서 결과 아이템을 보여 주는 순서입니다.
 */
public final class GrimoireRecipeOrder {
	/** 앞에 보여 줄 핵심 아이템입니다. 목록에 없는 아이템은 뒤에 이름순으로 붙습니다. */
	private static final List<String> FEATURED = List.of(
			"astral_scythe",
			"eclipse_scythe",
			"eclipse_sun_crown",
			"eclipse_sun_armor",
			"venom_grimoire_blade",
			"boreal_staff",
			"mire_totem",
			"frost_crown",
			"sun_scarab",
			"greater_elemental_wand",
			"elemental_wand",
			"grimoire",
			"altar",
			"ward_stone",
			"recall_lantern",
			"witch_hat",
			"witch_cloak",
			"witch_boots",
			"familiar_contract",
			"ritual_chalk",
			"witch_cauldron",
			"incense_burner",
			"reading_table",
			"fire_shard",
			"water_shard",
			"air_shard",
			"earth_shard"
	);

	private GrimoireRecipeOrder() {
	}

	/**
	 * 핵심 아이템을 먼저, 나머지를 이름순으로 정렬합니다.
	 *
	 * @return 아이템 경로 비교자
	 */
	public static Comparator<String> comparator() {
		return Comparator.<String>comparingInt(path -> {
			int index = FEATURED.indexOf(path);
			return index < 0 ? FEATURED.size() : index;
		}).thenComparing(Comparator.naturalOrder());
	}
}
