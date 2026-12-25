package net.haeun.witchward.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.gear.EclipseSunGear;
import net.haeun.witchward.gear.WitchGearEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 마녀 망토의 낙하 감쇄와 풀세트 이변 피해 감소를 적용합니다.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityGearMixin {
	/**
	 * 플레이어가 받는 피해를 장비 규칙으로 보정합니다.
	 *
	 * @param amount 수정 대상 피해
	 * @param source 피해 원인
	 * @param originalAmount 원래 피해
	 * @return 보정된 피해
	 */
	@ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
	private float witchward$scaleIncomingDamage(float amount, DamageSource source, float originalAmount) {
		if ((Object) this instanceof Player player) {
			return EclipseSunGear.scaleIncomingDamage(player, source, WitchGearEffects.scaleIncomingDamage(player, source, amount));
		}
		return WitchDamage.scaleAgainstBoss((LivingEntity) (Object) this, source, amount);
	}

	/**
	 * 망토를 입은 플레이어의 낙하 거리를 줄입니다.
	 *
	 * @param fallDistance 수정 대상 낙하 거리
	 * @param originalFallDistance 원래 낙하 거리
	 * @param damageMultiplier 낙하 피해 배율
	 * @param source 피해 원인
	 * @return 보정된 낙하 거리
	 */
	@ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float witchward$scaleFallDistance(
			float fallDistance,
			float originalFallDistance,
			float damageMultiplier,
			DamageSource source
	) {
		if ((Object) this instanceof Player player) {
			return WitchGearEffects.scaleFallDistance(player, fallDistance);
		}
		return fallDistance;
	}
}
