package net.haeun.witchward.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.haeun.witchward.ward.NaturalSpawnTracker;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;

/**
 * 자연 스폰 여부를 기록하기 위한 Mixin입니다.
 * 실제 차단은 Fabric {@code ServerEntityEvents}에서 수행합니다.
 */
@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
	/**
	 * 초기화 시점에 스폰 원인을 저장합니다.
	 *
	 * @param world 월드
	 * @param difficulty 난이도
	 * @param spawnReason 스폰 원인
	 * @param entityData 엔티티 데이터
	 * @param entityNbt 엔티티 NBT
	 * @param cir 콜백
	 */
	@Inject(method = "initialize", at = @At("HEAD"))
	private void witchward$rememberSpawnReason(
			ServerWorldAccess world,
			LocalDifficulty difficulty,
			SpawnReason spawnReason,
			@Nullable EntityData entityData,
			@Nullable NbtCompound entityNbt,
			CallbackInfoReturnable<EntityData> cir
	) {
		NaturalSpawnTracker.remember((MobEntity) (Object) this, spawnReason);
	}
}
