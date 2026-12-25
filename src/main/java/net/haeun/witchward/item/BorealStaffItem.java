package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.ability.AbilityCooldowns;
import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * 빙결의 인장으로 만드는 지팡이입니다. 한 대상을 얼려 묶거나 주변에 냉기 폭발을 일으킵니다.
 */
public class BorealStaffItem extends Item {
	/**
	 * 극야의 지팡이를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public BorealStaffItem(Settings settings) {
		super(settings);
	}

	/**
	 * 우클릭으로 빙결 광선을, Shift+우클릭으로 냉기 폭발을 씁니다.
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
		boolean burst = user.isSneaking();
		AbilityCooldowns cooldowns = burst ? AbilityCooldowns.STAFF_BURST : AbilityCooldowns.STAFF_BIND;
		int remaining = cooldowns.remaining(user.getUuid(), world.getTime());
		if (remaining > 0) {
			user.sendMessage(Text.translatable(
					burst ? "message.witch_ward.staff.burst_cooldown" : "message.witch_ward.staff.bind_cooldown",
					AbilityCooldowns.seconds(remaining)
			), true);
			return TypedActionResult.fail(stack);
		}
		cooldowns.start(user.getUuid(), world.getTime(), burst ? BossGearRules.STAFF_BURST_COOLDOWN : BossGearRules.STAFF_BIND_COOLDOWN);
		if (burst) {
			burst(serverWorld, user);
		} else {
			bind(serverWorld, user);
		}
		user.swingHand(hand, true);
		stack.damage(burst ? 3 : 1, user, player ->
				player.sendEquipmentBreakStatus(hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return TypedActionResult.consume(stack);
	}

	private static void bind(ServerWorld world, PlayerEntity user) {
		Vec3d start = user.getEyePos();
		Vec3d reach = user.getRotationVec(1.0F).multiply(BossGearRules.STAFF_BIND_RANGE);
		Vec3d end = world.raycast(new RaycastContext(
				start, start.add(reach), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user
		)).getPos();
		EntityHitResult hit = ProjectileUtil.getEntityCollision(
				world,
				user,
				start,
				end,
				user.getBoundingBox().stretch(reach).expand(1.0D),
				entity -> entity instanceof LivingEntity living && EclipseScytheSlash.canHit(user, living),
				0.5F
		);
		if (hit != null && hit.getEntity() instanceof LivingEntity target) {
			end = target.getBoundingBox().getCenter();
			target.timeUntilRegen = 0;
			target.damage(world.getDamageSources().indirectMagic(user, user), BossGearRules.STAFF_BIND_DAMAGE);
			chill(target, user, BossGearRules.STAFF_BIND_TICKS, 9);
		}
		Vec3d line = end.subtract(start);
		int points = Math.max(1, (int) (line.length() * 2.0D));
		for (int i = 1; i <= points; i++) {
			Vec3d point = start.add(line.multiply(i / (double) points));
			world.spawnParticles(ParticleTypes.SNOWFLAKE, point.x, point.y - 0.2D, point.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
		}
		world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 1.6F);
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_HURT_FREEZE, SoundCategory.PLAYERS, 0.7F, 1.2F);
	}

	private static void burst(ServerWorld world, PlayerEntity user) {
		double radius = BossGearRules.STAFF_BURST_RADIUS;
		for (LivingEntity target : world.getEntitiesByClass(
				LivingEntity.class,
				user.getBoundingBox().expand(radius),
				entity -> EclipseScytheSlash.canHit(user, entity) && entity.squaredDistanceTo(user) <= radius * radius
		)) {
			target.timeUntilRegen = 0;
			target.damage(world.getDamageSources().indirectMagic(user, user), BossGearRules.STAFF_BURST_DAMAGE);
			chill(target, user, BossGearRules.STAFF_BIND_TICKS, 4);
			target.takeKnockback(0.8D, user.getX() - target.getX(), user.getZ() - target.getZ());
		}
		world.spawnParticles(ParticleTypes.SNOWFLAKE, user.getX(), user.getY() + 0.8D, user.getZ(), 160, radius * 0.45D, 0.6D, radius * 0.45D, 0.1D);
		world.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getY() + 0.4D, user.getZ(), 40, radius * 0.4D, 0.2D, radius * 0.4D, 0.05D);
		world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.2F, 0.6F);
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.6F, 1.6F);
	}

	private static void chill(LivingEntity target, PlayerEntity user, int ticks, int amplifier) {
		// 보스는 완전히 묶이지 않고 살짝 느려지기만 합니다.
		int slow = WitchDamage.isBoss(target) ? 0 : amplifier;
		target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, slow), user);
		target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ticks, 0), user);
		if (target.canFreeze()) {
			target.setFrozenTicks(BossGearRules.STAFF_FREEZE_TICKS);
		}
	}

	@Override
	public boolean canRepair(ItemStack stack, ItemStack ingredient) {
		return ingredient.isOf(ModItems.AIR_SHARD) || super.canRepair(stack, ingredient);
	}

	@Override
	public int getEnchantability() {
		return 15;
	}

	/**
	 * 극야의 지팡이 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "boreal_staff");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.boreal_staff.burst");
	}
}
