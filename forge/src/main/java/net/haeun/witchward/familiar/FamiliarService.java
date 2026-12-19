package net.haeun.witchward.familiar;

import java.util.Set;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 사역마 소환, 텔레포트, 종류 전환, 재소환을 처리합니다.
 */
public final class FamiliarService {
	private FamiliarService() {
	}

	/**
	 * 계약서 우클릭으로 사역마를 부르거나 옆으로 옮깁니다.
	 *
	 * @param player 주인
	 * @param stack 계약서
	 */
	public static void summonOrRecall(ServerPlayer player, ItemStack stack) {
		ServerLevel world = player.serverLevel();
		FamiliarSavedData data = FamiliarSavedData.get(world);
		FamiliarBond bond = data.bond(player.getUUID());
		FamiliarKind kind = FamiliarInventory.kindOf(stack);
		if (bond != null && FamiliarRules.needsMoonDew(bond.dead())) {
			resummon(player, stack, data, bond, kind);
			return;
		}
		FamiliarEntity existing = findLiving(player, bond);
		if (existing != null) {
			teleportToOwner(existing, player);
			player.displayClientMessage(Component.translatable("message.witch_ward.familiar.recalled"), true);
			WitchWardMod.LOGGER.info("Recalled familiar {} for {}", existing.getUUID(), player.getName().getString());
			return;
		}
		spawnNew(player, stack, data, kind, false);
	}

	/**
	 * Shift+우클릭으로 계약서와 사역마 종류를 바꿉니다.
	 *
	 * @param player 주인
	 * @param stack 계약서
	 */
	public static void toggleKind(ServerPlayer player, ItemStack stack) {
		FamiliarKind next = FamiliarInventory.kindOf(stack).toggle();
		FamiliarInventory.setKind(stack, next);
		ServerLevel world = player.serverLevel();
		FamiliarSavedData data = FamiliarSavedData.get(world);
		FamiliarBond bond = data.bond(player.getUUID());
		if (bond != null) {
			bond.setKind(next);
			data.put(player.getUUID(), bond);
			FamiliarEntity existing = findLiving(player, bond);
			if (existing != null) {
				existing.setKind(next);
			}
		}
		player.displayClientMessage(Component.translatable("message.witch_ward.familiar.toggled", Component.translatable(kindKey(next))), true);
		WitchWardMod.LOGGER.info("Toggled familiar kind to {} for {}", next.id(), player.getName().getString());
	}

	/**
	 * 사역마가 쓰러졌음을 기록합니다.
	 *
	 * @param familiar 쓰러진 사역마
	 */
	public static void markDead(FamiliarEntity familiar) {
		if (!(familiar.level() instanceof ServerLevel world) || familiar.getOwnerUUID() == null) {
			return;
		}
		FamiliarSavedData data = FamiliarSavedData.get(world);
		FamiliarBond bond = data.bond(familiar.getOwnerUUID());
		if (bond == null) {
			bond = new FamiliarBond(familiar.getUUID(), familiar.getKind(), true);
		} else {
			bond.setDead(true);
			bond.setKind(familiar.getKind());
		}
		data.put(familiar.getOwnerUUID(), bond);
		WitchWardMod.LOGGER.info("Familiar {} died for owner {}", familiar.getUUID(), familiar.getOwnerUUID());
	}

	/**
	 * 저장된 계약과 다른 중복 사역마를 지웁니다.
	 *
	 * @param familiar 검사할 사역마
	 * @return 중복이라 지웠으면 true
	 */
	public static boolean discardIfDuplicate(FamiliarEntity familiar) {
		if (!(familiar.level() instanceof ServerLevel world) || familiar.getOwnerUUID() == null) {
			return false;
		}
		FamiliarBond bond = FamiliarSavedData.get(world).bond(familiar.getOwnerUUID());
		if (bond == null || bond.dead() || bond.familiarId() == null) {
			return false;
		}
		if (bond.familiarId().equals(familiar.getUUID())) {
			return false;
		}
		familiar.discard();
		WitchWardMod.LOGGER.info("Discarded duplicate familiar {} for owner {}", familiar.getUUID(), familiar.getOwnerUUID());
		return true;
	}

