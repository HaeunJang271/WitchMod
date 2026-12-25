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
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 제단의 공물 보관과 의식 발동을 담당합니다.
 */
public class AltarBlockEntity extends BlockEntity {
	private static final DustParticleEffect PURPLE_DUST = new DustParticleEffect(new Vector3f(0.62F, 0.22F, 0.90F), 1.0F);
	private static final DustParticleEffect GOLD_DUST = new DustParticleEffect(new Vector3f(0.95F, 0.78F, 0.22F), 1.0F);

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
	public boolean tryInsert(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (stack.isEmpty() || world == null || world.isClient) {
			return !stack.isEmpty();
		}
		if (!inventory.insertOne(stack)) {
			player.sendMessage(Text.translatable("message.witch_ward.altar.full"), true);
			return false;
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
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
	public boolean tryExtract(PlayerEntity player) {
		if (world == null || world.isClient) {
			return true;
		}
		ItemStack removed = inventory.removeLast();
		if (removed.isEmpty()) {
			return false;
		}
		player.getInventory().offerOrDrop(removed);
		sync();
		return true;
	}

	/**
	 * 현재 공물로 의식 발동을 시도합니다.
	 *
	 * @param player 플레이어
	 * @return 성공하면 true
	 */
	public boolean tryRitual(PlayerEntity player) {
		if (world == null || world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) {
			return true;
		}
		Optional<AltarRitual> match = AltarRitualRegistry.findMatch(inventory.getFilledItems());
		if (match.isEmpty()) {
			player.sendMessage(Text.translatable("message.witch_ward.ritual.mismatch"), true);
			return false;
		}
		AltarRitual ritual = match.get();
		if (!ritual.apply((ServerWorld) world, pos, serverPlayer)) {
			return false;
		}
		inventory.clear();
		MoonRitualBonus.applyIfFullMoon((ServerWorld) world, pos, serverPlayer, ritual.id());
		playSuccessEffects();
		serverPlayer.sendMessage(Text.translatable(ritual.successMessageKey()), false);
		sync();
		GuideTracker.complete(serverPlayer, GuideTask.ALTAR_RITUAL);
		WitchWardMod.LOGGER.info("Completed altar ritual {} at {}", ritual.id(), pos);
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
		if (world != null) {
			ItemScatterer.spawn(world, pos, inventory.getStacks());
			inventory.clear();
		}
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		inventory.writeNbt(nbt);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		inventory.readNbt(nbt);
	}

	@Override
	public NbtCompound toInitialChunkDataNbt() {
		return createNbt();
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}

	private void sync() {
		markDirty();
		if (world != null) {
			world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
		}
	}

	private void playSuccessEffects() {
		if (!(world instanceof ServerWorld serverWorld)) {
			return;
		}
		double cx = pos.getX() + 0.5D;
		double cy = pos.getY() + 1.1D;
		double cz = pos.getZ() + 0.5D;
		for (int i = 0; i < 24; i++) {
			double angle = (Math.PI * 2.0D * i) / 24.0D;
			double x = cx + Math.cos(angle) * 1.1D;
			double z = cz + Math.sin(angle) * 1.1D;
			serverWorld.spawnParticles(i % 2 == 0 ? PURPLE_DUST : GOLD_DUST, x, cy, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
		serverWorld.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0F, 1.0F);
		WitchVfx.playRitualComplete(serverWorld, pos);
	}
}
