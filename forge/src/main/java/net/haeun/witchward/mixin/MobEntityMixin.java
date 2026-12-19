package net.haeun.witchward.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.haeun.witchward.ward.NaturalSpawnTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * 자연 스폰 여부를 기록하기 위한 Mixin입니다.
 * 실제 차단은 Fabric {@code ServerEntityEvents}에서 수행합니다.
 */
@Mixin(Mob.class)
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
	@Inject(method = "finalizeSpawn", at = @At("HEAD"))
	private void witchward$rememberSpawnReason(
			ServerLevelAccessor world,
			DifficultyInstance difficulty,
			MobSpawnType spawnReason,
			@Nullable SpawnGroupData entityData,
			@Nullable CompoundTag entityNbt,
			CallbackInfoReturnable<SpawnGroupData> cir
	) {
		NaturalSpawnTracker.remember((Mob) (Object) this, spawnReason);
	}
}
