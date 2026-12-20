package net.haeun.witchward.block.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.HerbDryingRackBlock;
import net.haeun.witchward.furniture.FurnitureRules;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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
	public static void tick(Level world, BlockPos pos, BlockState state, HerbDryingRackBlockEntity rack) {
		if (world.isClientSide) {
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
			rack.setChanged();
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
	public boolean tryHang(Player player, ItemStack stack) {
		if (!stack.is(ModItems.NIGHT_HERB) || drying || ready) {
			return false;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		drying = true;
		ready = false;
		progress = 0;
		setChanged();
		if (level != null) {
			syncVisual(level);
		}
		WitchWardMod.LOGGER.info("{} hung night herb at {}", player.getName().getString(), worldPosition);
		return true;
	}

	/**
	 * 완성된 말린 허브를 회수합니다.
	 *
	 * @param player 플레이어
	 * @return 회수했으면 true
	 */
	public boolean tryCollect(Player player) {
		if (!ready) {
			return false;
		}
		player.addItem(new ItemStack(ModItems.DRIED_NIGHT_HERB));
		ready = false;
		progress = 0;
		setChanged();
		if (level != null) {
			syncVisual(level);
			level.playSound(null, worldPosition, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.8F, 1.2F);
		}
		if (level instanceof ServerLevel serverWorld) {
			serverWorld.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.8D, worldPosition.getZ() + 0.5D, 6, 0.15D, 0.2D, 0.15D, 0.01D);
		}
		WitchWardMod.LOGGER.info("{} collected dried night herb at {}", player.getName().getString(), worldPosition);
		return true;
	}

	/**
	 * 파괴 시 걸려 있던 허브를 떨어뜨립니다.
	 *
	 * @param world 월드
	 */
	public void dropContents(Level world) {
		if (world.isClientSide) {
			return;
		}
		if (ready) {
			Block.popResource(world, worldPosition, new ItemStack(ModItems.DRIED_NIGHT_HERB));
		} else if (drying) {
			Block.popResource(world, worldPosition, new ItemStack(ModItems.NIGHT_HERB));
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
	public void syncVisual(Level world) {
		if (world.isClientSide) {
			return;
		}
		int dry = FurnitureRules.dryStage(drying, ready, progress);
		BlockState state = world.getBlockState(worldPosition);
		if (state.hasProperty(HerbDryingRackBlock.DRY) && state.getValue(HerbDryingRackBlock.DRY) != dry) {
			world.setBlock(worldPosition, state.setValue(HerbDryingRackBlock.DRY, dry), Block.UPDATE_ALL);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.putInt(PROGRESS_KEY, progress);
		nbt.putBoolean(DRYING_KEY, drying);
		nbt.putBoolean(READY_KEY, ready);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		progress = Math.max(0, nbt.getInt(PROGRESS_KEY));
		drying = nbt.getBoolean(DRYING_KEY);
		ready = nbt.getBoolean(READY_KEY);
	}
}
