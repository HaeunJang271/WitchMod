package net.haeun.witchward.anomaly;

import java.util.Iterator;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.advancement.WitchAdvancements;
import net.haeun.witchward.config.WitchWardConfig;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.guide.GuideTracker;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * 오버월드 이변 이벤트의 예고, 웨이브, 실패, 보상을 관리합니다.
 */
public final class AnomalyManager {
	private static AnomalyManager instance;

	private final ServerWorld world;
	private final WardStoneTracker tracker;
	private final AnomalyAnnouncer announcer;
	private final AnomalySpawner spawner;
	private final AnomalyOutcomes outcomes;
	private final AnomalyBossBar bossBar;
	private final AnomalySavedData data;

	private AnomalyManager(ServerWorld world, WardStoneTracker tracker) {
		this.world = world;
		this.tracker = tracker;
		this.announcer = new AnomalyAnnouncer();
		this.spawner = new AnomalySpawner(tracker);
		this.outcomes = new AnomalyOutcomes(tracker);
		this.bossBar = new AnomalyBossBar();
		this.data = world.getPersistentStateManager().getOrCreate(AnomalySavedData::fromNbt, AnomalySavedData::new, AnomalyConstants.STATE_ID);
	}

	/**
	 * 오버월드용 매니저를 반환합니다.
	 *
	 * @param world 서버 월드
	 * @return 이변 매니저
	 */
	public static AnomalyManager get(ServerWorld world) {
		ServerWorld overworld = world.getRegistryKey() == World.OVERWORLD ? world : world.getServer().getOverworld();
		if (instance == null || instance.world != overworld) {
			instance = new AnomalyManager(overworld, WardStoneTracker.getInstance());
		}
		return instance;
	}

	/**
	 * 월드 언로드 시 런타임 참조를 비웁니다.
	 *
	 * @param world 언로드된 월드
	 */
	public static void onWorldUnload(ServerWorld world) {
		if (instance != null && instance.world == world) {
			instance.bossBar.clear();
			instance = null;
		}
	}

	/**
	 * 서버 틱마다 이변 상태를 진행합니다.
	 */
	public void tick() {
		WitchWardConfig config = WitchWardConfig.get();
		if (config.anomalyEnabled && AnomalyRules.shouldStartNaturally(
				world.getTime(),
				world.getTimeOfDay(),
				data.getLastStartedGameTime(),
				data.getPhase() == AnomalyPhase.IDLE,
				!world.getPlayers().isEmpty(),
				config.anomalyCycleTicks()
		)) {
			startWarning();
		}
		if (data.getPhase() == AnomalyPhase.WARNING) {
			tickWarning();
		} else if (data.getPhase() == AnomalyPhase.WAVE) {
			tickWave();
		}
	}

	/**
	 * 명령어로 예고를 즉시 시작합니다.
	 *
	 * @return 시작에 성공하면 true
	 */
	public boolean startByCommand() {
		if (data.getPhase() != AnomalyPhase.IDLE) {
			return false;
		}
		startWarning();
		return true;
	}

	/**
	 * 진행 중인 이변을 중단합니다.
	 *
	 * @return 중단했으면 true
	 */
	public boolean stopByCommand() {
		if (data.getPhase() == AnomalyPhase.IDLE) {
			return false;
		}
		outcomes.discardAnomalyMobs(world);
		bossBar.clear();
		data.resetRuntime();
		AnomalyWeather.clearStorm(world);
		announcer.announceStopped(world);
		return true;
	}

	/**
	 * 접속한 플레이어에게 보스바를 다시 보여 줍니다.
	 *
	 * @param player 플레이어
	 */
	public void onPlayerJoin(ServerPlayerEntity player) {
		if (player.getWorld() == world && data.getPhase() != AnomalyPhase.IDLE) {
			data.getParticipantIds().add(player.getUuid());
			data.markDirty();
			bossBar.show(world);
			bossBar.addPlayer(player);
		}
	}

	/**
	 * 현재 이변 단계를 반환합니다.
	 *
	 * @return 단계
	 */
	public AnomalyPhase getPhase() {
		return data.getPhase();
	}

	/**
	 * 마지막 이변 시작 게임 시간을 반환합니다.
	 *
	 * @return 시작 시간, 없으면 음수
	 */
	public long getLastStartedGameTime() {
		return data.getLastStartedGameTime();
	}

	/**
	 * 현재 이변/결계 상태 텍스트를 만듭니다.
	 *
	 * @return 상태 메시지
	 */
	public Text createStatusText() {
		return Text.translatable(
				"command.witch_ward.status",
				data.getPhase().name(),
				data.getWarningTicksRemaining(),
				data.getCurrentWave(),
				countLivingMobs(),
				tracker.getActiveStones(world).size(),
				tracker.getLoadedStones(world).size()
		);
	}

