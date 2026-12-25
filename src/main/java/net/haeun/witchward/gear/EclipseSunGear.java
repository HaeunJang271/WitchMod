package net.haeun.witchward.gear;

import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.item.BossGearRules;
import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 태양일식 흉갑과 왕관의 착용 효과입니다.
 */
public final class EclipseSunGear {
	private EclipseSunGear() {
	}

	/**
	 * 20틱마다 흉갑의 화염 면역과 왕관의 야간 투시를 갱신합니다.
	 *
	 * @param player 플레이어
	 */
	public static void tick(PlayerEntity player) {
		if (player == null || player.getWorld().isClient || !WitchGearRules.shouldTick(player.age)) {
			return;
		}
		if (wearsChest(player)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
			if (player.isOnFire()) {
				player.extinguish();
			}
		}
		if (wearsCrown(player) && NightRules.isNight(player.getWorld().getTimeOfDay())) {
			player.addStatusEffect(new StatusEffectInstance(
					StatusEffects.NIGHT_VISION, WitchGearRules.NIGHT_VISION_TICKS, 0, true, false, true
			));
		}
	}

	/**
	 * 보스에게 받는 피해를 착용 부위마다 15% 줄입니다.
	 *
	 * @param player 플레이어
	 * @param source 피해 원인
	 * @param amount 원래 피해
	 * @return 보정된 피해
	 */
	public static float scaleIncomingDamage(PlayerEntity player, DamageSource source, float amount) {
		int pieces = (wearsChest(player) ? 1 : 0) + (wearsCrown(player) ? 1 : 0);
		if (pieces == 0 || source == null) {
			return amount;
		}
		return BossGearRules.bossDamageTaken(amount, pieces, WitchDamage.isBoss(source.getAttacker()) || WitchDamage.isBoss(source.getSource()));
	}

	private static boolean wearsChest(PlayerEntity player) {
		return player.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.ECLIPSE_SUN_ARMOR);
	}

	private static boolean wearsCrown(PlayerEntity player) {
		return player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.ECLIPSE_SUN_CROWN);
	}
}
