package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 마지막 웨이브에 나오는 밤의 균열 수호자를 만듭니다.
 */
public final class AnomalyBoss {
	public static final String BOSS_TAG = "witch_ward_rift_guardian";
	public static final double MAX_HEALTH = 80.0D;

	private AnomalyBoss() {
	}

	/**
	 * 지정 위치에 네임드 보스를 소환합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 소환 위치
	 * @return 소환된 보스, 실패하면 null
	 */
	public static WitherSkeleton spawn(ServerLevel world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped rift guardian spawn because world or pos was null");
			return null;
		}
		WitherSkeleton boss = EntityType.WITHER_SKELETON.create(world);
		if (boss == null) {
			WitchWardMod.LOGGER.warn("Failed to create rift guardian");
			return null;
		}
		boss.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.random.nextFloat() * 360.0F, 0.0F);
		boss.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
		boss.setPersistenceRequired();
		AnomalyMobTags.mark(boss);
		boss.addTag(BOSS_TAG);
		equip(boss);
		boss.setCustomName(Component.translatable("entity.witch_ward.rift_guardian").withStyle(ChatFormatting.DARK_PURPLE));
		boss.setCustomNameVisible(true);
		boss.setGlowingTag(true);
		world.addFreshEntity(boss);
		WitchWardMod.LOGGER.info("Spawned rift guardian at {}", pos);
		return boss;
	}

	/**
	 * 보스인지 확인합니다.
	 *
	 * @param entity 대상
	 * @return 보스 태그가 있으면 true
	 */
	public static boolean isBoss(Entity entity) {
		return entity != null && entity.getTags().contains(BOSS_TAG);
	}

	private static void equip(WitherSkeleton boss) {
		var health = boss.getAttribute(Attributes.MAX_HEALTH);
		if (health == null) {
			WitchWardMod.LOGGER.warn("Rift guardian is missing max health");
		} else {
			health.setBaseValue(MAX_HEALTH);
			boss.setHealth(boss.getMaxHealth());
		}
		var armor = boss.getAttribute(Attributes.ARMOR);
		if (armor != null) {
			armor.setBaseValue(8.0D);
		}
		var damage = boss.getAttribute(Attributes.ATTACK_DAMAGE);
		if (damage != null) {
			damage.setBaseValue(8.0D);
		}
		boss.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
		boss.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
		boss.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
		boss.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
		boss.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			boss.setDropChance(slot, 0.0F);
		}
	}
}