	private void startWarning() {
		data.resetRuntime();
		data.setPhase(AnomalyPhase.WARNING);
		data.setWarningTicksRemaining(AnomalyConstants.WARNING_TICKS);
		data.setLastStartedGameTime(world.getTime());
		data.setGreater(MoonPhaseHelper.isNewMoonNight(world));
		rememberParticipants();
		bossBar.show(world);
		AnomalyWeather.startStorm(world);
		announcer.announceWarning(world, data.isGreater());
		WitchWardMod.LOGGER.info("Anomaly warning started at game time {} greater={}", world.getTime(), data.isGreater());
	}

	private void tickWarning() {
		rememberParticipants();
		int remaining = data.getWarningTicksRemaining() - 1;
		data.setWarningTicksRemaining(remaining);
		bossBar.update(
				world,
				Text.translatable("bossbar.witch_ward.anomaly.warning", remaining / 20),
				remaining,
				AnomalyConstants.WARNING_TICKS
		);
		if (remaining <= 0) {
			beginWave(1);
		}
	}

	private void beginWave(int wave) {
		if (!tracker.hasActiveWard(world)) {
			failDefense();
			return;
		}
		int count = MoonPhaseRules.anomalyCount(
				AnomalyRules.mobCount(Math.max(1, world.getPlayers().size()), wave),
				data.isGreater()
		);
		AnomalySpawnResult spawned = spawner.spawnWave(world, wave, count, data.isGreater());
		if (spawned.isEmpty()) {
			failDefense();
			return;
		}
		data.setPhase(AnomalyPhase.WAVE);
		data.setCurrentWave(wave);
		AnomalyWeather.startStorm(world);
		AnomalyWeather.strikeVisualLightning(world, spawned.getPositions());
		data.setWaveMobTotal(spawned.getMobIds().size());
		data.getMobIds().clear();
		data.getMobIds().addAll(spawned.getMobIds());
		data.markDirty();
		announcer.announceWave(world, wave, spawned.getPositions());
		WitchWardMod.LOGGER.info("Anomaly wave {} spawned {} mobs", wave, spawned.getMobIds().size());
	}

	private void tickWave() {
		rememberParticipants();
		if (!tracker.hasActiveWard(world)) {
			failDefense();
			return;
		}
		pruneDeadMobs();
		int remaining = countLivingMobs();
		bossBar.update(
				world,
				Text.translatable("bossbar.witch_ward.anomaly.wave", data.getCurrentWave(), remaining),
				remaining,
				Math.max(1, data.getWaveMobTotal())
		);
		if (remaining > 0) {
			return;
		}
		if (data.getCurrentWave() < AnomalyConstants.WAVE_COUNT) {
			beginWave(data.getCurrentWave() + 1);
			return;
		}
		completeEvent();
	}

	private void failDefense() {
		outcomes.discardAnomalyMobs(world);
		outcomes.applyVillageDarkness(world);
		bossBar.clear();
		data.resetRuntime();
		AnomalyWeather.clearStorm(world);
		announcer.announceFailure(world);
		WitchWardMod.LOGGER.info("Anomaly defense failed");
	}

	private void completeEvent() {
		bossBar.clear();
		outcomes.rewardParticipants(world, data.getParticipantIds(), data.isGreater());
		WitchAdvancements.grantParticipants(world, data.getParticipantIds(), "anomaly_clear");
		for (ServerPlayerEntity player : world.getPlayers()) {
			if (data.getParticipantIds().contains(player.getUuid())) {
				GuideTracker.complete(player, GuideTask.CLEAR_ANOMALY);
			}
		}
		announcer.announceVictory(world);
		data.resetRuntime();
		AnomalyWeather.clearStorm(world);
		WitchWardMod.LOGGER.info("Anomaly cleared");
	}

	private void rememberParticipants() {
		for (ServerPlayerEntity player : world.getPlayers()) {
			data.getParticipantIds().add(player.getUuid());
		}
		data.markDirty();
	}

	private void pruneDeadMobs() {
		Iterator<UUID> iterator = data.getMobIds().iterator();
		boolean changed = false;
		while (iterator.hasNext()) {
			Entity entity = world.getEntity(iterator.next());
			if (entity == null || !entity.isAlive()) {
				iterator.remove();
				changed = true;
			}
		}
		if (changed) {
			data.markDirty();
		}
	}

	private int countLivingMobs() {
		int remaining = 0;
		for (UUID id : data.getMobIds()) {
			Entity entity = world.getEntity(id);
			if (entity != null && entity.isAlive()) {
				remaining++;
			}
		}
		return remaining;
	}
}
