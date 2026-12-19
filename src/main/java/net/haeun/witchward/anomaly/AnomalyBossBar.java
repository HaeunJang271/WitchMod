package net.haeun.witchward.anomaly;

import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * 이변 진행 상황을 보여 주는 서버 보스바입니다.
 */
public final class AnomalyBossBar {
	private ServerBossBar bossBar;

	/**
	 * 오버월드 플레이어에게 보스바를 표시합니다.
	 *
	 * @param world 오버월드
	 */
	public void show(ServerWorld world) {
		if (bossBar == null) {
			bossBar = new ServerBossBar(
					Text.translatable("bossbar.witch_ward.anomaly"),
					BossBar.Color.PURPLE,
					BossBar.Style.PROGRESS
			);
		}
		for (ServerPlayerEntity player : world.getPlayers()) {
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
	public void update(ServerWorld world, Text name, int remaining, int total) {
		show(world);
		bossBar.setName(name);
		bossBar.setPercent(AnomalyRules.progress(remaining, total));
	}

	/**
	 * 특정 플레이어에게 보스바를 추가합니다.
	 *
	 * @param player 플레이어
	 */
	public void addPlayer(ServerPlayerEntity player) {
		if (bossBar != null) {
			bossBar.addPlayer(player);
		}
	}

	/**
	 * 보스바를 숨기고 참조를 비웁니다.
	 */
	public void clear() {
		if (bossBar != null) {
			bossBar.clearPlayers();
			bossBar.setVisible(false);
			bossBar = null;
		}
	}
}
