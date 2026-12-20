package net.haeun.witchward.block.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.HerbDryingRackBlock;
import net.haeun.witchward.furniture.FurnitureRules;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 밤의 허브를 말려 말린 허브로 바꾸는 건조대입니다.
 */
public class HerbDryingRackBlockEntity extends BlockEntity {
	private static final String PROGRESS_KEY = "progress";
	private static final String DRYING_KEY = "drying";
	private static final String READY_KEY = "ready";

	private int progress;
	private boolean drying;
	private boolean ready;

	/**
	 * 건조대 블록 엔티티를 생성합니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public HerbDryingRackBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.HERB_DRYING_RACK, pos, state);
	}

	/**
	 * 건조 진행을 갱신합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param rack 건조대
	 */
	public static void tick(World world, BlockPos pos, BlockState state, HerbDryingRackBlockEntity rack) {
		if (world.isClient) {
			return;
		}
		if (rack.drying && !rack.ready) {
			rack.progress += FurnitureRules.dryStep(MoonPhaseHelper.isFullMoonNight(world));
			if (FurnitureRules.dryFinished(rack.progress)) {
				rack.drying = false;
				rack.ready = true;
				rack.progress = FurnitureRules.DRY_TICKS;
				WitchWardMod.LOGGER.info("Dried night herb finished at {}", pos);
			}
			rack.markDirty();
		}
		rack.syncVisual(world);
	}

	/**
	 * 밤의 허브를 걸어 건조를 시작합니다.
	 *
	 * @param player 플레이어
	 * @param stack 허브
	 * @return 시작했으면 true
	 */
	public boolean tryHang(PlayerEntity player, ItemStack stack) {
		if (!stack.isOf(ModItems.NIGHT_HERB) || drying || ready) {
			return false;
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		drying = true;
		ready = false;
		progress = 0;
		markDirty();
		if (world != null) {
			syncVisual(world);
		}
		WitchWardMod.LOGGER.info("{} hung night herb at {}", player.getName().getString(), pos);
		return true;
	}

	/**
	 * 완성된 말린 허브를 회수합니다.
	 *
	 * @param player 플레이어
	 * @return 회수했으면 true
	 */
	public boolean tryCollect(PlayerEntity player) {
		if (!ready) {
			return false;
		}
		player.giveItemStack(new ItemStack(ModItems.DRIED_NIGHT_HERB));
		ready = false;
		progress = 0;
		markDirty();
		if (world != null) {
			syncVisual(world);
			world.playSound(null, pos, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 0.8F, 1.2F);
		}
		if (world instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D, 6, 0.15D, 0.2D, 0.15D, 0.01D);
		}
		WitchWardMod.LOGGER.info("{} collected dried night herb at {}", player.getName().getString(), pos);
		return true;
	}

	/**
	 * 파괴 시 걸려 있던 허브를 떨어뜨립니다.
	 *
	 * @param world 월드
	 */
	public void dropContents(World world) {
		if (world.isClient) {
			return;
		}
		if (ready) {
			dropStack(world, new ItemStack(ModItems.DRIED_NIGHT_HERB));
		} else if (drying) {
			dropStack(world, new ItemStack(ModItems.NIGHT_HERB));
		}
		drying = false;
		ready = false;
		progress = 0;
	}

	/**
	 * 건조 진행에 맞춰 걸린 허브 모습을 바꿉니다.
	 *
	 * @param world 월드
	 */
	public void syncVisual(World world) {
		if (world.isClient) {
			return;
		}
		int dry = FurnitureRules.dryStage(drying, ready, progress);
		BlockState state = world.getBlockState(pos);
		if (state.contains(HerbDryingRackBlock.DRY) && state.get(HerbDryingRackBlock.DRY) != dry) {
			world.setBlockState(pos, state.with(HerbDryingRackBlock.DRY, dry));
		}
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt(PROGRESS_KEY, progress);
		nbt.putBoolean(DRYING_KEY, drying);
		nbt.putBoolean(READY_KEY, ready);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		progress = Math.max(0, nbt.getInt(PROGRESS_KEY));
		drying = nbt.getBoolean(DRYING_KEY);
		ready = nbt.getBoolean(READY_KEY);
	}

	private void dropStack(World world, ItemStack stack) {
		net.minecraft.util.ItemScatterer.spawn(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
	}
}
