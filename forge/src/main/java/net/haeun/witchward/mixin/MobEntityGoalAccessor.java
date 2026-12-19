package net.haeun.witchward.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 보호된 목표 선택기를 크리퍼 AI 추가에 쓰기 위한 접근자입니다.
 */
@Mixin(Mob.class)
public interface MobEntityGoalAccessor {
	/**
	 * 몹의 목표 선택기를 반환합니다.
	 *
	 * @return 목표 선택기
	 */
	@Accessor("goalSelector")
	GoalSelector witch_ward$getGoalSelector();
}
