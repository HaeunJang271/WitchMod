package net.haeun.witchward.block.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.brew.IncenseRules;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfx;
import net.haeun.witchward.ward.WardProtection;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * 향로의 연소 시간과 주변 버프를 담당합니다.
 */
public class IncenseBurnerBlockEntity extends BlockEntity {
	private static final String REMAINING_KEY = "remaining";

	private int remainingTicks;

	/**
	 * 향로 블록 엔티티를 생성합니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public IncenseBurnerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.INCENSE_BURNER, pos, state);
	}

	/**
	 * 달안개 향으로 향로를 켭니다.
	 *
	 * @param player 플레이어
	 * @param hand 손
	 * @return 켰으면 true
	 */
	public boolean tryLight(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!stack.isOf(ModItems.MOON_MIST_INCENSE) || world == null || world.isClient) {
			return stack.isOf(ModItems.MOON_MIST_INCENSE);
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		remainingTicks = IncenseRules.startDuration();
		sync();
		if (world instanceof ServerWorld serverWorld) {
			serverWorld.playSound(null, pos, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.7F, 1.3F);
		}
		player.sendMessage(Text.translatable("message.witch_ward.incense.lit"), true);
		WitchWardMod.LOGGER.info("Lit incense burner at {}", pos);
		return true;
	}

	/**
	 * 빈 손으로 향로 상태를 보여 줍니다.
	 *
	 * @param player 플레이어
	 */
	public void showStatus(PlayerEntity player) {
		if (world == null || world.isClient) {
			return;
		}
		if (IncenseRules.isBurning(remainingTicks)) {
			player.sendMessage(Text.translatable("message.witch_ward.incense.burning", remainingTicks / 20), true);
			return;
		}
		player.sendMessage(Text.translatable("message.witch_ward.incense.need_fuel"), true);
	}

	/**
	 * 켜진 향로의 연기와 버프를 처리합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param burner 향로 엔티티
	 */
	public static void tick(World world, BlockPos pos, BlockState state, IncenseBurnerBlockEntity burner) {
		if (world.isClient || !(world instanceof ServerWorld serverWorld)) {
			return;
		}
		if (!IncenseRules.isBurning(burner.remainingTicks)) {
			return;
		}
		burner.remainingTicks = IncenseRules.tickDown(burner.remainingTicks);
		if (world.getTime() % 8L == 0L) {
			serverWorld.spawnParticles(
					ParticleTypes.CAMPFIRE_COSY_SMOKE,
					pos.getX() + 0.5D,
					pos.getY() + 1.05D,
					pos.getZ() + 0.5D,
					4,
					0.12D,
					0.18D,
					0.12D,
					0.01D
			);
			serverWorld.spawnParticles(
					ParticleTypes.SMOKE,
					pos.getX() + 0.5D,
					pos.getY() + 0.95D,
					pos.getZ() + 0.5D,
					3,
					0.1D,
					0.12D,
					0.1D,
					0.01D
			);
			WitchVfx.playIncenseSmoke(serverWorld, pos);
		}
		if (world.getTime() % IncenseRules.EFFECT_INTERVAL_TICKS == 0L) {
			burner.applyAura(serverWorld);
		}
		if (burner.remainingTicks == 0) {
			burner.sync();
			WitchWardMod.LOGGER.debug("Incense burner went out at {}", pos);
		} else {
			burner.markDirty();
		}
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt(REMAINING_KEY, remainingTicks);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		remainingTicks = Math.max(0, nbt.getInt(REMAINING_KEY));
	}

	@Override
	public NbtCompound toInitialChunkDataNbt() {
		return createNbt();
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}

	private void applyAura(ServerWorld serverWorld) {
		Box box = new Box(pos).expand(IncenseRules.RADIUS);
		for (PlayerEntity player : serverWorld.getPlayers()) {
			if (!isInside(player)) {
				continue;
			}
			player.addStatusEffect(effect(StatusEffects.NIGHT_VISION));
			player.addStatusEffect(effect(StatusEffects.SPEED));
			player.removeStatusEffect(StatusEffects.POISON);
			player.removeStatusEffect(StatusEffects.MINING_FATIGUE);
		}
		for (LivingEntity living : serverWorld.getEntitiesByType(TypeFilter.instanceOf(LivingEntity.class), box, this::isAnomalyTarget)) {
			living.addStatusEffect(effect(StatusEffects.SLOWNESS));
		}
	}

	private boolean isAnomalyTarget(LivingEntity living) {
		return AnomalyMobTags.isAnomalyMob(living) && isInside(living);
	}

	private boolean isInside(LivingEntity entity) {
		return WardProtection.isInside(pos.getX(), pos.getY(), pos.getZ(), entity.getX(), entity.getY(), entity.getZ(), IncenseRules.RADIUS);
	}

	private static StatusEffectInstance effect(StatusEffect type) {
		return new StatusEffectInstance(type, IncenseRules.EFFECT_TICKS, 0, true, false, true);
	}

	private void sync() {
		markDirty();
		if (world != null) {
			world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
		}
	}
}
