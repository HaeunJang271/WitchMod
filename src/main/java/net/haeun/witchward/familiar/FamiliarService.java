package net.haeun.witchward.familiar;

import java.util.Set;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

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
	public static void summonOrRecall(ServerPlayerEntity player, ItemStack stack) {
		ServerWorld world = player.getServerWorld();
		FamiliarSavedData data = FamiliarSavedData.get(world);
		FamiliarBond bond = data.bond(player.getUuid());
		FamiliarKind kind = FamiliarInventory.kindOf(stack);
		if (bond != null && FamiliarRules.needsMoonDew(bond.dead())) {
			resummon(player, stack, data, bond, kind);
			return;
		}
		FamiliarEntity existing = findLiving(player, bond);
		if (existing != null) {
			teleportToOwner(existing, player);
			player.sendMessage(Text.translatable("message.witch_ward.familiar.recalled"), true);
			WitchWardMod.LOGGER.info("Recalled familiar {} for {}", existing.getUuid(), player.getName().getString());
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
	public static void toggleKind(ServerPlayerEntity player, ItemStack stack) {
		FamiliarKind next = FamiliarInventory.kindOf(stack).toggle();
		FamiliarInventory.setKind(stack, next);
		ServerWorld world = player.getServerWorld();
		FamiliarSavedData data = FamiliarSavedData.get(world);
		FamiliarBond bond = data.bond(player.getUuid());
		if (bond != null) {
			bond.setKind(next);
			data.put(player.getUuid(), bond);
			FamiliarEntity existing = findLiving(player, bond);
			if (existing != null) {
				existing.setKind(next);
			}
		}
		player.sendMessage(Text.translatable("message.witch_ward.familiar.toggled", Text.translatable(kindKey(next))), true);
		WitchWardMod.LOGGER.info("Toggled familiar kind to {} for {}", next.id(), player.getName().getString());
	}

	/**
	 * 사역마가 쓰러졌음을 기록합니다.
	 *
	 * @param familiar 쓰러진 사역마
	 */
	public static void markDead(FamiliarEntity familiar) {
		if (!(familiar.getWorld() instanceof ServerWorld world) || familiar.getOwnerUuid() == null) {
			return;
		}
		FamiliarSavedData data = FamiliarSavedData.get(world);
		FamiliarBond bond = data.bond(familiar.getOwnerUuid());
		if (bond == null) {
			bond = new FamiliarBond(familiar.getUuid(), familiar.getKind(), true);
		} else {
			bond.setDead(true);
			bond.setKind(familiar.getKind());
		}
		data.put(familiar.getOwnerUuid(), bond);
		WitchWardMod.LOGGER.info("Familiar {} died for owner {}", familiar.getUuid(), familiar.getOwnerUuid());
	}

	/**
	 * 저장된 계약과 다른 중복 사역마를 지웁니다.
	 *
	 * @param familiar 검사할 사역마
	 * @return 중복이라 지웠으면 true
	 */
	public static boolean discardIfDuplicate(FamiliarEntity familiar) {
		if (!(familiar.getWorld() instanceof ServerWorld world) || familiar.getOwnerUuid() == null) {
			return false;
		}
		FamiliarBond bond = FamiliarSavedData.get(world).bond(familiar.getOwnerUuid());
		if (bond == null || bond.dead() || bond.familiarId() == null) {
			return false;
		}
		if (bond.familiarId().equals(familiar.getUuid())) {
			return false;
		}
		familiar.discard();
		WitchWardMod.LOGGER.info("Discarded duplicate familiar {} for owner {}", familiar.getUuid(), familiar.getOwnerUuid());
		return true;
	}

	private static void resummon(
			ServerPlayerEntity player,
			ItemStack stack,
			FamiliarSavedData data,
			FamiliarBond bond,
			FamiliarKind kind
	) {
		if (!FamiliarInventory.hasMoonDew(player)) {
			player.sendMessage(Text.translatable("message.witch_ward.familiar.need_dew"), true);
			return;
		}
		if (!FamiliarInventory.consumeMoonDew(player)) {
			player.sendMessage(Text.translatable("message.witch_ward.familiar.need_dew"), true);
			WitchWardMod.LOGGER.warn("Moon dew consume failed for {}", player.getName().getString());
			return;
		}
		FamiliarKind chosen = bond.kind() == null ? kind : bond.kind();
		if (stack.hasNbt() && stack.getNbt().contains(FamiliarRules.KIND_KEY)) {
			chosen = kind;
		}
		spawnNew(player, stack, data, chosen, true);
	}

	private static void spawnNew(
			ServerPlayerEntity player,
			ItemStack stack,
			FamiliarSavedData data,
			FamiliarKind kind,
			boolean revived
	) {
		ServerWorld world = player.getServerWorld();
		FamiliarEntity familiar = ModEntities.FAMILIAR.create(world);
		if (familiar == null) {
			WitchWardMod.LOGGER.error("Failed to create familiar entity for {}", player.getName().getString());
			player.sendMessage(Text.translatable("message.witch_ward.familiar.failed"), true);
			return;
		}
		BlockPos pos = player.getBlockPos();
		familiar.setKind(kind);
		double spawnY = kind == FamiliarKind.OWL ? FamiliarOwlFlight.hoverY(familiar, player) : player.getY();
		familiar.refreshPositionAndAngles(player.getX() + 1.0D, spawnY, player.getZ(), player.getYaw(), 0.0F);
		familiar.setTamed(true);
		familiar.setOwner(player);
		familiar.setPersistent();
		familiar.setSitting(false);
		world.spawnEntity(familiar);
		data.put(player.getUuid(), new FamiliarBond(familiar.getUuid(), kind, false));
		FamiliarInventory.setKind(stack, kind);
		String key = revived ? "message.witch_ward.familiar.revived" : "message.witch_ward.familiar.summoned";
		player.sendMessage(Text.translatable(key, Text.translatable(kindKey(kind))), true);
		WitchWardMod.LOGGER.info("Spawned {} familiar {} for {} at {}", kind.id(), familiar.getUuid(), player.getName().getString(), pos);
	}

	private static FamiliarEntity findLiving(ServerPlayerEntity player, FamiliarBond bond) {
		if (bond == null || bond.familiarId() == null || bond.dead()) {
			return scanOwner(player);
		}
		for (ServerWorld world : player.getServer().getWorlds()) {
			Entity entity = world.getEntity(bond.familiarId());
			if (entity instanceof FamiliarEntity familiar && familiar.isAlive()) {
				return familiar;
			}
		}
		return scanOwner(player);
	}

	private static FamiliarEntity scanOwner(ServerPlayerEntity player) {
		UUID ownerId = player.getUuid();
		for (ServerWorld world : player.getServer().getWorlds()) {
			for (Entity entity : world.iterateEntities()) {
				if (entity instanceof FamiliarEntity familiar && familiar.isAlive() && ownerId.equals(familiar.getOwnerUuid())) {
					return familiar;
				}
			}
		}
		return null;
	}

	private static void teleportToOwner(FamiliarEntity familiar, PlayerEntity player) {
		if (!(player.getWorld() instanceof ServerWorld dest)) {
			return;
		}
		double y = familiar.isCat() ? player.getY() : FamiliarOwlFlight.hoverY(familiar, player);
		if (familiar.getWorld() == dest) {
			familiar.teleport(player.getX() + 1.0D, y, player.getZ());
			familiar.getNavigation().stop();
			return;
		}
		boolean moved = familiar.teleport(dest, player.getX() + 1.0D, y, player.getZ(), Set.of(), player.getYaw(), 0.0F);
		if (!moved) {
			WitchWardMod.LOGGER.warn("Cross-dimension familiar teleport failed for {}", player.getName().getString());
		}
	}

	private static String kindKey(FamiliarKind kind) {
		return kind == FamiliarKind.OWL ? "familiar.witch_ward.owl" : "familiar.witch_ward.cat";
	}
}
