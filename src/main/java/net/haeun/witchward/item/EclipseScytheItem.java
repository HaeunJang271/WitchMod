package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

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
		super(ToolMaterials.NETHERITE, EclipseScytheRules.ATTACK_DAMAGE_BONUS, EclipseScytheRules.ATTACK_SPEED, settings);
	}

	/**
	 * 적중 시 20% 확률로 위더 I을 3초 동안 걸고 보라색 파티클을 냅니다.
	 *
	 * @param stack 사용한 낫
	 * @param target 맞은 대상
	 * @param attacker 공격자
	 * @return 기본 검 적중 처리 결과
	 */
	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.getWorld() instanceof ServerWorld world && EclipseScytheRules.appliesWither(attacker.getRandom().nextFloat())) {
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, EclipseScytheRules.WITHER_TICKS, 0), attacker);
			world.spawnParticles(ParticleTypes.WITCH, target.getX(), target.getBodyY(0.6D), target.getZ(), 16, 0.35D, 0.45D, 0.35D, 0.05D);
		}
		return super.postHit(stack, target, attacker);
	}

	/**
	 * 우클릭으로 전방 균열 참격을 사용합니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param hand 사용한 손
	 * @return 사용 결과
	 */
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(this)) {
			return TypedActionResult.fail(stack);
		}
		user.swingHand(hand, true);
		if (world instanceof ServerWorld serverWorld) {
			EclipseScytheSlash.perform(serverWorld, user);
			stack.damage(1, user, player -> player.sendEquipmentBreakStatus(hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
			user.getItemCooldownManager().set(this, EclipseScytheRules.COOLDOWN_TICKS);
		}
		return TypedActionResult.success(stack, world.isClient());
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
	}
}
