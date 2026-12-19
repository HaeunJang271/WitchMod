package net.haeun.witchward.anomaly;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * 이변 관련 채팅, 타이틀, 효과음을 보냅니다.
 */
public final class AnomalyAnnouncer {
	/**
	 * 예고 메시지를 전체 플레이어에게 보냅니다.
	 *
	 * @param world 오버월드
	 */
	public void announceWarning(ServerLevel world) {
		announceWarning(world, false);
	}

	/**
	 * 예고 메시지를 전체 플레이어에게 보냅니다.
	 *
	 * @param world 오버월드
	 * @param greater 그믐달 대이변이면 true
	 */
	public void announceWarning(ServerLevel world, boolean greater) {
		if (greater) {
			MutableComponent greaterMessage = Component.translatable("message.witch_ward.anomaly.greater").withStyle(ChatFormatting.DARK_RED);
			broadcast(world, greaterMessage);
		}
		MutableComponent message = Component.translatable("message.witch_ward.anomaly.warning").withStyle(ChatFormatting.DARK_PURPLE);
		broadcast(world, message);
		for (ServerPlayer player : world.players()) {
			sendTitle(player, Component.translatable("title.witch_ward.anomaly.warning").withStyle(ChatFormatting.DARK_PURPLE), message);
			play(player, SoundEvents.BELL_BLOCK, 1.0F, 0.8F);
		}
	}

	/**
	 * 웨이브 시작을 알립니다.
	 *
	 * @param world 오버월드
	 * @param wave 웨이브 번호
	 */
	public void announceWave(ServerLevel world, int wave, List<BlockPos> positions) {
		broadcast(world, Component.translatable("message.witch_ward.anomaly.wave_start", wave).withStyle(ChatFormatting.LIGHT_PURPLE));
		for (BlockPos pos : positions) {
			broadcast(
					world,
					Component.translatable("message.witch_ward.anomaly.mob_spawn", pos.getX(), pos.getY(), pos.getZ())
							.withStyle(ChatFormatting.LIGHT_PURPLE)
			);
		}
	}

	/**
	 * 방어 실패를 알립니다.
	 *
	 * @param world 오버월드
	 */
	public void announceFailure(ServerLevel world) {
		broadcast(world, Component.translatable("message.witch_ward.anomaly.failed").withStyle(ChatFormatting.DARK_RED));
	}

	/**
	 * 클리어를 알리고 팡파르를 재생합니다.
	 *
	 * @param world 오버월드
	 */
	public void announceVictory(ServerLevel world) {
		broadcast(world, Component.translatable("message.witch_ward.anomaly.victory").withStyle(ChatFormatting.GOLD));
		for (ServerPlayer player : world.players()) {
			play(player, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
		}
	}

	/**
	 * 강제 종료를 알립니다.
	 *
	 * @param world 오버월드
	 */
	public void announceStopped(ServerLevel world) {
		broadcast(world, Component.translatable("message.witch_ward.anomaly.stopped").withStyle(ChatFormatting.GRAY));
	}

	private static void broadcast(ServerLevel world, Component message) {
		for (ServerPlayer player : world.players()) {
			player.displayClientMessage(message, false);
		}
	}

	private static void sendTitle(ServerPlayer player, Component title, Component subtitle) {
		player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
		player.connection.send(new ClientboundSetTitleTextPacket(title));
		player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
	}

	private static void play(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
		player.playSound(sound, volume, pitch);
	}
}
