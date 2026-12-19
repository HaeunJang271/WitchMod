package net.haeun.witchward.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 보호된 점프 입력 값을 빗자루 조종에서 읽기 위한 접근자입니다.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityJumpAccessor {
	/**
	 * 점프 키가 눌려 있는지 반환합니다.
	 *
	 * @return 점프 중이면 true
	 */
	@Accessor("jumping")
	boolean witch_ward$isJumping();
}
