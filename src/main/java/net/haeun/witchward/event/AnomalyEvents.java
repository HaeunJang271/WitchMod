package net.haeun.witchward.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyBossDrops;
import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.command.WitchWardCommands;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

/**
 * 이변 이벤트 틱, 접속, 명령어를 등록합니다.
 */
public final class AnomalyEvents {
	/**
	 * 이변 관련 서버 이벤트를 등록합니다.
	 */
	public void register() {
		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getRegistryKey() == World.OVERWORLD) {
				AnomalyManager.get(world).tick();
			}
		});
		ServerWorldEvents.UNLOAD.register((server, world) -> AnomalyManager.onWorldUnload(world));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			AnomalyManager.get(server.getOverworld()).onPlayerJoin(player);
		});
		ServerLivingEntityEvents.AFTER_DEATH.register(AnomalyBossDrops::onDeath);
		WitchWardCommands.register();
		WitchWardMod.LOGGER.info("Registered Witch Ward anomaly events");
	}
}
