package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.ritual.ChalkCandleUse;
import net.haeun.witchward.ritual.CoopRitualManager;
import net.haeun.witchward.ritual.CoopRitualStart;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 협동 의식 틱과 월드 언로드를 등록합니다.
 */
public final class RitualEvents {
	/**
	 * 서버 월드 틱에서 진행 중 의식을 갱신합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		ChalkCandleUse.register();
		CoopRitualStart.register();
		WitchWardMod.LOGGER.info("Registered Witch Ward ritual events");
	}

	/**
	 * 서버 월드 틱에서 진행 중인 의식을 갱신합니다.
	 *
	 * @param event 월드 틱 이벤트
	 */
	@SubscribeEvent
	public void onWorldTick(TickEvent.LevelTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel world) {
			CoopRitualManager.tick(world);
		}
	}

	/**
	 * 월드가 내려가면 진행 중인 의식을 정리합니다.
	 *
	 * @param event 월드 언로드 이벤트
	 */
	@SubscribeEvent
	public void onWorldUnload(LevelEvent.Unload event) {
		if (event.getLevel() instanceof ServerLevel world) {
			CoopRitualManager.onWorldUnload(world);
		}
	}
}
