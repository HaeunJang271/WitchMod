package net.haeun.witchward.item;

import java.util.Optional;

import net.haeun.witchward.divination.DivinationEffects;
import net.haeun.witchward.gear.WitchGearEffects;
import net.haeun.witchward.divination.ReadingTargetFinder;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 점술 아이템의 쿨다운, 서버 실행, 연출을 공통 처리합니다.
 */
public final class DivinationUse {
	private DivinationUse() {
	}

	/**
	 * 쿨다운을 확인한 뒤 자신에게 점술을 실행합니다.
	 *
	 * @param item 사용한 아이템
	 * @param cooldownTicks 쿨다운 틱
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @param action 서버에서 실행할 점술
	 * @return 사용 결과
	 */
	public static TypedActionResult<ItemStack> use(
			Item item,
			int cooldownTicks,
			World world,
			PlayerEntity user,
			Hand hand,
			ReadingAction action
	) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(world instanceof ServerWorld serverWorld) || !(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.pass(stack);
		}
		if (player.getItemCooldownManager().isCoolingDown(item)) {
			return TypedActionResult.fail(stack);
		}
		action.read(serverWorld, player, player);
		player.getItemCooldownManager().set(item, WitchGearEffects.divinationCooldown(player, cooldownTicks));
		playEffects(serverWorld, player);
		return TypedActionResult.success(stack);
	}

	/**
	 * 점술 테이블을 우클릭하면 상대에게 리딩합니다.
	 *
	 * @param item 사용한 아이템
	 * @param cooldownTicks 쿨다운 틱
	 * @param context 사용 문맥
	 * @param action 서버에서 실행할 점술
	 * @return 처리 결과
	 */
	public static ActionResult useOnTable(
			Item item,
			int cooldownTicks,
			ItemUsageContext context,
			ReadingAction action
	) {
		if (!context.getWorld().getBlockState(context.getBlockPos()).isOf(ModBlocks.READING_TABLE)) {
			return ActionResult.PASS;
		}
		if (context.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		if (!(context.getWorld() instanceof ServerWorld serverWorld) || !(context.getPlayer() instanceof ServerPlayerEntity reader)) {
			return ActionResult.PASS;
		}
		if (reader.getItemCooldownManager().isCoolingDown(item)) {
			return ActionResult.FAIL;
		}
		Optional<ServerPlayerEntity> target = ReadingTargetFinder.find(serverWorld, reader, context.getBlockPos());
		if (target.isEmpty()) {
			reader.sendMessage(Text.translatable("message.witch_ward.reading.no_target"), true);
			return ActionResult.CONSUME;
		}
		action.read(serverWorld, reader, target.get());
		reader.getItemCooldownManager().set(item, WitchGearEffects.divinationCooldown(reader, cooldownTicks));
		playEffects(serverWorld, target.get());
		return ActionResult.CONSUME;
	}

	private static void playEffects(ServerWorld world, ServerPlayerEntity player) {
		var pos = DivinationEffects.effectPos(player);
		world.spawnParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 18, 0.35D, 0.45D, 0.35D, 0.02D);
		world.spawnParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 8, 0.25D, 0.35D, 0.25D, 0.01D);
		world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9F, 1.2F);
	}

	/**
	 * 서버에서 실행되는 점술 동작입니다.
	 */
	@FunctionalInterface
	public interface ReadingAction {
		/**
		 * 점술을 실행합니다.
		 *
		 * @param world 서버 월드
		 * @param reader 리딩한 플레이어
		 * @param subject 리딩을 받는 플레이어
		 */
		void read(ServerWorld world, ServerPlayerEntity reader, ServerPlayerEntity subject);
	}
}
