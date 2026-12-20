package net.haeun.witchward.block.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.HerbPotBlock;
import net.haeun.witchward.furniture.FurnitureRules;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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
	public static void tick(Level world, BlockPos pos, BlockState state, HerbPotBlockEntity pot) {
		if (world.isClientSide || pot.stage != HerbPotBlock.STAGE_GROWING) {
			return;
		}
		pot.progress++;
		if (FurnitureRules.potMature(pot.progress)) {
			pot.setStage(world, HerbPotBlock.STAGE_MATURE);
			WitchWardMod.LOGGER.info("Herb pot matured at {}", pos);
			return;
		}
		pot.setChanged();
	}

	/**
	 * 밤의 허브를 심습니다.
	 *
	 * @param player 플레이어
	 * @param stack 허브
	 * @return 심었으면 true
	 */
	public boolean tryPlant(Player player, ItemStack stack) {
		if (!stack.is(ModItems.NIGHT_HERB) || stage != HerbPotBlock.STAGE_EMPTY || level == null) {
			return false;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		progress = 0;
		setStage(level, HerbPotBlock.STAGE_GROWING);
		WitchWardMod.LOGGER.info("{} planted night herb at {}", player.getName().getString(), worldPosition);
		return true;
	}

	/**
	 * 성장 중인 허브를 즉시 다 키웁니다.
	 *
	 * @param player 플레이어
	 * @param stack 뼛가루 또는 달빛 이슬
	 * @return 성장시켰으면 true
	 */
	public boolean tryBoost(Player player, ItemStack stack) {
		if (stage != HerbPotBlock.STAGE_GROWING || level == null) {
			return false;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		progress = FurnitureRules.POT_GROW_TICKS;
		setStage(level, HerbPotBlock.STAGE_MATURE);
		WitchWardMod.LOGGER.info("{} boosted herb pot at {}", player.getName().getString(), worldPosition);
		return true;
	}

	/**
	 * 다 자란 허브를 수확합니다.
	 *
	 * @param player 플레이어
	 * @return 수확했으면 true
	 */
	public boolean tryHarvest(Player player) {
		if (stage != HerbPotBlock.STAGE_MATURE || level == null) {
			return false;
		}
		player.addItem(new ItemStack(ModItems.NIGHT_HERB, FurnitureRules.POT_HARVEST_COUNT));
		progress = 0;
		setStage(level, HerbPotBlock.STAGE_EMPTY);
		WitchWardMod.LOGGER.info("{} harvested herb pot at {}", player.getName().getString(), worldPosition);
		return true;
	}

	/**
	 * 파괴 시 심긴 허브를 떨어뜨립니다.
	 *
	 * @param world 월드
	 */
	public void dropContents(Level world) {
		if (world.isClientSide || stage == HerbPotBlock.STAGE_EMPTY) {
			return;
		}
		int count = stage == HerbPotBlock.STAGE_MATURE ? FurnitureRules.POT_HARVEST_COUNT : 1;
		Block.popResource(world, worldPosition, new ItemStack(ModItems.NIGHT_HERB, count));
		stage = HerbPotBlock.STAGE_EMPTY;
		progress = 0;
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.putInt(PROGRESS_KEY, progress);
		nbt.putInt(STAGE_KEY, stage);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		progress = Math.max(0, nbt.getInt(PROGRESS_KEY));
		stage = Math.max(HerbPotBlock.STAGE_EMPTY, Math.min(HerbPotBlock.STAGE_MATURE, nbt.getInt(STAGE_KEY)));
	}

	private void setStage(Level world, int nextStage) {
		stage = nextStage;
		BlockState state = world.getBlockState(worldPosition);
		if (state.hasProperty(HerbPotBlock.STAGE)) {
			world.setBlock(worldPosition, state.setValue(HerbPotBlock.STAGE, nextStage), Block.UPDATE_ALL);
		}
		setChanged();
	}
}
