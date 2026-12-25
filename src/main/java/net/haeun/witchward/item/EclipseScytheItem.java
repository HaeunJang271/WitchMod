package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.ability.AbilityCooldowns;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 세 보스 코어로 만드는 최종 무기 일식의 낫입니다.
 */
public class EclipseScytheItem extends SwordItem {
	/**
	 * 일식의 낫을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public EclipseScytheItem(Settings settings) {
		this(EclipseScytheRules.ATTACK_DAMAGE_BONUS, EclipseScytheRules.ATTACK_SPEED, settings);
	}

	/**
	 * 상위 낫이 능력치를 바꿔 생성할 때 씁니다.
	 *
	 * @param damageBonus 재질 공격력에 더할 값
	 * @param attackSpeed 공격 속도 보정
	 * @param settings 아이템 설정
	 */
	protected EclipseScytheItem(int damageBonus, float attackSpeed, Settings settings) {
		super(ToolMaterials.NETHERITE, damageBonus, attackSpeed, settings);
	}

	/**
	 * 적중 시 위더 II를 3초, 어둠을 2초 동안 걸고 보라색 파티클을 냅니다.
	 *
	 * @param stack 사용한 낫
	 * @param target 맞은 대상
	 * @param attacker 공격자
	 * @return 기본 검 적중 처리 결과
	 */
	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.getWorld() instanceof ServerWorld world) {
			target.addStatusEffect(new StatusEffectInstance(
					StatusEffects.WITHER, EclipseScytheRules.MELEE_WITHER_TICKS, EclipseScytheRules.MELEE_WITHER_AMPLIFIER
			), attacker);
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, EclipseScytheRules.MELEE_DARKNESS_TICKS, 0), attacker);
			world.spawnParticles(ParticleTypes.WITCH, target.getX(), target.getBodyY(0.6D), target.getZ(), 16, 0.35D, 0.45D, 0.35D, 0.05D);
		}
		return super.postHit(stack, target, attacker);
	}

	/**
	 * 우클릭으로 초승달 참격을 날리고, Shift+우클릭으로 주변을 벱니다.
	 * 두 기술은 쿨다운이 달라 바닐라 아이템 쿨다운 대신 기술별 쿨다운을 씁니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param hand 사용한 손
	 * @return 사용 결과
	 */
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.consume(stack);
		}
		boolean sweep = user.isSneaking();
		AbilityCooldowns cooldowns = sweep ? AbilityCooldowns.SCYTHE_SWEEP : AbilityCooldowns.SCYTHE_SLASH;
		int remaining = cooldowns.remaining(user.getUuid(), world.getTime());
		if (remaining > 0) {
			user.sendMessage(Text.translatable(
					sweep ? "message.witch_ward.scythe.sweep_cooldown" : "message.witch_ward.scythe.slash_cooldown",
					AbilityCooldowns.seconds(remaining)
			), true);
			return TypedActionResult.fail(stack);
		}
		cooldowns.start(
				user.getUuid(),
				world.getTime(),
				sweep ? EclipseScytheRules.SWEEP_COOLDOWN_TICKS : EclipseScytheRules.SLASH_COOLDOWN_TICKS
		);
		if (sweep) {
			performSweep(serverWorld, user, stack);
		} else {
			performSlash(serverWorld, user, stack);
		}
		user.swingHand(hand, true);
		stack.damage(1, user, player -> player.sendEquipmentBreakStatus(hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return TypedActionResult.consume(stack);
	}

	/**
	 * 우클릭 참격을 실행합니다.
	 *
	 * @param world 서버 월드
	 * @param user 사용자
	 * @param stack 사용한 낫
	 */
	protected void performSlash(ServerWorld world, PlayerEntity user, ItemStack stack) {
		EclipseScytheSlash.launch(world, user, stack);
	}

	/**
	 * Shift+우클릭 광역 베기를 실행합니다.
	 *
	 * @param world 서버 월드
	 * @param user 사용자
	 * @param stack 사용한 낫
	 */
	protected void performSweep(ServerWorld world, PlayerEntity user, ItemStack stack) {
		EclipseScytheSlash.sweep(world, user, stack, EclipseScytheRules.SWEEP_DAMAGE);
	}

	/**
	 * 일식의 낫 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "eclipse_scythe");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.eclipse_scythe.sweep");
	}
}
