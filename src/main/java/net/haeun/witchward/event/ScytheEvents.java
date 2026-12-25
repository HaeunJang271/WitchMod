package net.haeun.witchward.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.EclipseScytheSiphon;

/**
 * 일식의 낫 처치 효과를 사망 이벤트에 연결합니다.
 */
public final class ScytheEvents {
	/**
	 * 사망 이벤트를 등록합니다.
	 */
	public void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register(EclipseScytheSiphon::onDeath);
		WitchWardMod.LOGGER.info("Registered Witch Ward scythe events");
	}
}
