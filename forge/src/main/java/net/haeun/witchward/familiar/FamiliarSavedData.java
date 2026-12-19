package net.haeun.witchward.familiar;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 오버월드에 저장되는 플레이어별 사역마 계약입니다.
 */
public final class FamiliarSavedData extends SavedData {
	public static final String KEY = "witch_ward_familiars";
	private final Map<UUID, FamiliarBond> bonds = new HashMap<>();

	/**
	 * 오버월드 저장소에서 계약 기록을 가져옵니다.
	 *
	 * @param world 서버 월드
	 * @return 계약 저장소
	 */
	public static FamiliarSavedData get(ServerLevel world) {
		ServerLevel overworld = world.getServer().overworld();
		return overworld.getDataStorage().computeIfAbsent(FamiliarSavedData::fromNbt, FamiliarSavedData::new, KEY);
	}

	/**
	 * NBT에서 계약 기록을 읽습니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 저장소
	 */
	public static FamiliarSavedData fromNbt(CompoundTag nbt) {
		FamiliarSavedData data = new FamiliarSavedData();
		if (nbt == null) {
			WitchWardMod.LOGGER.warn("Familiar NBT was null; starting with empty bonds");
			return data;
		}
		ListTag list = nbt.getList("players", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			if (!entry.hasUUID("owner")) {
				WitchWardMod.LOGGER.warn("Skipped familiar entry {} because owner uuid was missing", i);
				continue;
			}
			FamiliarBond bond = FamiliarBond.fromNbt(entry);
			if (bond == null) {
				WitchWardMod.LOGGER.warn("Skipped familiar entry {} because familiar uuid was missing", i);
				continue;
			}
			data.bonds.put(entry.getUUID("owner"), bond);
		}
		return data;
	}

	/**
	 * 플레이어 계약 기록을 반환합니다.
	 *
	 * @param ownerId 주인 UUID
	 * @return 기록, 없으면 null
	 */
	public FamiliarBond bond(UUID ownerId) {
		return bonds.get(ownerId);
	}

	/**
	 * 플레이어 계약 기록을 저장합니다.
	 *
	 * @param ownerId 주인 UUID
	 * @param bond 기록
	 */
	public void put(UUID ownerId, FamiliarBond bond) {
		bonds.put(ownerId, bond);
		setDirty();
	}

	@Override
	public CompoundTag save(CompoundTag nbt) {
		ListTag list = new ListTag();
		for (Map.Entry<UUID, FamiliarBond> entry : bonds.entrySet()) {
			CompoundTag compound = entry.getValue().toNbt();
			compound.putUUID("owner", entry.getKey());
			list.add(compound);
		}
		nbt.put("players", list);
		return nbt;
	}
}
