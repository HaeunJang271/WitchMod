package net.haeun.witchward.combat;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.haeun.witchward.item.AstralScytheItem;
import net.haeun.witchward.item.AstralScytheRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;

/**
 * 보스 판정 태그와 보스전 피해 보정입니다.
 */
public final class WitchDamage {
	/** 데이터팩으로 늘릴 수 있는 보스 목록입니다. */
	public static final TagKey<EntityType<?>> BOSSES = TagKey.of(RegistryKeys.ENTITY_TYPE, WitchWardMod.id("bosses"));

	private WitchDamage() {
	}

	/**
	 * 보스 태그에 든 엔티티인지 확인합니다.
	 *
	 * @param entity 대상
	 * @return 보스이면 true
	 */
	public static boolean isBoss(Entity entity) {
		return entity != null && entity.getType().isIn(BOSSES);
	}

	/**
	 * 화염 저항으로 막을 수 있는 화염 피해를 만듭니다.
	 *
	 * @param world 서버 월드
	 * @param attacker 공격자
	 * @return 화염 피해 원인
	 */
	public static DamageSource fire(ServerWorld world, Entity attacker) {
		return new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(DamageTypes.FIREBALL), attacker);
	}

	/**
	 * 성운의 일식 낫으로 보스를 때리면 피해를 올립니다.
	 *
	 * @param target 맞는 대상
	 * @param source 피해 원인
	 * @param amount 원래 피해
	 * @return 보정된 피해
	 */
	public static float scaleAgainstBoss(LivingEntity target, DamageSource source, float amount) {
		if (source == null || !isBoss(target) || !isAstralHit(source)) {
			return amount;
		}
		return amount * AstralScytheRules.BOSS_DAMAGE;
	}

	private static boolean isAstralHit(DamageSource source) {
		if (source.getSource() instanceof EclipseSlashEntity slash) {
			return slash.isAstral();
		}
		return source.getSource() == source.getAttacker()
				&& source.getAttacker() instanceof PlayerEntity player
				&& player.getMainHandStack().getItem() instanceof AstralScytheItem;
	}
}
