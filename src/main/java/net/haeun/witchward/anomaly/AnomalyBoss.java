package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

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
	public static MobEntity spawn(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped rift guardian spawn because world or pos was null");
			return null;
		}
		MobEntity boss = EntityType.WITHER_SKELETON.create(world);
		if (boss == null) {
			WitchWardMod.LOGGER.warn("Failed to create rift guardian");
			return null;
		}
		boss.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.random.nextFloat() * 360.0F, 0.0F);
		boss.initialize(world, world.getLocalDifficulty(pos), SpawnReason.EVENT, null, null);
		boss.setPersistent();
		AnomalyMobTags.mark(boss);
		boss.addCommandTag(BOSS_TAG);
		equip(boss);
		boss.setCustomName(Text.translatable("entity.witch_ward.rift_guardian").formatted(Formatting.DARK_PURPLE));
		boss.setCustomNameVisible(true);
		boss.setGlowing(true);
		world.spawnEntity(boss);
		WitchWardMod.LOGGER.info("Spawned rift guardian at {}", pos);
		return boss;
	}

	/**
	 * 보스인지 확인합니다.
	 *
	 * @param entity 대상
	 * @return 보스 태그가 있으면 true
	 */
	public static boolean isBoss(net.minecraft.entity.Entity entity) {
		return entity != null && entity.getCommandTags().contains(BOSS_TAG);
	}

	private static void equip(MobEntity boss) {
		var health = boss.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (health == null) {
			WitchWardMod.LOGGER.warn("Rift guardian is missing max health");
		} else {
			health.setBaseValue(MAX_HEALTH);
			boss.setHealth(boss.getMaxHealth());
		}
		var armor = boss.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
		if (armor != null) {
			armor.setBaseValue(8.0D);
		}
		var damage = boss.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
		if (damage != null) {
			damage.setBaseValue(8.0D);
		}
		boss.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
		boss.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
		boss.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
		boss.equipStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
		boss.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			boss.setEquipmentDropChance(slot, 0.0F);
		}
	}
}
