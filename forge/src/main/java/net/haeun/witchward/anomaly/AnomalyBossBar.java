package net.haeun.witchward.anomaly;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;

/**
 * 이변 진행 상황을 보여 주는 서버 보스바입니다.
 */
public final class AnomalyBossBar {
	private ServerBossEvent bossBar;

	/**
	 * 오버월드 플레이어에게 보스바를 표시합니다.
	 *
	 * @param world 오버월드
	 */
	public void show(ServerLevel world) {
		if (bossBar == null) {
			bossBar = new ServerBossEvent(
					Component.translatable("bossbar.witch_ward.anomaly"),
					BossEvent.BossBarColor.PURPLE,
					BossEvent.BossBarOverlay.PROGRESS
			);
		}
		for (ServerPlayer player : world.players()) {
			bossBar.addPlayer(player);
		}
		bossBar.setVisible(true);
	}

	/**
	 * 보스바 이름과 진행도를 갱신합니다.
	 *
	 * @param world 오버월드
	 * @param name 표시 이름
	 * @param remaining 남은 값
	 * @param total 전체 값
	 */
	public void update(ServerLevel world, Component name, int remaining, int total) {
		show(world);
		bossBar.setName(name);
		bossBar.setProgress(AnomalyRules.progress(remaining, total));
	}

	/**
	 * 특정 플레이어에게 보스바를 추가합니다.
	 *
	 * @param player 플레이어
	 */
	public void addPlayer(ServerPlayer player) {
		if (bossBar != null) {
			bossBar.addPlayer(player);
		}
	}

	/**
	 * 보스바를 숨기고 참조를 비웁니다.
	 */
	public void clear() {
		if (bossBar != null) {
			bossBar.removeAllPlayers();
			bossBar.setVisible(false);
			bossBar = null;
		}
	}
}
