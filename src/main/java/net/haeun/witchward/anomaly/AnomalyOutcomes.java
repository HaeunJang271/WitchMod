package net.haeun.witchward.anomaly;

import java.util.Set;
import java.util.UUID;

import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardProtection;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * 이변 실패 페널티와 클리어 보상을 처리합니다.
 */
public final class AnomalyOutcomes {
	private final WardStoneTracker tracker;

	/**
	 * 결과 처리기를 생성합니다.
	 *
	 * @param tracker 결계석 추적기
	 */
	public AnomalyOutcomes(WardStoneTracker tracker) {
		this.tracker = tracker;
	}

	/**
	 * 이변 몹을 모두 제거합니다.
	 *
	 * @param world 오버월드
	 */
	public void discardAnomalyMobs(ServerWorld world) {
		for (Entity entity : world.iterateEntities()) {
			if (AnomalyMobTags.isAnomalyMob(entity)) {
				entity.discard();
			}
		}
	}

	/**
	 * 마을 주변 플레이어에게 짧은 어둠을 부여합니다.
	 *
	 * @param world 오버월드
	 */
	public void applyVillageDarkness(ServerWorld world) {
		for (ServerPlayerEntity player : world.getPlayers()) {
			if (isNearVillage(world, player)) {
				player.addStatusEffect(new StatusEffectInstance(
						StatusEffects.DARKNESS,
						AnomalyConstants.DARKNESS_TICKS,
						0,
						false,
						true,
						true
				));
			}
		}
	}

	/**
	 * 참가 플레이어에게 파편과 경험치를 지급합니다.
	 *
	 * @param world 오버월드
	 * @param participantIds 참가자 UUID
	 */
	public void rewardParticipants(ServerWorld world, Set<UUID> participantIds) {
		rewardParticipants(world, participantIds, false);
	}

	/**
	 * 참가 플레이어에게 파편과 경험치를 지급합니다.
	 *
	 * @param world 오버월드
	 * @param participantIds 참가자 UUID
	 * @param doubled 보상을 2배로 줄지
	 */
	public void rewardParticipants(ServerWorld world, Set<UUID> participantIds, boolean doubled) {
		Item[] shards = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
		int shardCount = doubled ? AnomalyConstants.REWARD_SHARD_COUNT * 2 : AnomalyConstants.REWARD_SHARD_COUNT;
		int experience = doubled ? AnomalyConstants.REWARD_EXPERIENCE * 2 : AnomalyConstants.REWARD_EXPERIENCE;
		for (ServerPlayerEntity player : world.getPlayers()) {
			if (!participantIds.contains(player.getUuid())) {
				continue;
			}
			for (int i = 0; i < shardCount; i++) {
				Item shard = shards[world.random.nextInt(shards.length)];
				player.getInventory().offerOrDrop(new ItemStack(shard));
			}
			player.addExperience(experience);
		}
	}

	private boolean isNearVillage(ServerWorld world, ServerPlayerEntity player) {
		Set<BlockPos> stones = tracker.getLoadedStones(world);
		if (stones.isEmpty()) {
			return true;
		}
		for (BlockPos pos : stones) {
			if (WardProtection.isInside(
					pos.getX(),
					pos.getY(),
					pos.getZ(),
					player.getX(),
					player.getY(),
					player.getZ(),
					AnomalyConstants.VILLAGE_RADIUS
			)) {
				return true;
			}
		}
		return false;
	}
}
