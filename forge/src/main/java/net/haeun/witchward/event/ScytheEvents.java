package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.EclipseScytheSiphon;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 일식의 낫 처치 효과를 사망 이벤트에 연결합니다.
 */
public final class ScytheEvents {
	/**
	 * 사망 이벤트를 등록합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward scythe events");
	}

	/**
	 * 다른 모드가 사망을 취소하지 않았을 때만 처치 효과를 적용합니다.
	 *
	 * @param event 사망 이벤트
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLivingDeath(LivingDeathEvent event) {
		EclipseScytheSiphon.onDeath(event.getEntity(), event.getSource());
	}
}
