package net.haeun.witchward.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.concurrent.CompletableFuture;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

/**
 * 모드의 자체 몹을 플레이어 앞에 소환하는 명령어입니다.
 */
public final class MobSummonCommands {
	private MobSummonCommands() {
	}

	/**
	 * {@code /witchward summon <mob> [count]} 가지를 만듭니다.
	 *
	 * @return 명령어 가지
	 */
	public static LiteralArgumentBuilder<CommandSourceStack> branch() {
		return Commands.literal("summon")
				.then(Commands.argument("mob", StringArgumentType.word())
						.suggests(MobSummonCommands::suggestMobs)
						.executes(context -> summon(context, 1))
						.then(Commands.argument("count", IntegerArgumentType.integer(MobSummonRules.MIN_COUNT, MobSummonRules.MAX_COUNT))
								.executes(context -> summon(context, IntegerArgumentType.getInteger(context, "count")))));
	}

	private static CompletableFuture<Suggestions> suggestMobs(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
		for (String id : MobSummonRules.MOB_IDS) {
			if (id.startsWith(builder.getRemaining())) {
				builder.suggest(id);
			}
		}
		return builder.buildFuture();
	}

	private static int summon(CommandContext<CommandSourceStack> context, int requested) {
		CommandSourceStack source = context.getSource();
		String id = StringArgumentType.getString(context, "mob");
		if (!MobSummonRules.isKnown(id)) {
			source.sendFailure(Component.translatable("command.witch_ward.summon.unknown", id, String.join(", ", MobSummonRules.MOB_IDS)));
			return 0;
		}
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			source.sendFailure(Component.translatable("command.witch_ward.summon.need_player"));
			return 0;
		}
		int count = MobSummonRules.clampCount(requested);
		ServerLevel world = player.serverLevel();
		Vec3 ahead = player.position().add(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(3.0D));
		int spawned = 0;
		for (int i = 0; i < count; i++) {
			if (spawnOne(world, player, id, ahead, i)) {
				spawned++;
			}
		}
		if (spawned == 0) {
			source.sendFailure(Component.translatable("command.witch_ward.summon.failed", id));
			return 0;
		}
		int total = spawned;
		source.sendSuccess(() -> Component.translatable("command.witch_ward.summon.success", Component.translatable(nameKey(id)), total), true);
		WitchWardMod.LOGGER.info("{} summoned {} x{}", player.getName().getString(), id, total);
		return spawned;
	}

	private static boolean spawnOne(ServerLevel world, ServerPlayer player, String id, Vec3 ahead, int index) {
		EntityType<?> type = typeOf(id);
		Entity entity = type.create(world);
		if (entity == null) {
			WitchWardMod.LOGGER.warn("Failed to create summoned mob {}", id);
			return false;
		}
		double x = ahead.x + index * 1.5D;
		double z = ahead.z;
		entity.moveTo(x, player.getY(), z, player.getYRot() + 180.0F, 0.0F);
		if (entity instanceof Mob mob) {
			mob.finalizeSpawn(world, world.getCurrentDifficultyAt(BlockPos.containing(x, player.getY(), z)), MobSpawnType.COMMAND, null, null);
			mob.setPersistenceRequired();
		}
		if (entity instanceof EclipseGuardianEntity) {
			entity.setCustomName(Component.translatable("entity.witch_ward.rift_guardian").withStyle(ChatFormatting.DARK_PURPLE));
			entity.setCustomNameVisible(true);
		}
		return world.addFreshEntity(entity);
	}

	private static EntityType<?> typeOf(String id) {
		return switch (id) {
			case MobSummonRules.ASHEN_WRAITH -> ModEntities.ASHEN_WRAITH;
			case MobSummonRules.THORN_GOLEM -> ModEntities.THORN_GOLEM;
			case MobSummonRules.FAMILIAR -> ModEntities.FAMILIAR;
			case MobSummonRules.CINDER_IMP -> ModEntities.CINDER_IMP;
			case MobSummonRules.SWAMP_WIDOW -> ModEntities.SWAMP_WIDOW;
			case MobSummonRules.FROST_REVENANT -> ModEntities.FROST_REVENANT;
			case MobSummonRules.VOID_ACOLYTE -> ModEntities.VOID_ACOLYTE;
			case MobSummonRules.MIRE_MATRIARCH -> ModEntities.MIRE_MATRIARCH;
			case MobSummonRules.BOREAL_MONARCH -> ModEntities.BOREAL_MONARCH;
			case MobSummonRules.SOLAR_PHARAOH -> ModEntities.SOLAR_PHARAOH;
			default -> ModEntities.ECLIPSE_GUARDIAN;
		};
	}

	private static String nameKey(String id) {
		if (MobSummonRules.ECLIPSE_GUARDIAN.equals(id)) {
			return "entity.witch_ward.rift_guardian";
		}
		return "entity.witch_ward." + id;
	}
}
