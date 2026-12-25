package net.haeun.witchward.gear;

import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.item.BossGearRules;
import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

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
	public static void tick(Player player) {
		if (player == null || player.level().isClientSide || !WitchGearRules.shouldTick(player.tickCount)) {
			return;
		}
		if (wearsChest(player)) {
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
			if (player.isOnFire()) {
				player.clearFire();
			}
		}
		if (wearsCrown(player) && NightRules.isNight(player.level().getDayTime())) {
			player.addEffect(new MobEffectInstance(
					MobEffects.NIGHT_VISION, WitchGearRules.NIGHT_VISION_TICKS, 0, true, false, true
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
	public static float scaleIncomingDamage(Player player, DamageSource source, float amount) {
		int pieces = (wearsChest(player) ? 1 : 0) + (wearsCrown(player) ? 1 : 0);
		if (pieces == 0 || source == null) {
			return amount;
		}
		return BossGearRules.bossDamageTaken(amount, pieces, WitchDamage.isBoss(source.getEntity()) || WitchDamage.isBoss(source.getDirectEntity()));
	}

	private static boolean wearsChest(Player player) {
		return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ECLIPSE_SUN_ARMOR);
	}

	private static boolean wearsCrown(Player player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ECLIPSE_SUN_CROWN);
	}
}
