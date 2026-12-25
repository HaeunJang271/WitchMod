package net.haeun.witchward.block.entity;

import java.util.Optional;

import org.joml.Vector3f;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.guide.GuideTracker;
import net.haeun.witchward.moon.MoonRitualBonus;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ritual.AltarRitual;
import net.haeun.witchward.ritual.AltarRitualRegistry;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 제단의 공물 보관과 의식 발동을 담당합니다.
 */
public class AltarBlockEntity extends BlockEntity {
	private static final DustParticleOptions PURPLE_DUST = new DustParticleOptions(new Vector3f(0.62F, 0.22F, 0.90F), 1.0F);
	private static final DustParticleOptions GOLD_DUST = new DustParticleOptions(new Vector3f(0.95F, 0.78F, 0.22F), 1.0F);

	private final AltarInventory inventory = new AltarInventory();

	/**
	 * 제단 블록 엔티티를 생성합니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public AltarBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.ALTAR, pos, state);
	}

	/**
	 * 렌더러가 사용할 인벤토리를 반환합니다.
	 *
	 * @return 제단 인벤토리
	 */
	public AltarInventory getInventory() {
		return inventory;
	}

	/**
	 * 들고 있는 아이템 1개를 제단에 올립니다.
	 *
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 올렸으면 true
	 */
	public boolean tryInsert(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.isEmpty() || level == null || level.isClientSide) {
			return !stack.isEmpty();
		}
		if (!inventory.insertOne(stack)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.altar.full"), true);
			return false;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		sync();
		return true;
	}

	/**
	 * 마지막에 올린 아이템을 회수합니다.
	 *
	 * @param player 플레이어
	 * @return 회수했으면 true
	 */
	public boolean tryExtract(Player player) {
		if (level == null || level.isClientSide) {
			return true;
		}
		ItemStack removed = inventory.removeLast();
		if (removed.isEmpty()) {
			return false;
		}
		player.getInventory().placeItemBackInInventory(removed);
		sync();
		return true;
	}

	/**
	 * 현재 공물로 의식 발동을 시도합니다.
	 *
	 * @param player 플레이어
	 * @return 성공하면 true
	 */
	public boolean tryRitual(Player player) {
		if (level == null || level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
			return true;
		}
		Optional<AltarRitual> match = AltarRitualRegistry.findMatch(inventory.getFilledItems());
		if (match.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.witch_ward.ritual.mismatch"), true);
			return false;
		}
		AltarRitual ritual = match.get();
		if (!ritual.apply((ServerLevel) level, worldPosition, serverPlayer)) {
			return false;
		}
		inventory.clear();
		MoonRitualBonus.applyIfFullMoon((ServerLevel) level, worldPosition, serverPlayer, ritual.id());
		playSuccessEffects();
		serverPlayer.displayClientMessage(Component.translatable(ritual.successMessageKey()), false);
		sync();
		GuideTracker.complete(serverPlayer, GuideTask.ALTAR_RITUAL);
		WitchWardMod.LOGGER.info("Completed altar ritual {} at {}", ritual.id(), worldPosition);
		return true;
	}

	/**
	 * 제단에 달빛 이슬이 있는지 확인합니다.
	 *
	 * @return 있으면 true
	 */
	public boolean hasMoonDew() {
		return inventory.contains(ModItems.MOON_DEW);
	}

	/**
	 * 제단의 달빛 이슬 1개를 소모합니다.
	 *
	 * @return 소모했으면 true
	 */
	public boolean consumeMoonDew() {
		if (!inventory.consumeOne(ModItems.MOON_DEW)) {
			return false;
		}
		sync();
		return true;
	}

	/**
	 * 파괴 시 내부 아이템을 떨어뜨립니다.
	 */
	public void dropInventory() {
		if (level != null) {
			Containers.dropContents(level, worldPosition, inventory.getStacks());
			inventory.clear();
		}
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		inventory.writeNbt(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		inventory.readNbt(nbt);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	private void sync() {
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
	}

	private void playSuccessEffects() {
		if (!(level instanceof ServerLevel serverWorld)) {
			return;
		}
		double cx = worldPosition.getX() + 0.5D;
		double cy = worldPosition.getY() + 1.1D;
		double cz = worldPosition.getZ() + 0.5D;
		for (int i = 0; i < 24; i++) {
			double angle = (Math.PI * 2.0D * i) / 24.0D;
			double x = cx + Math.cos(angle) * 1.1D;
			double z = cz + Math.sin(angle) * 1.1D;
			serverWorld.sendParticles(i % 2 == 0 ? PURPLE_DUST : GOLD_DUST, x, cy, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
		serverWorld.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
		WitchVfx.playRitualComplete(serverWorld, worldPosition);
	}
}
