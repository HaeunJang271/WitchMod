package net.haeun.witchward.anomaly;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.PersistentState;

/**
 * 오버월드 단위로 이변 진행 상태를 저장합니다.
 */
public final class AnomalySavedData extends PersistentState {
	private AnomalyPhase phase = AnomalyPhase.IDLE;
	private int warningTicksRemaining;
	private int currentWave;
	private int waveMobTotal;
	private long lastStartedGameTime = -1L;
	private boolean greater;
	private final Set<UUID> mobIds = new HashSet<>();
	private final Set<UUID> participantIds = new HashSet<>();

	/**
	 * NBT에서 상태를 복원합니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 상태
	 */
	public static AnomalySavedData fromNbt(NbtCompound nbt) {
		AnomalySavedData data = new AnomalySavedData();
		data.phase = AnomalyPhase.fromName(nbt.getString("phase"));
		data.warningTicksRemaining = nbt.getInt("warningTicksRemaining");
		data.currentWave = nbt.getInt("currentWave");
		data.waveMobTotal = nbt.getInt("waveMobTotal");
		data.lastStartedGameTime = nbt.contains("lastStartedGameTime") ? nbt.getLong("lastStartedGameTime") : -1L;
		data.greater = nbt.getBoolean("greater");
		readUuids(nbt.getList("mobs", NbtElement.COMPOUND_TYPE), data.mobIds);
		readUuids(nbt.getList("participants", NbtElement.COMPOUND_TYPE), data.participantIds);
		return data;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putString("phase", phase.name());
		nbt.putInt("warningTicksRemaining", warningTicksRemaining);
		nbt.putInt("currentWave", currentWave);
		nbt.putInt("waveMobTotal", waveMobTotal);
		nbt.putLong("lastStartedGameTime", lastStartedGameTime);
		nbt.putBoolean("greater", greater);
		nbt.put("mobs", writeUuids(mobIds));
		nbt.put("participants", writeUuids(participantIds));
		return nbt;
	}

	/** @return 현재 단계 */
	public AnomalyPhase getPhase() {
		return phase;
	}

	/** @param phase 새 단계 */
	public void setPhase(AnomalyPhase phase) {
		this.phase = phase;
		markDirty();
	}

	/** @return 남은 예고 틱 */
	public int getWarningTicksRemaining() {
		return warningTicksRemaining;
	}

	/** @param warningTicksRemaining 남은 예고 틱 */
	public void setWarningTicksRemaining(int warningTicksRemaining) {
		this.warningTicksRemaining = warningTicksRemaining;
		markDirty();
	}

	/** @return 현재 웨이브 */
	public int getCurrentWave() {
		return currentWave;
	}

	/** @param currentWave 현재 웨이브 */
	public void setCurrentWave(int currentWave) {
		this.currentWave = currentWave;
		markDirty();
	}

	/** @return 현재 웨이브 총 마릿수 */
	public int getWaveMobTotal() {
		return waveMobTotal;
	}

	/** @param waveMobTotal 현재 웨이브 총 마릿수 */
	public void setWaveMobTotal(int waveMobTotal) {
		this.waveMobTotal = waveMobTotal;
		markDirty();
	}

	/** @return 마지막 시작 게임 시간 */
	public long getLastStartedGameTime() {
		return lastStartedGameTime;
	}

	/** @param lastStartedGameTime 마지막 시작 게임 시간 */
	public void setLastStartedGameTime(long lastStartedGameTime) {
		this.lastStartedGameTime = lastStartedGameTime;
		markDirty();
	}

	/** @return 추적 중인 이변 몹 UUID */
	public Set<UUID> getMobIds() {
		return mobIds;
	}

	/** @return 참가 플레이어 UUID */
	public Set<UUID> getParticipantIds() {
		return participantIds;
	}

	/**
	 * 그믐달 대이변인지 반환합니다.
	 *
	 * @return 대이변이면 true
	 */
	public boolean isGreater() {
		return greater;
	}

	/**
	 * 대이변 여부를 저장합니다.
	 *
	 * @param greater 대이변이면 true
	 */
	public void setGreater(boolean greater) {
		this.greater = greater;
		markDirty();
	}

	/**
	 * 진행 상태를 대기 상태로 되돌립니다.
	 */
	public void resetRuntime() {
		phase = AnomalyPhase.IDLE;
		warningTicksRemaining = 0;
		currentWave = 0;
		waveMobTotal = 0;
		greater = false;
		mobIds.clear();
		participantIds.clear();
		markDirty();
	}

	private static void readUuids(NbtList list, Set<UUID> target) {
		target.clear();
		for (int i = 0; i < list.size(); i++) {
			NbtCompound entry = list.getCompound(i);
			if (entry.containsUuid("id")) {
				target.add(entry.getUuid("id"));
			}
		}
	}

	private static NbtList writeUuids(Set<UUID> ids) {
		NbtList list = new NbtList();
		for (UUID id : ids) {
			NbtCompound entry = new NbtCompound();
			entry.putUuid("id", id);
			list.add(entry);
		}
		return list;
	}
}
