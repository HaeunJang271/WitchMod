package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.ward.NaturalSpawnTracker;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 결계 관련 Forge 이벤트를 등록합니다.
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
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward events");
	}

	/**
	 * 서버 월드가 내려가면 결계 추적을 비웁니다.
	 *
	 * @param event 월드 언로드 이벤트
	 */
	@SubscribeEvent
	public void onWorldUnload(LevelEvent.Unload event) {
		if (event.getLevel() instanceof ServerLevel world) {
			tracker.clear(world);
		}
	}

	/**
	 * 자연 스폰된 적대 몹이 결계 안에 있으면 제거합니다.
	 *
	 * @param event 엔티티 입장 이벤트
	 */
	@SubscribeEvent
	public void onEntityJoin(EntityJoinLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel world)) {
			return;
		}
		Entity entity = event.getEntity();
		onEntityLoad(entity, world);
		if (entity.isRemoved()) {
			event.setCanceled(true);
		}
	}

	private void onEntityLoad(Entity entity, ServerLevel world) {
		if (AnomalyMobTags.isAnomalyMob(entity)) {
			NaturalSpawnTracker.consumeNatural(entity);
			return;
		}
		if (entity.getType().getCategory() != MobCategory.MONSTER) {
			NaturalSpawnTracker.consumeNatural(entity);
			return;
		}
		if (!NaturalSpawnTracker.consumeNatural(entity)) {
			return;
		}
		if (tracker.isProtected(world, entity.getX(), entity.getY(), entity.getZ())) {
			WitchWardMod.LOGGER.debug("Blocked natural hostile spawn {} at {}", entity.getType(), entity.blockPosition());
			entity.discard();
		}
	}
}
