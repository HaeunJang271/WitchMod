package net.haeun.witchward.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.haeun.witchward.item.VenomBladeItem;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 바닐라가 치명타로 판정한 순간에만 수렁의 독검 회복을 적용합니다.
 */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerCritMixin {
	/**
	 * 치명타 입자를 보낼 때 독검 회복을 처리합니다.
	 *
	 * @param target 맞은 대상
	 * @param ci 콜백
	 */
	@Inject(method = "addCritParticles", at = @At("HEAD"))
	private void witchward$healOnCrit(Entity target, CallbackInfo ci) {
		VenomBladeItem.onCriticalHit((ServerPlayerEntity) (Object) this);
	}
}
