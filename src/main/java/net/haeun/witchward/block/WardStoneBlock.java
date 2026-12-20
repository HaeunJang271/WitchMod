package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.DriedHerbCharge;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * 원소 파편으로 충전하는 결계석 블록입니다.
 */
public class WardStoneBlock extends BlockWithEntity {
	/**
	 * 결계석 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public WardStoneBlock(Settings settings) {
		super(settings);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new WardStoneBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return checkType(type, ModBlockEntities.WARD_STONE, WardStoneBlockEntity::tick);
	}

	@Override
	public ActionResult onUse(
			BlockState state,
			World world,
			BlockPos pos,
			PlayerEntity player,
			Hand hand,
			BlockHitResult hit
	) {
		if (!(world.getBlockEntity(pos) instanceof WardStoneBlockEntity wardStone)) {
			return ActionResult.PASS;
		}

		ItemStack stack = player.getStackInHand(hand);
		if (ModItems.isElementShard(stack.getItem())) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return wardStone.tryCharge(player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
		}
		if (stack.isOf(ModItems.NIGHT_HERB)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return wardStone.tryHerbCharge(player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
		}
		if (stack.isOf(ModItems.DRIED_NIGHT_HERB)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return DriedHerbCharge.tryCharge(wardStone, player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
		}
		if (stack.isOf(ModItems.WARD_OIL)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return wardStone.tryOilCharge(player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
		}
		if (stack.isOf(ModItems.ECLIPSE_CORE)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			return wardStone.tryEclipseCharge(player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
		}

		if (stack.isEmpty() && isInspectHand(player, hand)) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			wardStone.showStatus(player);
			return ActionResult.CONSUME;
		}

		return ActionResult.PASS;
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (!(world.getBlockEntity(pos) instanceof WardStoneBlockEntity wardStone) || wardStone.getEnergy() <= 0) {
			return;
		}
		if (random.nextInt(4) != 0) {
			return;
		}
		world.addParticle(
				ParticleTypes.ENCHANT,
				pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D,
				pos.getY() + 0.85D,
				pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.4D,
				0.0D,
				0.04D,
				0.0D
		);
	}

	private static boolean isInspectHand(PlayerEntity player, Hand hand) {
		if (hand == Hand.MAIN_HAND) {
			return true;
		}
		return player.getMainHandStack().isEmpty();
	}
}
