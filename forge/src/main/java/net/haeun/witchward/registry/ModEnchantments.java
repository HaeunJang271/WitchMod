package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.enchantment.ScytheEnchantment;
import net.haeun.witchward.item.EclipseScytheRules;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward 인챈트 등록소입니다.
 */
public final class ModEnchantments {
	public static Enchantment ECLIPSE_EDGE;
	public static Enchantment CRESCENT_REACH;
	public static Enchantment UMBRA_SIPHON;

	private ModEnchantments() {
	}

	/**
	 * 인챈트를 등록합니다.
	 *
	 * @param event 레지스트리 이벤트
	 */
	public static void register(RegisterEvent event) {
		event.register(ForgeRegistries.Keys.ENCHANTMENTS, helper -> {
			ECLIPSE_EDGE = new ScytheEnchantment(Enchantment.Rarity.UNCOMMON, 5, 5, 9, EclipseScytheRules.EDGE_DAMAGE_PER_LEVEL);
			CRESCENT_REACH = new ScytheEnchantment(Enchantment.Rarity.RARE, 3, 12, 10, 0.0F);
			UMBRA_SIPHON = new ScytheEnchantment(Enchantment.Rarity.RARE, 2, 15, 12, 0.0F);
			helper.register(WitchWardMod.id("eclipse_edge"), ECLIPSE_EDGE);
			helper.register(WitchWardMod.id("crescent_reach"), CRESCENT_REACH);
			helper.register(WitchWardMod.id("umbra_siphon"), UMBRA_SIPHON);
			WitchWardMod.LOGGER.info("Registered Witch Ward enchantments");
		});
	}
}
