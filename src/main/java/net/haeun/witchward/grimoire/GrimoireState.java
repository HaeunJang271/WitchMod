package net.haeun.witchward.grimoire;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

/**
 * 오버월드에 저장되는 플레이어별 그리모어 수집 기록입니다.
 */
public final class GrimoireState extends PersistentState {
	public static final String KEY = "witch_ward_grimoire";
	private final Map<UUID, GrimoireCollection> players = new HashMap<>();

	/**
	 * 오버월드 저장소에서 그리모어 상태를 가져옵니다.
	 *
	 * @param world 서버 월드
	 * @return 그리모어 상태
	 */
	public static GrimoireState get(ServerWorld world) {
		ServerWorld overworld = world.getServer().getOverworld();
		return overworld.getPersistentStateManager().getOrCreate(GrimoireState::fromNbt, GrimoireState::new, KEY);
	}

	/**
	 * NBT에서 그리모어 상태를 읽습니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 상태
	 */
	public static GrimoireState fromNbt(NbtCompound nbt) {
		GrimoireState state = new GrimoireState();
		if (nbt == null) {
			WitchWardMod.LOGGER.warn("Grimoire NBT was null; starting with empty collections");
			return state;
		}
		NbtList list = nbt.getList("players", NbtElement.COMPOUND_TYPE);
		for (int i = 0; i < list.size(); i++) {
			NbtCompound entry = list.getCompound(i);
			if (!entry.containsUuid("uuid")) {
				WitchWardMod.LOGGER.warn("Skipped grimoire entry {} because uuid was missing", i);
				continue;
			}
			GrimoireCollection collection = new GrimoireCollection();
			collection.replaceAll(readIds(entry.getList("runes", NbtElement.STRING_TYPE)), readIds(entry.getList("tarot", NbtElement.STRING_TYPE)));
			state.players.put(entry.getUuid("uuid"), collection);
		}
		return state;
	}

	/**
	 * 플레이어 수집 기록을 반환합니다. 없으면 새로 만듭니다.
	 *
	 * @param playerId 플레이어 UUID
	 * @return 수집 기록
	 */
	public GrimoireCollection collection(UUID playerId) {
		return players.computeIfAbsent(playerId, id -> {
			markDirty();
			return new GrimoireCollection();
		});
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		NbtList list = new NbtList();
		for (Map.Entry<UUID, GrimoireCollection> entry : players.entrySet()) {
			NbtCompound compound = new NbtCompound();
			compound.putUuid("uuid", entry.getKey());
			compound.put("runes", writeIds(entry.getValue().runes()));
			compound.put("tarot", writeIds(entry.getValue().tarot()));
			list.add(compound);
		}
		nbt.put("players", list);
		return nbt;
	}

	private static NbtList writeIds(Iterable<String> ids) {
		NbtList list = new NbtList();
		for (String id : ids) {
			list.add(NbtString.of(id));
		}
		return list;
	}

	private static java.util.List<String> readIds(NbtList list) {
		java.util.ArrayList<String> ids = new java.util.ArrayList<>();
		for (int i = 0; i < list.size(); i++) {
			ids.add(list.getString(i));
		}
		return ids;
	}
}
