package net.haeun.witchward.anomaly;

import java.util.List;

import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

/**
 * 이변 관련 채팅, 타이틀, 효과음을 보냅니다.
 */
public final class AnomalyAnnouncer {
	/**
	 * 예고 메시지를 전체 플레이어에게 보냅니다.
	 *
	 * @param world 오버월드
	 */
	public void announceWarning(ServerWorld world) {
		announceWarning(world, false);
	}

	/**
	 * 예고 메시지를 전체 플레이어에게 보냅니다.
	 *
	 * @param world 오버월드
	 * @param greater 그믐달 대이변이면 true
	 */
	public void announceWarning(ServerWorld world, boolean greater) {
		if (greater) {
			MutableText greaterMessage = Text.translatable("message.witch_ward.anomaly.greater").formatted(Formatting.DARK_RED);
			broadcast(world, greaterMessage);
		}
		MutableText message = Text.translatable("message.witch_ward.anomaly.warning").formatted(Formatting.DARK_PURPLE);
		broadcast(world, message);
		for (ServerPlayerEntity player : world.getPlayers()) {
			sendTitle(player, Text.translatable("title.witch_ward.anomaly.warning").formatted(Formatting.DARK_PURPLE), message);
			play(player, SoundEvents.BLOCK_BELL_USE, 1.0F, 0.8F);
		}
	}

	/**
	 * 웨이브 시작을 알립니다.
	 *
	 * @param world 오버월드
	 * @param wave 웨이브 번호
	 */
	public void announceWave(ServerWorld world, int wave, List<BlockPos> positions) {
		broadcast(world, Text.translatable("message.witch_ward.anomaly.wave_start", wave).formatted(Formatting.LIGHT_PURPLE));
		for (BlockPos pos : positions) {
			broadcast(
					world,
					Text.translatable("message.witch_ward.anomaly.mob_spawn", pos.getX(), pos.getY(), pos.getZ())
							.formatted(Formatting.LIGHT_PURPLE)
			);
		}
	}

	/**
	 * 방어 실패를 알립니다.
	 *
	 * @param world 오버월드
	 */
	public void announceFailure(ServerWorld world) {
		broadcast(world, Text.translatable("message.witch_ward.anomaly.failed").formatted(Formatting.DARK_RED));
	}

	/**
	 * 클리어를 알리고 팡파르를 재생합니다.
	 *
	 * @param world 오버월드
	 */
	public void announceVictory(ServerWorld world) {
		broadcast(world, Text.translatable("message.witch_ward.anomaly.victory").formatted(Formatting.GOLD));
		for (ServerPlayerEntity player : world.getPlayers()) {
			play(player, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
		}
	}

	/**
	 * 강제 종료를 알립니다.
	 *
	 * @param world 오버월드
	 */
	public void announceStopped(ServerWorld world) {
		broadcast(world, Text.translatable("message.witch_ward.anomaly.stopped").formatted(Formatting.GRAY));
	}

	private static void broadcast(ServerWorld world, Text message) {
		for (ServerPlayerEntity player : world.getPlayers()) {
			player.sendMessage(message, false);
		}
	}

	private static void sendTitle(ServerPlayerEntity player, Text title, Text subtitle) {
		player.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 70, 20));
		player.networkHandler.sendPacket(new TitleS2CPacket(title));
		player.networkHandler.sendPacket(new SubtitleS2CPacket(subtitle));
	}

	private static void play(ServerPlayerEntity player, SoundEvent sound, float volume, float pitch) {
		player.playSound(sound, volume, pitch);
	}
}
