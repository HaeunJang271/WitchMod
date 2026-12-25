package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.enchantment.ScytheEnchantment;
import net.haeun.witchward.item.EclipseScytheRules;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Witch Ward 인챈트 등록소입니다.
 */
public final class ModEnchantments {
	public static final Enchantment ECLIPSE_EDGE = register(
			"eclipse_edge",
			new ScytheEnchantment(Enchantment.Rarity.UNCOMMON, 5, 5, 9, EclipseScytheRules.EDGE_DAMAGE_PER_LEVEL)
	);
	public static final Enchantment CRESCENT_REACH = register(
			"crescent_reach",
			new ScytheEnchantment(Enchantment.Rarity.RARE, 3, 12, 10, 0.0F)
	);
	public static final Enchantment UMBRA_SIPHON = register(
			"umbra_siphon",
			new ScytheEnchantment(Enchantment.Rarity.RARE, 2, 15, 12, 0.0F)
	);

	private ModEnchantments() {
	}

	/**
	 * 정적 필드 초기화를 통해 인챈트를 등록합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward enchantments");
	}

	private static Enchantment register(String path, Enchantment enchantment) {
		return Registry.register(Registries.ENCHANTMENT, WitchWardMod.id(path), enchantment);
	}
}
