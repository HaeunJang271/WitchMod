package net.haeun.witchward.block.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.HerbPotBlock;
import net.haeun.witchward.furniture.FurnitureRules;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 약초 화분의 심기와 성장 타이머를 담당합니다.
 */
public class HerbPotBlockEntity extends BlockEntity {
	private static final String PROGRESS_KEY = "progress";
	private static final String STAGE_KEY = "stage";

	private int progress;
	private int stage;

	/**
	 * 화분 블록 엔티티를 생성합니다.
	 *
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public HerbPotBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.HERB_POT, pos, state);
	}

	/**
	 * 심긴 허브를 성장시킵니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 * @param pot 화분
	 */
	public static void tick(World world, BlockPos pos, BlockState state, HerbPotBlockEntity pot) {
		if (world.isClient || pot.stage != HerbPotBlock.STAGE_GROWING) {
			return;
		}
		pot.progress++;
		if (FurnitureRules.potMature(pot.progress)) {
			pot.setStage(world, HerbPotBlock.STAGE_MATURE);
			WitchWardMod.LOGGER.info("Herb pot matured at {}", pos);
			return;
		}
		pot.markDirty();
	}

	/**
	 * 밤의 허브를 심습니다.
	 *
	 * @param player 플레이어
	 * @param stack 허브
	 * @return 심었으면 true
	 */
	public boolean tryPlant(PlayerEntity player, ItemStack stack) {
		if (!stack.isOf(ModItems.NIGHT_HERB) || stage != HerbPotBlock.STAGE_EMPTY || world == null) {
			return false;
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		progress = 0;
		setStage(world, HerbPotBlock.STAGE_GROWING);
		WitchWardMod.LOGGER.info("{} planted night herb at {}", player.getName().getString(), pos);
		return true;
	}

	/**
	 * 성장 중인 허브를 즉시 다 키웁니다.
	 *
	 * @param player 플레이어
	 * @param stack 뼛가루 또는 달빛 이슬
	 * @return 성장시켰으면 true
	 */
	public boolean tryBoost(PlayerEntity player, ItemStack stack) {
		if (stage != HerbPotBlock.STAGE_GROWING || world == null) {
			return false;
		}
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		progress = FurnitureRules.POT_GROW_TICKS;
		setStage(world, HerbPotBlock.STAGE_MATURE);
		WitchWardMod.LOGGER.info("{} boosted herb pot at {}", player.getName().getString(), pos);
		return true;
	}

	/**
	 * 다 자란 허브를 수확합니다.
	 *
	 * @param player 플레이어
	 * @return 수확했으면 true
	 */
	public boolean tryHarvest(PlayerEntity player) {
		if (stage != HerbPotBlock.STAGE_MATURE || world == null) {
			return false;
		}
		player.giveItemStack(new ItemStack(ModItems.NIGHT_HERB, FurnitureRules.POT_HARVEST_COUNT));
		progress = 0;
		setStage(world, HerbPotBlock.STAGE_EMPTY);
		WitchWardMod.LOGGER.info("{} harvested herb pot at {}", player.getName().getString(), pos);
		return true;
	}

	/**
	 * 파괴 시 심긴 허브를 떨어뜨립니다.
	 *
	 * @param world 월드
	 */
	public void dropContents(World world) {
		if (world.isClient || stage == HerbPotBlock.STAGE_EMPTY) {
			return;
		}
		int count = stage == HerbPotBlock.STAGE_MATURE ? FurnitureRules.POT_HARVEST_COUNT : 1;
		net.minecraft.util.ItemScatterer.spawn(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, new ItemStack(ModItems.NIGHT_HERB, count));
		stage = HerbPotBlock.STAGE_EMPTY;
		progress = 0;
	}

	/**
	 * 현재 성장 단계를 반환합니다.
	 *
	 * @return 0~2
	 */
	public int getStage() {
		return stage;
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt(PROGRESS_KEY, progress);
		nbt.putInt(STAGE_KEY, stage);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		progress = Math.max(0, nbt.getInt(PROGRESS_KEY));
		stage = Math.max(HerbPotBlock.STAGE_EMPTY, Math.min(HerbPotBlock.STAGE_MATURE, nbt.getInt(STAGE_KEY)));
	}

	private void setStage(World world, int nextStage) {
		stage = nextStage;
		BlockState state = world.getBlockState(pos);
		if (state.contains(HerbPotBlock.STAGE)) {
			world.setBlockState(pos, state.with(HerbPotBlock.STAGE, nextStage));
		}
		markDirty();
	}
}
