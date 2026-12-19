package net.haeun.witchward.item;

import net.haeun.witchward.registry.ModItems;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/**
 * 가죽보다 단단하고 철과 비슷한 방어력을 가진 마녀 장비 재질입니다.
 */
public final class WitchArmorMaterial implements ArmorMaterial {
	public static final WitchArmorMaterial INSTANCE = new WitchArmorMaterial();

	private static final int DURABILITY_MULTIPLIER = 25;

	private WitchArmorMaterial() {
	}

	@Override
	public int getDurability(ArmorItem.Type type) {
		int base = switch (type) {
			case HELMET -> 11;
			case CHESTPLATE -> 16;
			case LEGGINGS -> 15;
			case BOOTS -> 13;
		};
		return base * DURABILITY_MULTIPLIER;
	}

	@Override
	public int getProtection(ArmorItem.Type type) {
		return switch (type) {
			case HELMET, BOOTS -> 2;
			case LEGGINGS -> 5;
			case CHESTPLATE -> 6;
		};
	}

	@Override
	public int getEnchantability() {
		return 12;
	}

	@Override
	public SoundEvent getEquipSound() {
		return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return Ingredient.ofItems(ModItems.MOON_DEW, Items.PURPLE_WOOL);
	}

	@Override
	public String getName() {
		return "witch";
	}

	@Override
	public float getToughness() {
		return 0.0F;
	}

	@Override
	public float getKnockbackResistance() {
		return 0.0F;
	}
}
