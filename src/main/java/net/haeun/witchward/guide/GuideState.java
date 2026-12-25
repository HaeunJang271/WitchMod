package net.haeun.witchward.guide;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

/**
 * 오버월드에 저장되는 플레이어별 가이드 진행 기록입니다.
 */
public final class GuideState extends PersistentState {
	public static final String KEY = "witch_ward_guide";
	private final Map<UUID, GuideProgress> players = new HashMap<>();

	/**
	 * 오버월드 저장소에서 가이드 상태를 가져옵니다.
	 *
	 * @param world 서버 월드
	 * @return 가이드 상태
	 */
	public static GuideState get(ServerWorld world) {
		ServerWorld overworld = world.getServer().getOverworld();
		return overworld.getPersistentStateManager().getOrCreate(GuideState::fromNbt, GuideState::new, KEY);
	}

	/**
	 * NBT에서 가이드 상태를 읽습니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 상태
	 */
	public static GuideState fromNbt(NbtCompound nbt) {
		GuideState state = new GuideState();
		NbtList list = nbt.getList("players", NbtElement.COMPOUND_TYPE);
		for (int i = 0; i < list.size(); i++) {
			NbtCompound entry = list.getCompound(i);
			if (!entry.containsUuid("uuid")) {
				WitchWardMod.LOGGER.warn("Skipped guide entry {} because uuid was missing", i);
				continue;
			}
			NbtCompound tasks = entry.getCompound("tasks");
			GuideProgress progress = new GuideProgress();
			for (GuideTask task : GuideTask.values()) {
				progress.record(task, tasks.getInt(task.id()));
			}
			state.players.put(entry.getUuid("uuid"), progress);
		}
		return state;
	}

	/**
	 * 플레이어의 진행 기록을 반환합니다. 없으면 새로 만듭니다.
	 *
	 * @param playerId 플레이어 UUID
	 * @return 진행 기록
	 */
	public GuideProgress progress(UUID playerId) {
		return players.computeIfAbsent(playerId, id -> new GuideProgress());
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		NbtList list = new NbtList();
		for (Map.Entry<UUID, GuideProgress> entry : players.entrySet()) {
			NbtCompound tasks = new NbtCompound();
			for (GuideTask task : GuideTask.values()) {
				int value = entry.getValue().value(task);
				if (value > 0) {
					tasks.putInt(task.id(), value);
				}
			}
			NbtCompound compound = new NbtCompound();
			compound.putUuid("uuid", entry.getKey());
			compound.put("tasks", tasks);
			list.add(compound);
		}
		nbt.put("players", list);
		return nbt;
	}
}
