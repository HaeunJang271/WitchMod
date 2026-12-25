package net.haeun.witchward.block.entity;

import org.joml.Vector3f;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.advancement.WitchAdvancements;
import net.haeun.witchward.config.WitchWardConfig;
import net.haeun.witchward.gear.WitchGearEffects;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.guide.GuideTracker;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardBoundaryDisplay;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardEnergy;
import net.haeun.witchward.ward.WardProtection;
import net.haeun.witchward.vfx.WitchVfx;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 결계석의 에너지 저장, 충전, 보호 틱을 담당합니다.
 */
public class WardStoneBlockEntity extends BlockEntity {
	private static final DustParticleEffect PURPLE_DUST = new DustParticleEffect(new Vector3f(0.62F, 0.22F, 0.90F), 1.1F);
	private static final DustParticleEffect CYAN_DUST = new DustParticleEffect(new Vector3f(0.15F, 0.82F, 0.82F), 1.1F);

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
		markDirty();
	}

	@Override
	public void setWorld(World world) {
		super.setWorld(world);
		tracker.add(world, pos);
	}

	@Override
	public void markRemoved() {
		if (world != null) {
			tracker.remove(world, pos);
		}
		super.markRemoved();
	}

	/**
	 * 원소 파편으로 결계석을 충전합니다.
	 *
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 충전에 성공하면 true
	 */
	public boolean tryCharge(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!ModItems.isElementShard(stack.getItem())) {
			return false;
		}
		if (world == null || world.isClient) {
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
	public boolean tryHerbCharge(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!stack.isOf(ModItems.NIGHT_HERB)) {
			return false;
		}
		if (world == null || world.isClient) {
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
	public boolean tryEclipseCharge(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!stack.isOf(ModItems.ECLIPSE_CORE)) {
			return false;
		}
		if (world == null || world.isClient) {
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
	public boolean tryOilCharge(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!stack.isOf(ModItems.WARD_OIL)) {
			return false;
		}
		if (world == null || world.isClient) {
			return true;
		}
		if (energy >= WardConstants.MAX_ENERGY) {
			showStatus(player);
			return true;
		}
		boolean charged = applyCharge(player, stack, WardEnergy.add(energy, WardConstants.OIL_ENERGY_GAIN));
		if (charged) {
			showStatus(player);
			WitchWardMod.LOGGER.info("Charged ward stone with oil at {} to {}", pos, energy);
		}
		return charged;
	}

	/**
	 * 빈 손 상호작용 시 에너지와 보호 반경을 액션바로 보여 줍니다.
	 *
	 * @param player 플레이어
	 */
	public void showStatus(PlayerEntity player) {
		if (world == null || world.isClient) {
			return;
		}
		player.sendMessage(
				Text.translatable("message.witch_ward.ward_stone.status", energy, WardConstants.protectionRadius()),
				true
		);
		if (world instanceof ServerWorld serverWorld) {
			WardBoundaryDisplay.reveal(serverWorld, pos);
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
	public static void tick(World world, BlockPos pos, BlockState state, WardStoneBlockEntity blockEntity) {
		if (world.isClient || !(world instanceof ServerWorld serverWorld)) {
			return;
		}
		WardBoundaryDisplay.tick(serverWorld, pos);
		blockEntity.serverTick(serverWorld);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt(WardConstants.ENERGY_NBT_KEY, energy);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		energy = WardEnergy.clamp(nbt.getInt(WardConstants.ENERGY_NBT_KEY));
	}

	private void serverTick(ServerWorld serverWorld) {
		if (!WardEnergy.isActive(energy)) {
			return;
		}
		long time = serverWorld.getTime();
		if (time % WardConstants.EFFECT_INTERVAL_TICKS == 0L) {
			applyResistance(serverWorld);
		}
		if (time % WardConstants.ENERGY_DRAIN_INTERVAL_TICKS == 0L) {
			setEnergy(WardEnergy.drain(energy, WitchWardConfig.get().wardDrainPer5Min));
		}
	}

	private void applyResistance(ServerWorld serverWorld) {
		for (PlayerEntity player : serverWorld.getPlayers()) {
			if (WardProtection.isInside(
					pos.getX(),
					pos.getY(),
					pos.getZ(),
					player.getX(),
					player.getY(),
					player.getZ(),
					WardConstants.protectionRadius()
			)) {
				player.addStatusEffect(new StatusEffectInstance(
						StatusEffects.RESISTANCE,
						WardConstants.RESISTANCE_DURATION_TICKS,
						WardConstants.RESISTANCE_AMPLIFIER,
						true,
						false,
						true
				));
			}
		}
	}

	boolean applyCharge(PlayerEntity player, ItemStack stack, int nextEnergy) {
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		int gain = nextEnergy - energy;
		setEnergy(WardEnergy.add(energy, WitchGearEffects.boostWardCharge(world, pos, gain)));
		playChargeEffects();
		if (world instanceof ServerWorld serverWorld) {
			WitchVfx.playWardCharge(serverWorld, pos, energy);
		}
		if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
			GuideTracker.complete(serverPlayer, GuideTask.CHARGE_WARD);
			if (energy >= WardConstants.MAX_ENERGY) {
				WitchAdvancements.grant(serverPlayer, "ward_full");
			}
		}
		WitchWardMod.LOGGER.debug("Charged ward stone at {} to {}", pos, energy);
		return true;
	}

	private void playChargeEffects() {
		if (!(world instanceof ServerWorld serverWorld)) {
			return;
		}
		double x = pos.getX() + 0.5D;
		double y = pos.getY() + 0.8D;
		double z = pos.getZ() + 0.5D;
		serverWorld.spawnParticles(PURPLE_DUST, x, y, z, 12, 0.35D, 0.35D, 0.35D, 0.01D);
		serverWorld.spawnParticles(CYAN_DUST, x, y, z, 12, 0.35D, 0.35D, 0.35D, 0.01D);
		serverWorld.playSound(null, pos, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 1.0F, 1.1F);
	}
}
