package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.broom.BroomFuel;
import net.haeun.witchward.entity.BroomEntity;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 땅에 설치하면 비행 빗자루를 소환하는 아이템입니다.
 */
public class BroomItem extends Item {
	/**
	 * 빗자루 아이템을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public BroomItem(Settings settings) {
		super(settings);
	}

	/**
	 * 아이템에 저장된 연료를 읽습니다. 없으면 기본값 50입니다.
	 *
	 * @param stack 아이템
	 * @return 연료
	 */
	public static int readFuel(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		if (nbt == null || !nbt.contains(BroomFuel.NBT_KEY)) {
			return BroomFuel.DEFAULT;
		}
		return BroomFuel.clamp(nbt.getInt(BroomFuel.NBT_KEY));
	}

	/**
	 * 블록 위에 빗자루 엔티티를 소환합니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		PlayerEntity player = context.getPlayer();
		ItemStack stack = context.getStack();
		BlockPos placePos = context.getBlockPos().offset(context.getSide() == null ? Direction.UP : context.getSide());
		BroomEntity broom = ModEntities.BROOM.create(world);
		if (broom == null) {
			WitchWardMod.LOGGER.warn("Failed to create broom entity");
			return ActionResult.FAIL;
		}
		broom.refreshPositionAndAngles(placePos.getX() + 0.5D, placePos.getY() + 0.1D, placePos.getZ() + 0.5D, player == null ? 0.0F : player.getYaw(), 0.0F);
		broom.setFuel(readFuel(stack));
		world.spawnEntity(broom);
		if (player == null || !player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		WitchWardMod.LOGGER.info("Placed broom with fuel {}", broom.getFuel());
		return ActionResult.CONSUME;
	}

	/**
	 * 툴팁에 현재 마력을 표시합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁 목록
	 * @param context 툴팁 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.broom.fuel", readFuel(stack));
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.witch_broom.use");
	}
}
