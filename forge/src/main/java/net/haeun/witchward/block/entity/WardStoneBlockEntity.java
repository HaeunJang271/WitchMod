package net.haeun.witchward.block.entity;

import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Vector3f;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.advancement.WitchAdvancements;
import net.haeun.witchward.config.WitchWardConfig;
import net.haeun.witchward.gear.WitchGearEffects;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardBoundaryDisplay;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardEnergy;
import net.haeun.witchward.ward.WardProtection;
import net.haeun.witchward.vfx.WitchVfx;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 결계석의 에너지 저장, 충전, 보호 틱을 담당합니다.
 */
public class WardStoneBlockEntity extends BlockEntity {
	private static final DustParticleOptions PURPLE_DUST = new DustParticleOptions(new Vector3f(0.62F, 0.22F, 0.90F), 1.1F);
	private static final DustParticleOptions CYAN_DUST = new DustParticleOptions(new Vector3f(0.15F, 0.82F, 0.82F), 1.1F);

	private final WardStoneTracker tracker;
	private int energy;

	/**
	 * 기본 추적기를 사용하는 결계석 엔티티를 만듭니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public WardStoneBlockEntity(BlockPos pos, BlockState state) {
		this(pos, state, WardStoneTracker.getInstance());
	}

	/**
	 * 추적기를 주입받아 결계석 엔티티를 만듭니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param tracker 결계석 추적기
	 */
	public WardStoneBlockEntity(BlockPos pos, BlockState state, WardStoneTracker tracker) {
		super(ModBlockEntities.WARD_STONE, pos, state);
		this.tracker = tracker;
	}

	/**
	 * 현재 에너지를 반환합니다.
	 *
	 * @return 0~100 에너지
	 */
	public int getEnergy() {
		return energy;
	}

	/**
	 * 에너지를 설정하고 변경 표시를 남깁니다.
	 *
	 * @param energy 새 에너지
	 */
	public void setEnergy(int energy) {
		this.energy = WardEnergy.clamp(energy);
		setChanged();
	}

	@Override
	public void setLevel(Level world) {
		super.setLevel(world);
		tracker.add(world, worldPosition);
	}

	@Override
	public void setRemoved() {
		if (level != null) {
			tracker.remove(level, worldPosition);
		}
		super.setRemoved();
	}

