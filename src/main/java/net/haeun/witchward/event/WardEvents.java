package net.haeun.witchward.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.ward.NaturalSpawnTracker;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.server.world.ServerWorld;

/**
 * 결계 관련 Fabric 이벤트를 등록합니다.
 * 이후 이변 이벤트 단계에서도 이 클래스에 핸들러를 추가하면 됩니다.
 */
public final class WardEvents {
	private final WardStoneTracker tracker;

	/**
	 * 이벤트 등록기를 생성합니다.
	 *
	 * @param tracker 결계석 추적기
	 */
	public WardEvents(WardStoneTracker tracker) {
		this.tracker = tracker;
	}

	/**
	 * 월드 언로드와 자연 스폰 차단 이벤트를 등록합니다.
	 */
	public void register() {
		ServerWorldEvents.UNLOAD.register((server, world) -> tracker.clear(world));
		ServerEntityEvents.ENTITY_LOAD.register(this::onEntityLoad);
		WitchWardMod.LOGGER.info("Registered Witch Ward events");
	}

	private void onEntityLoad(Entity entity, ServerWorld world) {
		if (AnomalyMobTags.isAnomalyMob(entity)) {
			NaturalSpawnTracker.consumeNatural(entity);
			return;
		}
		if (entity.getType().getSpawnGroup() != SpawnGroup.MONSTER) {
			NaturalSpawnTracker.consumeNatural(entity);
			return;
		}
		if (!NaturalSpawnTracker.consumeNatural(entity)) {
			return;
		}
		if (tracker.isProtected(world, entity.getX(), entity.getY(), entity.getZ())) {
			WitchWardMod.LOGGER.debug("Blocked natural hostile spawn {} at {}", entity.getType(), entity.getBlockPos());
			entity.discard();
		}
	}
}
