package net.haeun.witchward.grimoire;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 오버월드에 저장되는 플레이어별 그리모어 수집 기록입니다.
 */
public final class GrimoireState extends SavedData {
	public static final String KEY = "witch_ward_grimoire";
	private final Map<UUID, GrimoireCollection> players = new HashMap<>();

	/**
	 * 오버월드 저장소에서 그리모어 상태를 가져옵니다.
	 *
	 * @param world 서버 월드
	 * @return 그리모어 상태
	 */
	public static GrimoireState get(ServerLevel world) {
		ServerLevel overworld = world.getServer().overworld();
		return overworld.getDataStorage().computeIfAbsent(GrimoireState::fromNbt, GrimoireState::new, KEY);
	}

	/**
	 * NBT에서 그리모어 상태를 읽습니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 상태
	 */
	public static GrimoireState fromNbt(CompoundTag nbt) {
		GrimoireState state = new GrimoireState();
		if (nbt == null) {
			WitchWardMod.LOGGER.warn("Grimoire NBT was null; starting with empty collections");
			return state;
		}
		ListTag list = nbt.getList("players", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			if (!entry.hasUUID("uuid")) {
				WitchWardMod.LOGGER.warn("Skipped grimoire entry {} because uuid was missing", i);
				continue;
			}
			GrimoireCollection collection = new GrimoireCollection();
			collection.replaceAll(readIds(entry.getList("runes", Tag.TAG_STRING)), readIds(entry.getList("tarot", Tag.TAG_STRING)));
			state.players.put(entry.getUUID("uuid"), collection);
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
			setDirty();
			return new GrimoireCollection();
		});
	}

	@Override
	public CompoundTag save(CompoundTag nbt) {
		ListTag list = new ListTag();
		for (Map.Entry<UUID, GrimoireCollection> entry : players.entrySet()) {
			CompoundTag compound = new CompoundTag();
			compound.putUUID("uuid", entry.getKey());
			compound.put("runes", writeIds(entry.getValue().runes()));
			compound.put("tarot", writeIds(entry.getValue().tarot()));
			list.add(compound);
		}
		nbt.put("players", list);
		return nbt;
	}

	private static ListTag writeIds(Iterable<String> ids) {
		ListTag list = new ListTag();
		for (String id : ids) {
			list.add(StringTag.valueOf(id));
		}
		return list;
	}

	private static java.util.List<String> readIds(ListTag list) {
		java.util.ArrayList<String> ids = new java.util.ArrayList<>();
		for (int i = 0; i < list.size(); i++) {
			ids.add(list.getString(i));
		}
		return ids;
	}
}
