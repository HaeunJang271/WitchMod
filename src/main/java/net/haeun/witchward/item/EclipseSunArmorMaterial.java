package net.haeun.witchward.item;

import net.haeun.witchward.registry.ModItems;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/**
 * 네더라이트보다 한 단계 단단한 태양일식 장비 재질입니다.
 */
public final class EclipseSunArmorMaterial implements ArmorMaterial {
	public static final EclipseSunArmorMaterial INSTANCE = new EclipseSunArmorMaterial();

	private static final int DURABILITY_MULTIPLIER = 42;

	private EclipseSunArmorMaterial() {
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
			case HELMET, BOOTS -> 4;
			case LEGGINGS -> 7;
			case CHESTPLATE -> 9;
		};
	}

	@Override
	public int getEnchantability() {
		return 18;
	}

	@Override
	public SoundEvent getEquipSound() {
		return SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return Ingredient.ofItems(ModItems.ECLIPSE_SHARD, Items.GOLD_INGOT);
	}

	@Override
	public String getName() {
		return "eclipse_sun";
	}

	@Override
	public float getToughness() {
		return 3.5F;
	}

	@Override
	public float getKnockbackResistance() {
		return 0.1F;
	}
}
