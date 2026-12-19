package net.haeun.witchward.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.familiar.FamiliarRules;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.mob.CreeperEntity;

/**
 * 바닐라 고양이와 같이, 크리퍼가 검은 고양이 사역마를 피하게 합니다.
 */
@Mixin(CreeperEntity.class)
public abstract class CreeperEntityMixin {
	/**
	 * 크리퍼 목표에 고양이 사역마 회피를 추가합니다.
	 *
	 * @param ci 콜백
	 */
	@Inject(method = "initGoals", at = @At("TAIL"))
	private void witchward$fleeCatFamiliar(CallbackInfo ci) {
		CreeperEntity creeper = (CreeperEntity) (Object) this;
		((MobEntityGoalAccessor) creeper).witch_ward$getGoalSelector().add(
				3,
				new FleeEntityGoal<>(
						creeper,
						FamiliarEntity.class,
						FamiliarRules.CREEPER_FLEE_DISTANCE,
						1.0D,
						1.2D,
						entity -> entity instanceof FamiliarEntity familiar && FamiliarRules.scaresCreepers(familiar.isCat())
				)
		);
		WitchWardMod.LOGGER.debug("Added cat familiar flee goal to creeper {}", creeper.getUuid());
	}
}
