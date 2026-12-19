package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightHarvest;
import net.haeun.witchward.nyx.NyxBlessing;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 밤 탐험 재료와 닉스 가호 이벤트를 등록합니다.
 */
public final class NightEvents {
	/**
	 * 블록 파괴, 유리병 사용, 서버 틱을 등록합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward night exploration events");
	}

	/**
	 * 블록이 부서진 뒤 밤의 허브 드랍을 시도합니다.
	 *
	 * @param event 블록 파괴 이벤트
	 */
	@SubscribeEvent
	public void onBlockBreak(BlockEvent.BreakEvent event) {
		if (event.isCanceled()) {
			return;
		}
		if (event.getLevel() instanceof Level level) {
			NightHarvest.tryDropHerb(level, event.getPlayer(), event.getPos(), event.getState());
		}
	}

	/**
	 * 유리병으로 달빛 이슬을 채집합니다.
	 *
	 * @param event 아이템 우클릭 이벤트
	 */
	@SubscribeEvent
	public void onUseItem(PlayerInteractEvent.RightClickItem event) {
		InteractionResultHolder<ItemStack> result = NightHarvest.tryCollectDew(event.getEntity(), event.getLevel(), event.getHand());
		if (result.getResult().consumesAction()) {
			event.setCanceled(true);
			event.setCancellationResult(result.getResult());
		}
	}

	/**
	 * 서버 틱에서 닉스 가호를 갱신합니다.
	 *
	 * @param event 서버 틱 이벤트
	 */
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
			NyxBlessing.tick(player);
		}
	}
}
