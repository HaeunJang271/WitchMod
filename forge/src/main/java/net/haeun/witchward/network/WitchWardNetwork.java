package net.haeun.witchward.network;

import java.util.function.Supplier;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Witch Ward Forge 패킷 채널입니다.
 */
public final class WitchWardNetwork {
	private static final String PROTOCOL = "2";
	private static SimpleChannel channel;
	private static int nextId;

	private WitchWardNetwork() {
	}

	/**
	 * 점술, 그리모어, 가이드 패킷을 등록합니다.
	 */
	public static void register() {
		channel = NetworkRegistry.newSimpleChannel(
				WitchWardMod.id("main"),
				() -> PROTOCOL,
				PROTOCOL::equals,
				PROTOCOL::equals
		);
		nextId = 0;
		channel.messageBuilder(DivinationPopupMessage.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(DivinationPopupMessage::encode)
				.decoder(DivinationPopupMessage::decode)
				.consumerMainThread(DivinationPopupMessage::handle)
				.add();
		channel.messageBuilder(GrimoireSyncMessage.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(GrimoireSyncMessage::encode)
				.decoder(GrimoireSyncMessage::decode)
				.consumerMainThread(GrimoireSyncMessage::handle)
				.add();
		channel.messageBuilder(GrimoireOpenMessage.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(GrimoireOpenMessage::encode)
				.decoder(GrimoireOpenMessage::decode)
				.consumerMainThread(GrimoireOpenMessage::handle)
				.add();
		channel.messageBuilder(GuideSyncMessage.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(GuideSyncMessage::encode)
				.decoder(GuideSyncMessage::decode)
				.consumerMainThread(GuideSyncMessage::handle)
				.add();
		WitchWardMod.LOGGER.info("Registered Witch Ward network channel");
	}

	/**
	 * 플레이어에게 패킷을 보냅니다.
	 *
	 * @param player 대상 플레이어
	 * @param message 패킷
	 */
	public static void send(ServerPlayer player, Object message) {
		if (channel == null) {
			WitchWardMod.LOGGER.warn("Skipped packet because the network channel is not registered");
			return;
		}
		channel.send(PacketDistributor.PLAYER.with(() -> player), message);
	}

	/**
	 * 클라이언트에서만 패킷 처리를 실행합니다.
	 *
	 * @param context 네트워크 문맥
	 * @param task 클라이언트 작업
	 */
	public static void handleClient(Supplier<NetworkEvent.Context> context, Runnable task) {
		NetworkEvent.Context ctx = context.get();
		ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> task));
		ctx.setPacketHandled(true);
	}

	/**
	 * 점술 팝업 패킷입니다.
	 */
	public record DivinationPopupMessage(DivinationPopupPayload payload) {
		/**
		 * 패킷을 씁니다.
		 *
		 * @param message 패킷
		 * @param buf 버퍼
		 */
		public static void encode(DivinationPopupMessage message, FriendlyByteBuf buf) {
			message.payload.write(buf);
		}

		/**
		 * 패킷을 읽습니다.
		 *
		 * @param buf 버퍼
		 * @return 패킷
		 */
		public static DivinationPopupMessage decode(FriendlyByteBuf buf) {
			return new DivinationPopupMessage(DivinationPopupPayload.read(buf));
		}

		/**
		 * 클라이언트에서 팝업을 엽니다.
		 *
		 * @param message 패킷
		 * @param context 문맥
		 */
		public static void handle(DivinationPopupMessage message, Supplier<NetworkEvent.Context> context) {
			handleClient(context, () -> net.haeun.witchward.client.DivinationClientNetworking.open(message.payload));
		}
	}

	/**
	 * 그리모어 동기화 패킷입니다.
	 */
	public record GrimoireSyncMessage(GrimoireSyncPayload payload) {
		/**
		 * 패킷을 씁니다.
		 *
		 * @param message 패킷
		 * @param buf 버퍼
		 */
		public static void encode(GrimoireSyncMessage message, FriendlyByteBuf buf) {
			message.payload.write(buf);
		}

		/**
		 * 패킷을 읽습니다.
		 *
		 * @param buf 버퍼
		 * @return 패킷
		 */
		public static GrimoireSyncMessage decode(FriendlyByteBuf buf) {
			return new GrimoireSyncMessage(GrimoireSyncPayload.read(buf));
		}

		/**
		 * 클라이언트 수집 목록을 갱신합니다.
		 *
		 * @param message 패킷
		 * @param context 문맥
		 */
		public static void handle(GrimoireSyncMessage message, Supplier<NetworkEvent.Context> context) {
			handleClient(context, () -> net.haeun.witchward.client.GrimoireClientNetworking.apply(message.payload));
		}
	}

	/**
	 * 그리모어 화면 열기 패킷입니다.
	 */
	public record GrimoireOpenMessage() {
		/**
		 * 빈 패킷을 씁니다.
		 *
		 * @param message 패킷
		 * @param buf 버퍼
		 */
		public static void encode(GrimoireOpenMessage message, FriendlyByteBuf buf) {
		}

		/**
		 * 빈 패킷을 읽습니다.
		 *
		 * @param buf 버퍼
		 * @return 패킷
		 */
		public static GrimoireOpenMessage decode(FriendlyByteBuf buf) {
			return new GrimoireOpenMessage();
		}

		/**
		 * 클라이언트에서 그리모어 화면을 엽니다.
		 *
		 * @param message 패킷
		 * @param context 문맥
		 */
		public static void handle(GrimoireOpenMessage message, Supplier<NetworkEvent.Context> context) {
			handleClient(context, net.haeun.witchward.client.GrimoireClientNetworking::openScreen);
		}
	}

	/**
	 * 가이드 진행 동기화 패킷입니다.
	 */
	public record GuideSyncMessage(GuideSyncPayload payload) {
		/**
		 * 패킷을 씁니다.
		 *
		 * @param message 패킷
		 * @param buf 버퍼
		 */
		public static void encode(GuideSyncMessage message, FriendlyByteBuf buf) {
			message.payload.write(buf);
		}

		/**
		 * 패킷을 읽습니다.
		 *
		 * @param buf 버퍼
		 * @return 패킷
		 */
		public static GuideSyncMessage decode(FriendlyByteBuf buf) {
			return new GuideSyncMessage(GuideSyncPayload.read(buf));
		}

		/**
		 * 클라이언트 진행 상태를 갱신합니다.
		 *
		 * @param message 패킷
		 * @param context 문맥
		 */
		public static void handle(GuideSyncMessage message, Supplier<NetworkEvent.Context> context) {
			handleClient(context, () -> net.haeun.witchward.client.GuideClientData.replace(message.payload.progress()));
		}
	}
}
