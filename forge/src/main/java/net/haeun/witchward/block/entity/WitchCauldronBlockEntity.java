package net.haeun.witchward.block.entity;

import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Optional;

import org.joml.Vector3f;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.brew.CauldronContents;
import net.haeun.witchward.brew.CauldronHeat;
import net.haeun.witchward.brew.CauldronRecipes;
import net.haeun.witchward.brew.CauldronRules;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 마법 가마솥의 재료 투입, 끓임, 추출을 담당합니다.
 */
public class WitchCauldronBlockEntity extends BlockEntity {
	private static final DustParticleOptions PURPLE_DUST = new DustParticleOptions(new Vector3f(0.62F, 0.22F, 0.90F), 1.0F);
	private static final DustParticleOptions GOLD_DUST = new DustParticleOptions(new Vector3f(0.95F, 0.78F, 0.22F), 1.0F);

	private final CauldronContents contents = new CauldronContents();

	/**
	 * 가마솥 블록 엔티티를 생성합니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public WitchCauldronBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.WITCH_CAULDRON, pos, state);
	}

	/**
	 * 들고 있는 아이템으로 가마솥을 다룹니다.
	 *
	 * @param player 플레이어
	 * @param hand 손
	 * @param stack 든 아이템
	 * @return 처리했으면 true
	 */
	public boolean tryInteract(Player player, InteractionHand hand, ItemStack stack) {
		if (level == null || level.isClientSide) {
			return true;
		}
		if (stack.is(ModItems.MOON_DEW)) {
			return tryFillDew(player, stack);
		}
		if (stack.is(Items.GLASS_BOTTLE)) {
			return tryBrew(player, hand, stack);
		}
		String itemId = pathOf(stack.getItem());
		if (CauldronRules.isIngredient(itemId)) {
			return tryInsertIngredient(player, stack, itemId);
		}
		if (stack.isEmpty()) {
			showStatus(player);
			return true;
		}
		return false;
	}

	/**
	 * 파괴 시 남은 재료를 떨어뜨립니다.
	 */
	public void dropContents() {
		if (level != null) {
			for (ItemStack stack : contents.drainIngredients()) {
				Containers.dropItemStack(
						level,
						worldPosition.getX() + 0.5D,
						worldPosition.getY() + 0.5D,
						worldPosition.getZ() + 0.5D,
						stack
				);
			}
			sync();
		}
	}

	/**
	 * 끓는 동안 보라색과 금빛 입자를 재생합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param cauldron 가마솥 엔티티
	 */
	public static void tick(Level world, BlockPos pos, BlockState state, WitchCauldronBlockEntity cauldron) {
		if (world.isClientSide || !(world instanceof ServerLevel serverWorld)) {
			return;
		}
		if (!CauldronHeat.isBoiling(world, pos) || cauldron.contents.dewLevel() <= 0) {
			return;
		}
		if (world.getGameTime() % 8L != 0L) {
			return;
		}
		cauldron.spawnBrewParticles(serverWorld);
		WitchVfx.playCauldronBoil(serverWorld, pos);
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		contents.writeNbt(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		contents.readNbt(nbt);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	private boolean tryFillDew(Player player, ItemStack stack) {
		if (!contents.fillDew()) {
			player.displayClientMessage(Component.translatable("message.witch_ward.cauldron.dew_full"), true);
			return true;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		playInsertEffects();
		sync();
		WitchWardMod.LOGGER.debug("Filled witch cauldron dew to {} at {}", contents.dewLevel(), worldPosition);
		return true;
	}

	private boolean tryInsertIngredient(Player player, ItemStack stack, String itemId) {
		if (!contents.insertIngredient(itemId)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.cauldron.full"), true);
			return true;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		playInsertEffects();
		sync();
		WitchWardMod.LOGGER.debug("Inserted {} into witch cauldron at {}", itemId, worldPosition);
		return true;
	}

	private boolean tryBrew(Player player, InteractionHand hand, ItemStack bottle) {
		if (contents.dewLevel() < 1) {
			player.displayClientMessage(Component.translatable("message.witch_ward.cauldron.need_dew"), true);
			return true;
		}
		if (!CauldronHeat.isBoiling(level, worldPosition)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.cauldron.need_heat"), true);
			return true;
		}
		Optional<CauldronRecipes.BrewResult> match = CauldronRecipes.match(contents.dewLevel(), contents.ingredients());
		if (match.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.witch_ward.cauldron.mismatch"), true);
			return true;
		}
		int count = CauldronRules.brewCount(MoonPhaseHelper.isFullMoonNight(level));
		ItemStack result = new ItemStack(itemOf(match.get().itemPath()), count);
		contents.consumeBrew();
		if (!player.getAbilities().instabuild) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(bottle, player, result));
		} else {
			player.getInventory().placeItemBackInInventory(result);
		}
		playBrewEffects();
		sync();
		player.displayClientMessage(Component.translatable("message.witch_ward.cauldron.brewed", result.getHoverName(), count), true);
		WitchWardMod.LOGGER.info("Brewed {} x{} at {}", match.get().itemPath(), count, worldPosition);
		return true;
	}

	private void showStatus(Player player) {
		boolean boiling = CauldronHeat.isBoiling(level, worldPosition);
		player.displayClientMessage(Component.translatable(
				"message.witch_ward.cauldron.status",
				contents.dewLevel(),
				contents.ingredients().size(),
				Component.translatable(boiling ? "message.witch_ward.cauldron.boiling" : "message.witch_ward.cauldron.cold")
		), true);
	}

	private void playInsertEffects() {
		if (!(level instanceof ServerLevel serverWorld)) {
			return;
		}
		spawnBrewParticles(serverWorld);
		serverWorld.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.2F);
	}

	private void playBrewEffects() {
		if (!(level instanceof ServerLevel serverWorld)) {
			return;
		}
		spawnBrewParticles(serverWorld);
		serverWorld.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	private void spawnBrewParticles(ServerLevel serverWorld) {
		double x = worldPosition.getX() + 0.5D;
		double y = worldPosition.getY() + 0.9D;
		double z = worldPosition.getZ() + 0.5D;
		serverWorld.sendParticles(PURPLE_DUST, x, y, z, 6, 0.18D, 0.12D, 0.18D, 0.01D);
		serverWorld.sendParticles(GOLD_DUST, x, y, z, 6, 0.18D, 0.12D, 0.18D, 0.01D);
		serverWorld.sendParticles(ParticleTypes.WITCH, x, y, z, 2, 0.12D, 0.08D, 0.12D, 0.0D);
	}

	private void sync() {
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
	}

	private static String pathOf(Item item) {
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
		return id == null ? "" : id.getPath();
	}

	private static Item itemOf(String path) {
		return BuiltInRegistries.ITEM.get(WitchWardMod.id(path));
	}
}