	private static void resummon(
			ServerPlayer player,
			ItemStack stack,
			FamiliarSavedData data,
			FamiliarBond bond,
			FamiliarKind kind
	) {
		if (!FamiliarInventory.hasMoonDew(player)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.familiar.need_dew"), true);
			return;
		}
		if (!FamiliarInventory.consumeMoonDew(player)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.familiar.need_dew"), true);
			WitchWardMod.LOGGER.warn("Moon dew consume failed for {}", player.getName().getString());
			return;
		}
		FamiliarKind chosen = bond.kind() == null ? kind : bond.kind();
		if (stack.hasTag() && stack.getTag().contains(FamiliarRules.KIND_KEY)) {
			chosen = kind;
		}
		spawnNew(player, stack, data, chosen, true);
	}

	private static void spawnNew(
			ServerPlayer player,
			ItemStack stack,
			FamiliarSavedData data,
			FamiliarKind kind,
			boolean revived
	) {
		ServerLevel world = player.serverLevel();
		FamiliarEntity familiar = ModEntities.FAMILIAR.create(world);
		if (familiar == null) {
			WitchWardMod.LOGGER.error("Failed to create familiar entity for {}", player.getName().getString());
			player.displayClientMessage(Component.translatable("message.witch_ward.familiar.failed"), true);
			return;
		}
		BlockPos pos = player.blockPosition();
		familiar.setKind(kind);
		double spawnY = kind == FamiliarKind.OWL ? FamiliarOwlFlight.hoverY(familiar, player) : player.getY();
		familiar.moveTo(player.getX() + 1.0D, spawnY, player.getZ(), player.getYRot(), 0.0F);
		familiar.setTame(true);
		familiar.tame(player);
		familiar.setPersistenceRequired();
		familiar.setOrderedToSit(false);
		world.addFreshEntity(familiar);
		data.put(player.getUUID(), new FamiliarBond(familiar.getUUID(), kind, false));
		FamiliarInventory.setKind(stack, kind);
		String key = revived ? "message.witch_ward.familiar.revived" : "message.witch_ward.familiar.summoned";
		player.displayClientMessage(Component.translatable(key, Component.translatable(kindKey(kind))), true);
		WitchWardMod.LOGGER.info("Spawned {} familiar {} for {} at {}", kind.id(), familiar.getUUID(), player.getName().getString(), pos);
	}

	private static FamiliarEntity findLiving(ServerPlayer player, FamiliarBond bond) {
		if (bond == null || bond.familiarId() == null || bond.dead()) {
			return scanOwner(player);
		}
		for (ServerLevel world : player.getServer().getAllLevels()) {
			Entity entity = world.getEntity(bond.familiarId());
			if (entity instanceof FamiliarEntity familiar && familiar.isAlive()) {
				return familiar;
			}
		}
		return scanOwner(player);
	}

	private static FamiliarEntity scanOwner(ServerPlayer player) {
		UUID ownerId = player.getUUID();
		for (ServerLevel world : player.getServer().getAllLevels()) {
			for (Entity entity : world.getAllEntities()) {
				if (entity instanceof FamiliarEntity familiar && familiar.isAlive() && ownerId.equals(familiar.getOwnerUUID())) {
					return familiar;
				}
			}
		}
		return null;
	}

	private static void teleportToOwner(FamiliarEntity familiar, Player player) {
		if (!(player.level() instanceof ServerLevel dest)) {
			return;
		}
		double y = familiar.isCat() ? player.getY() : FamiliarOwlFlight.hoverY(familiar, player);
		if (familiar.level() == dest) {
			familiar.teleportTo(player.getX() + 1.0D, y, player.getZ());
			familiar.getNavigation().stop();
			return;
		}
		boolean moved = familiar.teleportTo(dest, player.getX() + 1.0D, y, player.getZ(), Set.of(), player.getYRot(), 0.0F);
		if (!moved) {
			WitchWardMod.LOGGER.warn("Cross-dimension familiar teleport failed for {}", player.getName().getString());
		}
	}

	private static String kindKey(FamiliarKind kind) {
		return kind == FamiliarKind.OWL ? "familiar.witch_ward.owl" : "familiar.witch_ward.cat";
	}
}