	/**
	 * 원소 파편으로 결계석을 충전합니다.
	 *
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 충전에 성공하면 true
	 */
	public boolean tryCharge(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!ModItems.isElementShard(stack.getItem())) {
			return false;
		}
		if (level == null || level.isClientSide) {
			return true;
		}
		return applyCharge(player, stack, WardEnergy.addShard(energy));
	}

	/**
	 * 밤의 허브로 결계석을 충전합니다.
	 *
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 충전에 성공하면 true
	 */
	public boolean tryHerbCharge(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ModItems.NIGHT_HERB)) {
			return false;
		}
		if (level == null || level.isClientSide) {
			return true;
		}
		if (energy >= WardConstants.MAX_ENERGY) {
			showStatus(player);
			return true;
		}
		return applyCharge(player, stack, WardEnergy.add(energy, WardConstants.HERB_ENERGY_GAIN));
	}

	/**
	 * 일식의 핵으로 결계석을 가득 채웁니다.
	 *
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 충전에 성공하면 true
	 */
	public boolean tryEclipseCharge(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ModItems.ECLIPSE_CORE)) {
			return false;
		}
		if (level == null || level.isClientSide) {
			return true;
		}
		if (energy >= WardConstants.MAX_ENERGY) {
			showStatus(player);
			return true;
		}
		return applyCharge(player, stack, WardConstants.MAX_ENERGY);
	}

	/**
	 * 결계 오일로 결계석을 충전합니다.
	 *
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 충전에 성공하면 true
	 */
	public boolean tryOilCharge(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ModItems.WARD_OIL)) {
			return false;
		}
		if (level == null || level.isClientSide) {
			return true;
		}
		if (energy >= WardConstants.MAX_ENERGY) {
			showStatus(player);
			return true;
		}
		boolean charged = applyCharge(player, stack, WardEnergy.add(energy, WardConstants.OIL_ENERGY_GAIN));
		if (charged) {
			showStatus(player);
			WitchWardMod.LOGGER.info("Charged ward stone with oil at {} to {}", worldPosition, energy);
		}
		return charged;
	}

	/**
	 * 빈 손 상호작용 시 에너지와 보호 반경을 액션바로 보여 줍니다.
	 *
	 * @param player 플레이어
	 */
	public void showStatus(Player player) {
		if (level == null || level.isClientSide) {
			return;
		}
		player.displayClientMessage(
				Component.translatable("message.witch_ward.ward_stone.status", energy, WardConstants.protectionRadius()),
				true
		);
		if (level instanceof ServerLevel serverWorld) {
			WardBoundaryDisplay.reveal(serverWorld, worldPosition);
		}
	}

	/**
	 * 서버 틱에서 저항 부여와 에너지 소모를 처리합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param blockEntity 결계석 엔티티
	 */
	public static void tick(Level world, BlockPos pos, BlockState state, WardStoneBlockEntity blockEntity) {
		if (world.isClientSide || !(world instanceof ServerLevel serverWorld)) {
			return;
		}
		WardBoundaryDisplay.tick(serverWorld, pos);
		blockEntity.serverTick(serverWorld);
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.putInt(WardConstants.ENERGY_NBT_KEY, energy);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		energy = WardEnergy.clamp(nbt.getInt(WardConstants.ENERGY_NBT_KEY));
	}

	private void serverTick(ServerLevel serverWorld) {
		if (!WardEnergy.isActive(energy)) {
			return;
		}
		long time = serverWorld.getGameTime();
		if (time % WardConstants.EFFECT_INTERVAL_TICKS == 0L) {
			applyResistance(serverWorld);
		}
		if (time % WardConstants.ENERGY_DRAIN_INTERVAL_TICKS == 0L) {
			setEnergy(WardEnergy.drain(energy, WitchWardConfig.get().wardDrainPer5Min));
		}
	}

	private void applyResistance(ServerLevel serverWorld) {
		for (Player player : serverWorld.players()) {
			if (WardProtection.isInside(
					worldPosition.getX(),
					worldPosition.getY(),
					worldPosition.getZ(),
					player.getX(),
					player.getY(),
					player.getZ(),
					WardConstants.protectionRadius()
			)) {
				player.addEffect(new MobEffectInstance(
						MobEffects.DAMAGE_RESISTANCE,
						WardConstants.RESISTANCE_DURATION_TICKS,
						WardConstants.RESISTANCE_AMPLIFIER,
						true,
						false,
						true
				));
			}
		}
	}

	private boolean applyCharge(Player player, ItemStack stack, int nextEnergy) {
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		int gain = nextEnergy - energy;
		setEnergy(WardEnergy.add(energy, WitchGearEffects.boostWardCharge(level, worldPosition, gain)));
		playChargeEffects();
		if (level instanceof ServerLevel serverWorld) {
			WitchVfx.playWardCharge(serverWorld, worldPosition, energy);
		}
		if (energy >= WardConstants.MAX_ENERGY && player instanceof ServerPlayer serverPlayer) {
			WitchAdvancements.grant(serverPlayer, "ward_full");
		}
		WitchWardMod.LOGGER.debug("Charged ward stone at {} to {}", worldPosition, energy);
		return true;
	}

	private void playChargeEffects() {
		if (!(level instanceof ServerLevel serverWorld)) {
			return;
		}
		double x = worldPosition.getX() + 0.5D;
		double y = worldPosition.getY() + 0.8D;
		double z = worldPosition.getZ() + 0.5D;
		serverWorld.sendParticles(PURPLE_DUST, x, y, z, 12, 0.35D, 0.35D, 0.35D, 0.01D);
		serverWorld.sendParticles(CYAN_DUST, x, y, z, 12, 0.35D, 0.35D, 0.35D, 0.01D);
		serverWorld.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.0F, 1.1F);
	}
}
