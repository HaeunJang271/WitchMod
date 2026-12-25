package net.haeun.witchward.enchantment;

import net.haeun.witchward.item.EclipseScytheItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 일식의 낫에만 붙는 인챈트입니다.
 */
public class ScytheEnchantment extends Enchantment {
	private final int maxLevel;
	private final int basePower;
	private final int powerPerLevel;
	private final float meleeDamagePerLevel;

	/**
	 * 낫 전용 인챈트를 생성합니다.
	 *
	 * @param rarity 희귀도
	 * @param maxLevel 최대 레벨
	 * @param basePower 1레벨에 필요한 마법 부여 세기
	 * @param powerPerLevel 레벨마다 늘어나는 세기
	 * @param meleeDamagePerLevel 레벨당 근접 피해 증가량
	 */
	public ScytheEnchantment(Rarity rarity, int maxLevel, int basePower, int powerPerLevel, float meleeDamagePerLevel) {
		super(rarity, EnchantmentCategory.WEAPON, new EquipmentSlot[] {EquipmentSlot.MAINHAND});
		this.maxLevel = maxLevel;
		this.basePower = basePower;
		this.powerPerLevel = powerPerLevel;
		this.meleeDamagePerLevel = meleeDamagePerLevel;
	}

	@Override
	public int getMinCost(int level) {
		return basePower + (level - 1) * powerPerLevel;
	}

	@Override
	public int getMaxCost(int level) {
		return getMinCost(level) + 25;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public float getDamageBonus(int level, MobType group) {
		return meleeDamagePerLevel * level;
	}

	/**
	 * 마법 부여대에서 일반 검에는 나오지 않게 합니다.
	 *
	 * @param stack 대상 아이템
	 * @return 일식의 낫이면 true
	 */
	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return canEnchant(stack);
	}

	@Override
	public boolean canEnchant(ItemStack stack) {
		return stack.getItem() instanceof EclipseScytheItem;
	}
}
