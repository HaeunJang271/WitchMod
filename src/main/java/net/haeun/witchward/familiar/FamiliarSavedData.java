package net.haeun.witchward.familiar;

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
 * 오버월드에 저장되는 플레이어별 사역마 계약입니다.
 */
public final class FamiliarSavedData extends PersistentState {
	public static final String KEY = "witch_ward_familiars";
	private final Map<UUID, FamiliarBond> bonds = new HashMap<>();

	/**
	 * 오버월드 저장소에서 계약 기록을 가져옵니다.
	 *
	 * @param world 서버 월드
	 * @return 계약 저장소
	 */
	public static FamiliarSavedData get(ServerWorld world) {
		ServerWorld overworld = world.getServer().getOverworld();
		return overworld.getPersistentStateManager().getOrCreate(FamiliarSavedData::fromNbt, FamiliarSavedData::new, KEY);
	}

	/**
	 * NBT에서 계약 기록을 읽습니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 저장소
	 */
	public static FamiliarSavedData fromNbt(NbtCompound nbt) {
		FamiliarSavedData data = new FamiliarSavedData();
		if (nbt == null) {
			WitchWardMod.LOGGER.warn("Familiar NBT was null; starting with empty bonds");
			return data;
		}
		NbtList list = nbt.getList("players", NbtElement.COMPOUND_TYPE);
		for (int i = 0; i < list.size(); i++) {
			NbtCompound entry = list.getCompound(i);
			if (!entry.containsUuid("owner")) {
				WitchWardMod.LOGGER.warn("Skipped familiar entry {} because owner uuid was missing", i);
				continue;
			}
			FamiliarBond bond = FamiliarBond.fromNbt(entry);
			if (bond == null) {
				WitchWardMod.LOGGER.warn("Skipped familiar entry {} because familiar uuid was missing", i);
				continue;
			}
			data.bonds.put(entry.getUuid("owner"), bond);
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
		markDirty();
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		NbtList list = new NbtList();
		for (Map.Entry<UUID, FamiliarBond> entry : bonds.entrySet()) {
			NbtCompound compound = entry.getValue().toNbt();
			compound.putUuid("owner", entry.getKey());
			list.add(compound);
		}
		nbt.put("players", list);
		return nbt;
	}
}
