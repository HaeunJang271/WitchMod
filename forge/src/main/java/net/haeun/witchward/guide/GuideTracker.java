package net.haeun.witchward.guide;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.network.GuideNetworking;
import net.haeun.witchward.registry.ModBlocks;
import net.haeun.witchward.registry.ModEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 인벤토리, 바닐라 통계, 모드 이벤트로 가이드 진행을 판정합니다.
 */
public final class GuideTracker {
	/** 인벤토리와 통계를 확인하는 간격(틱)입니다. */
	public static final int SCAN_INTERVAL = 20;
	private static final Item[] SHARDS = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
	private static final Item[] TROPHIES = {ModItems.MIRE_FANG, ModItems.GLACIAL_SIGIL, ModItems.SOLAR_RELIC};

	private GuideTracker() {
	}

	/**
	 * 접속한 플레이어의 진행을 조용히 맞추고 클라이언트로 보냅니다.
	 *
	 * @param player 플레이어
	 */
	public static void onJoin(ServerPlayer player) {
		GuideState state = GuideState.get(player.serverLevel());
		GuideProgress progress = state.progress(player.getUUID());
		if (scan(player, progress)) {
			state.setDirty();
		}
		GuideNetworking.sync(player, progress);
	}

	/**
	 * 일정 간격으로 인벤토리와 통계를 확인합니다.
	 *
	 * @param player 플레이어
	 */
	public static void tick(ServerPlayer player) {
		if ((player.tickCount + player.getId()) % SCAN_INTERVAL != 0) {
			return;
		}
		GuideState state = GuideState.get(player.serverLevel());
		GuideProgress progress = state.progress(player.getUUID());
		if (progress.isComplete()) {
			return;
		}
		GuideStage before = progress.currentStage();
		if (scan(player, progress)) {
			publish(player, state, progress, before);
		}
	}

	/**
	 * 모드 이벤트로 끝난 조건을 바로 기록합니다.
	 *
	 * @param player 플레이어
	 * @param task 끝난 조건
	 */
	public static void complete(ServerPlayer player, GuideTask task) {
		GuideState state = GuideState.get(player.serverLevel());
		GuideProgress progress = state.progress(player.getUUID());
		GuideStage before = progress.currentStage();
		if (progress.record(task, task.required())) {
			publish(player, state, progress, before);
		}
	}

	private static void publish(ServerPlayer player, GuideState state, GuideProgress progress, GuideStage before) {
		state.setDirty();
		GuideNetworking.sync(player, progress);
		GuideStage after = progress.currentStage();
		if (before == after) {
			return;
		}
		Component message = after == null
				? Component.translatable("message.witch_ward.guide.complete")
				: Component.translatable("message.witch_ward.guide.next", Component.translatable(after.titleKey()));
		player.displayClientMessage(message, true);
		player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.2F);
		WitchWardMod.LOGGER.debug("Guide of {} advanced from {} to {}", player.getName().getString(), before, after);
	}

	private static boolean scan(ServerPlayer player, GuideProgress progress) {
		boolean changed = progress.record(GuideTask.COLLECT_SHARDS, obtained(player, SHARDS));
		changed |= progress.record(GuideTask.COLLECT_HERBS, obtained(player, ModItems.NIGHT_HERB));
		changed |= progress.record(GuideTask.CRAFT_GRIMOIRE, obtained(player, ModItems.GRIMOIRE));
		changed |= progress.record(GuideTask.PLACE_WARD, player.getStats().getValue(Stats.ITEM_USED, ModBlocks.WARD_STONE.asItem()));
		changed |= progress.record(GuideTask.CRAFT_WAND, obtained(player, ModItems.ELEMENTAL_WAND, ModItems.GREATER_ELEMENTAL_WAND));
		changed |= progress.record(GuideTask.CLEAR_ANOMALY, hasAdvancement(player, "anomaly_clear") ? 1 : 0);
		int scythes = obtained(player, ModItems.ECLIPSE_SCYTHE);
		changed |= progress.record(GuideTask.CRAFT_ECLIPSE_SCYTHE, scythes);
		changed |= progress.record(GuideTask.GET_ECLIPSE_CORE, scythes + obtained(player, ModItems.ECLIPSE_CORE));
		changed |= progress.record(GuideTask.SLAY_MATRIARCH, killed(player, ModEntities.MIRE_MATRIARCH));
		changed |= progress.record(GuideTask.SLAY_MONARCH, killed(player, ModEntities.BOREAL_MONARCH));
		changed |= progress.record(GuideTask.SLAY_PHARAOH, killed(player, ModEntities.SOLAR_PHARAOH));
		changed |= progress.record(GuideTask.COLLECT_TROPHIES, trophyMask(player));
		if (progress.currentStage() == GuideStage.FINAL_WEAPON) {
			// 첫 핵은 일식의 낫에 들어가므로, 마지막 단계에서 새로 가진 핵만 셉니다.
			changed |= progress.record(GuideTask.PREPARE_CORE, held(player, ModItems.ECLIPSE_CORE));
		}
		changed |= progress.record(GuideTask.CRAFT_ASTRAL_SCYTHE, obtained(player, ModItems.ASTRAL_SCYTHE));
		return changed;
	}

	private static int trophyMask(ServerPlayer player) {
		int mask = 0;
		for (int i = 0; i < TROPHIES.length; i++) {
			if (obtained(player, TROPHIES[i]) > 0) {
				mask |= 1 << i;
			}
		}
		return mask;
	}

	/** 지금 가진 수와 지금까지 줍거나 만든 수 가운데 큰 값입니다. */
	private static int obtained(ServerPlayer player, Item... items) {
		int recorded = 0;
		for (Item item : items) {
			recorded += player.getStats().getValue(Stats.ITEM_PICKED_UP, item);
			recorded += player.getStats().getValue(Stats.ITEM_CRAFTED, item);
		}
		return Math.max(recorded, held(player, items));
	}

	private static int held(ServerPlayer player, Item... items) {
		Inventory inventory = player.getInventory();
		int count = 0;
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			for (Item item : items) {
				if (stack.is(item)) {
					count += stack.getCount();
				}
			}
		}
		return count;
	}

	private static int killed(ServerPlayer player, EntityType<?> type) {
		return player.getStats().getValue(Stats.ENTITY_KILLED, type);
	}

	private static boolean hasAdvancement(ServerPlayer player, String path) {
		Advancement advancement = player.getServer().getAdvancements().getAdvancement(WitchWardMod.id(path));
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}
}
