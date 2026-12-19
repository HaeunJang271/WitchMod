package net.haeun.witchward.block.entity;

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
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 마법 가마솥의 재료 투입, 끓임, 추출을 담당합니다.
 */
public class WitchCauldronBlockEntity extends BlockEntity {
	private static final DustParticleEffect PURPLE_DUST = new DustParticleEffect(new Vector3f(0.62F, 0.22F, 0.90F), 1.0F);
	private static final DustParticleEffect GOLD_DUST = new DustParticleEffect(new Vector3f(0.95F, 0.78F, 0.22F), 1.0F);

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
	public boolean tryInteract(PlayerEntity player, Hand hand, ItemStack stack) {
		if (world == null || world.isClient) {
			return true;
		}
		if (stack.isOf(ModItems.MOON_DEW)) {
			return tryFillDew(player, stack);
		}
		if (stack.isOf(Items.GLASS_BOTTLE)) {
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
		if (world != null) {
			for (ItemStack stack : contents.drainIngredients()) {
				ItemScatterer.spawn(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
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
	public static void tick(World world, BlockPos pos, BlockState state, WitchCauldronBlockEntity cauldron) {
		if (world.isClient || !(world instanceof ServerWorld serverWorld)) {
			return;
		}
		if (!CauldronHeat.isBoiling(world, pos) || cauldron.contents.dewLevel() <= 0) {
			return;
		}
		if (world.getTime() % 8L != 0L) {
			return;
		}
		cauldron.spawnBrewParticles(serverWorld);
		WitchVfx.playCauldronBoil(serverWorld, pos);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		contents.writeNbt(nbt);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		contents.readNbt(nbt);
	}

	@Override
	public NbtCompound toInitialChunkDataNbt() {
		return createNbt();
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}

	private boolean tryFillDew(PlayerEntity player, ItemStack stack) {
		if (!contents.fillDew()) {
			player.sendMessage(Text.translatable("message.witch_ward.cauldron.dew_full"), true);
			return true;
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		playInsertEffects();
		sync();
		WitchWardMod.LOGGER.debug("Filled witch cauldron dew to {} at {}", contents.dewLevel(), pos);
		return true;
	}

	private boolean tryInsertIngredient(PlayerEntity player, ItemStack stack, String itemId) {
		if (!contents.insertIngredient(itemId)) {
			player.sendMessage(Text.translatable("message.witch_ward.cauldron.full"), true);
			return true;
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		playInsertEffects();
		sync();
		WitchWardMod.LOGGER.debug("Inserted {} into witch cauldron at {}", itemId, pos);
		return true;
	}

	private boolean tryBrew(PlayerEntity player, Hand hand, ItemStack bottle) {
		if (contents.dewLevel() < 1) {
			player.sendMessage(Text.translatable("message.witch_ward.cauldron.need_dew"), true);
			return true;
		}
		if (!CauldronHeat.isBoiling(world, pos)) {
			player.sendMessage(Text.translatable("message.witch_ward.cauldron.need_heat"), true);
			return true;
		}
		Optional<CauldronRecipes.BrewResult> match = CauldronRecipes.match(contents.dewLevel(), contents.ingredients());
		if (match.isEmpty()) {
			player.sendMessage(Text.translatable("message.witch_ward.cauldron.mismatch"), true);
			return true;
		}
		int count = CauldronRules.brewCount(MoonPhaseHelper.isFullMoonNight(world));
		ItemStack result = new ItemStack(itemOf(match.get().itemPath()), count);
		contents.consumeBrew();
		if (!player.getAbilities().creativeMode) {
			player.setStackInHand(hand, ItemUsage.exchangeStack(bottle, player, result));
		} else {
			player.getInventory().offerOrDrop(result);
		}
		playBrewEffects();
		sync();
		player.sendMessage(Text.translatable("message.witch_ward.cauldron.brewed", result.getName(), count), true);
		WitchWardMod.LOGGER.info("Brewed {} x{} at {}", match.get().itemPath(), count, pos);
		return true;
	}

	private void showStatus(PlayerEntity player) {
		boolean boiling = CauldronHeat.isBoiling(world, pos);
		player.sendMessage(Text.translatable(
				"message.witch_ward.cauldron.status",
				contents.dewLevel(),
				contents.ingredients().size(),
				Text.translatable(boiling ? "message.witch_ward.cauldron.boiling" : "message.witch_ward.cauldron.cold")
		), true);
	}

	private void playInsertEffects() {
		if (!(world instanceof ServerWorld serverWorld)) {
			return;
		}
		spawnBrewParticles(serverWorld);
		serverWorld.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.8F, 1.2F);
	}

	private void playBrewEffects() {
		if (!(world instanceof ServerWorld serverWorld)) {
			return;
		}
		spawnBrewParticles(serverWorld);
		serverWorld.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 1.0F);
	}

	private void spawnBrewParticles(ServerWorld serverWorld) {
		double x = pos.getX() + 0.5D;
		double y = pos.getY() + 0.9D;
		double z = pos.getZ() + 0.5D;
		serverWorld.spawnParticles(PURPLE_DUST, x, y, z, 6, 0.18D, 0.12D, 0.18D, 0.01D);
		serverWorld.spawnParticles(GOLD_DUST, x, y, z, 6, 0.18D, 0.12D, 0.18D, 0.01D);
		serverWorld.spawnParticles(ParticleTypes.WITCH, x, y, z, 2, 0.12D, 0.08D, 0.12D, 0.0D);
	}

	private void sync() {
		markDirty();
		if (world != null) {
			world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
		}
	}

	private static String pathOf(Item item) {
		Identifier id = Registries.ITEM.getId(item);
		return id == null ? "" : id.getPath();
	}

	private static Item itemOf(String path) {
		return Registries.ITEM.get(WitchWardMod.id(path));
	}
}
