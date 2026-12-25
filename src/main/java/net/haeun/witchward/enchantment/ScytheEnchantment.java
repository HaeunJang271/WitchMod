package net.haeun.witchward.enchantment;

import net.haeun.witchward.item.EclipseScytheItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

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
		super(rarity, EnchantmentTarget.WEAPON, new EquipmentSlot[] {EquipmentSlot.MAINHAND});
		this.maxLevel = maxLevel;
		this.basePower = basePower;
		this.powerPerLevel = powerPerLevel;
		this.meleeDamagePerLevel = meleeDamagePerLevel;
	}

	@Override
	public int getMinPower(int level) {
		return basePower + (level - 1) * powerPerLevel;
	}

	@Override
	public int getMaxPower(int level) {
		return getMinPower(level) + 25;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public float getAttackDamage(int level, EntityGroup group) {
		return meleeDamagePerLevel * level;
	}

	@Override
	public boolean isAcceptableItem(ItemStack stack) {
		return stack.getItem() instanceof EclipseScytheItem;
	}
}
