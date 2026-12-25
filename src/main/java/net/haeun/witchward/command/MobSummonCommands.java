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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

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
	public static LiteralArgumentBuilder<ServerCommandSource> branch() {
		return CommandManager.literal("summon")
				.then(CommandManager.argument("mob", StringArgumentType.word())
						.suggests(MobSummonCommands::suggestMobs)
						.executes(context -> summon(context, 1))
						.then(CommandManager.argument("count", IntegerArgumentType.integer(MobSummonRules.MIN_COUNT, MobSummonRules.MAX_COUNT))
								.executes(context -> summon(context, IntegerArgumentType.getInteger(context, "count")))));
	}

	private static CompletableFuture<Suggestions> suggestMobs(CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {
		for (String id : MobSummonRules.MOB_IDS) {
			if (id.startsWith(builder.getRemaining())) {
				builder.suggest(id);
			}
		}
		return builder.buildFuture();
	}

	private static int summon(CommandContext<ServerCommandSource> context, int requested) {
		ServerCommandSource source = context.getSource();
		String id = StringArgumentType.getString(context, "mob");
		if (!MobSummonRules.isKnown(id)) {
			source.sendError(Text.translatable("command.witch_ward.summon.unknown", id, String.join(", ", MobSummonRules.MOB_IDS)));
			return 0;
		}
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.translatable("command.witch_ward.summon.need_player"));
			return 0;
		}
		int count = MobSummonRules.clampCount(requested);
		ServerWorld world = player.getServerWorld();
		Vec3d ahead = player.getPos().add(Vec3d.fromPolar(0.0F, player.getYaw()).multiply(3.0D));
		int spawned = 0;
		for (int i = 0; i < count; i++) {
			if (spawnOne(world, player, id, ahead, i)) {
				spawned++;
			}
		}
		if (spawned == 0) {
			source.sendError(Text.translatable("command.witch_ward.summon.failed", id));
			return 0;
		}
		int total = spawned;
		source.sendFeedback(() -> Text.translatable("command.witch_ward.summon.success", Text.translatable(nameKey(id)), total), true);
		WitchWardMod.LOGGER.info("{} summoned {} x{}", player.getName().getString(), id, total);
		return spawned;
	}

	private static boolean spawnOne(ServerWorld world, ServerPlayerEntity player, String id, Vec3d ahead, int index) {
		EntityType<?> type = typeOf(id);
		Entity entity = type.create(world);
		if (entity == null) {
			WitchWardMod.LOGGER.warn("Failed to create summoned mob {}", id);
			return false;
		}
		double offset = (index - 0) * 1.5D;
		double x = ahead.x + offset;
		double z = ahead.z;
		entity.refreshPositionAndAngles(x, player.getY(), z, player.getYaw() + 180.0F, 0.0F);
		if (entity instanceof MobEntity mob) {
			mob.initialize(world, world.getLocalDifficulty(BlockPos.ofFloored(x, player.getY(), z)), SpawnReason.COMMAND, null, null);
			mob.setPersistent();
		}
		if (entity instanceof EclipseGuardianEntity) {
			entity.setCustomName(Text.translatable("entity.witch_ward.rift_guardian").formatted(Formatting.DARK_PURPLE));
			entity.setCustomNameVisible(true);
		}
		return world.spawnEntity(entity);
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
