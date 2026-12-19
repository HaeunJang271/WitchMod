package net.haeun.witchward.block.entity;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.brew.IncenseRules;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfx;
import net.haeun.witchward.ward.WardProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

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
	public boolean tryLight(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ModItems.MOON_MIST_INCENSE) || level == null || level.isClientSide) {
			return stack.is(ModItems.MOON_MIST_INCENSE);
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		remainingTicks = IncenseRules.startDuration();
		sync();
		if (level instanceof ServerLevel serverWorld) {
			serverWorld.playSound(null, worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7F, 1.3F);
		}
		player.displayClientMessage(Component.translatable("message.witch_ward.incense.lit"), true);
		WitchWardMod.LOGGER.info("Lit incense burner at {}", worldPosition);
		return true;
	}

	/**
	 * 빈 손으로 향로 상태를 보여 줍니다.
	 *
	 * @param player 플레이어
	 */
	public void showStatus(Player player) {
		if (level == null || level.isClientSide) {
			return;
		}
		if (IncenseRules.isBurning(remainingTicks)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.incense.burning", remainingTicks / 20), true);
			return;
		}
		player.displayClientMessage(Component.translatable("message.witch_ward.incense.need_fuel"), true);
	}

	/**
	 * 켜진 향로의 연기와 버프를 처리합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param burner 향로 엔티티
	 */
	public static void tick(Level world, BlockPos pos, BlockState state, IncenseBurnerBlockEntity burner) {
		if (world.isClientSide || !(world instanceof ServerLevel serverWorld)) {
			return;
		}
		if (!IncenseRules.isBurning(burner.remainingTicks)) {
			return;
		}
		burner.remainingTicks = IncenseRules.tickDown(burner.remainingTicks);
		if (world.getGameTime() % 8L == 0L) {
			serverWorld.sendParticles(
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
			serverWorld.sendParticles(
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
		if (world.getGameTime() % IncenseRules.EFFECT_INTERVAL_TICKS == 0L) {
			burner.applyAura(serverWorld);
		}
		if (burner.remainingTicks == 0) {
			burner.sync();
			WitchWardMod.LOGGER.debug("Incense burner went out at {}", pos);
		} else {
			burner.setChanged();
		}
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.putInt(REMAINING_KEY, remainingTicks);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		remainingTicks = Math.max(0, nbt.getInt(REMAINING_KEY));
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	private void applyAura(ServerLevel serverWorld) {
		AABB box = new AABB(worldPosition).inflate(IncenseRules.RADIUS);
		for (Player player : serverWorld.players()) {
			if (!isInside(player)) {
				continue;
			}
			player.addEffect(effect(MobEffects.NIGHT_VISION));
			player.addEffect(effect(MobEffects.MOVEMENT_SPEED));
			player.removeEffect(MobEffects.POISON);
			player.removeEffect(MobEffects.DIG_SLOWDOWN);
		}
		for (LivingEntity living : serverWorld.getEntities(EntityTypeTest.forClass(LivingEntity.class), box, this::isAnomalyTarget)) {
			living.addEffect(effect(MobEffects.MOVEMENT_SLOWDOWN));
		}
	}

	private boolean isAnomalyTarget(LivingEntity living) {
		return AnomalyMobTags.isAnomalyMob(living) && isInside(living);
	}

	private boolean isInside(LivingEntity entity) {
		return WardProtection.isInside(
				worldPosition.getX(),
				worldPosition.getY(),
				worldPosition.getZ(),
				entity.getX(),
				entity.getY(),
				entity.getZ(),
				IncenseRules.RADIUS
		);
	}

	private static MobEffectInstance effect(MobEffect type) {
		return new MobEffectInstance(type, IncenseRules.EFFECT_TICKS, 0, true, false, true);
	}

	private void sync() {
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
	}
}
