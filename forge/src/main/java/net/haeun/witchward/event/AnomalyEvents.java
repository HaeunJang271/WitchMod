package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyBossDrops;
import net.haeun.witchward.anomaly.AnomalyManager;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.haeun.witchward.command.WitchWardCommands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 이변 이벤트 틱, 접속, 명령어를 등록합니다.
 */
public final class AnomalyEvents {
	/**
	 * 이변 관련 서버 이벤트를 등록합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward anomaly events");
	}

	/**
	 * 오버월드 틱에서 이변을 갱신합니다.
	 *
	 * @param event 월드 틱 이벤트
	 */
	@SubscribeEvent
	public void onWorldTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel world)) {
			return;
		}
		if (world.dimension() == Level.OVERWORLD) {
			AnomalyManager.get(world).tick();
		}
	}

	/**
	 * 월드가 내려가면 이변 상태를 정리합니다.
	 *
	 * @param event 월드 언로드 이벤트
	 */
	@SubscribeEvent
	public void onWorldUnload(LevelEvent.Unload event) {
		if (event.getLevel() instanceof ServerLevel world) {
			AnomalyManager.onWorldUnload(world);
		}
	}

	/**
	 * 플레이어 접속 시 이변 상태를 알립니다.
	 *
	 * @param event 로그인 이벤트
	 */
	@SubscribeEvent
	public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			AnomalyManager.get(player.server.overworld()).onPlayerJoin(player);
		}
	}

	/**
	 * {@code /witchward} 명령어를 등록합니다.
	 *
	 * @param event 명령어 등록 이벤트
	 */
	@SubscribeEvent
	public void onRegisterCommands(RegisterCommandsEvent event) {
		WitchWardCommands.register(event);
	}

	/**
	 * 균열 수호자가 죽으면 일식의 핵을 떨어뜨립니다.
	 *
	 * @param event 사망 이벤트
	 */
	@SubscribeEvent
	public void onLivingDeath(LivingDeathEvent event) {
		AnomalyBossDrops.onDeath(event.getEntity());
	}
}
