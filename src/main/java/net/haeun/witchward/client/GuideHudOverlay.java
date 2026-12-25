package net.haeun.witchward.client;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideHudLayout;
import net.haeun.witchward.guide.GuideHudMode;
import net.haeun.witchward.guide.GuideProgress;
import net.haeun.witchward.network.GuideNetworking;
import net.haeun.witchward.network.GuideSyncPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * 화면 오른쪽에 다음 목표를 보여 주는 가이드 HUD입니다.
 */
public final class GuideHudOverlay {
	/** 표시 방식을 바꾸는 키입니다. 조작 설정에서 바꿀 수 있습니다. */
	public static final KeyBinding TOGGLE_KEY = new KeyBinding(
			"key.witch_ward.guide_hud",
			GLFW.GLFW_KEY_G,
			"key.categories.witch_ward"
	);
	private static final int MAX_SIDEBAR_LINES = 15;

	private GuideHudOverlay() {
	}

	/**
	 * 설정, 단축키, 패킷 수신기, HUD 렌더 콜백을 등록합니다.
	 */
	public static void register() {
		GuideHudSettings.load();
		KeyBindingHelper.registerKeyBinding(TOGGLE_KEY);
		ClientPlayNetworking.registerGlobalReceiver(GuideNetworking.SYNC, (client, handler, buf, responseSender) -> {
			GuideSyncPayload payload = GuideSyncPayload.read(buf);
			client.execute(() -> GuideClientData.replace(payload.progress()));
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(GuideClientData::clear));
		ClientTickEvents.END_CLIENT_TICK.register(GuideHudOverlay::handleKey);
		HudRenderCallback.EVENT.register(GuideHudOverlay::render);
		WitchWardMod.LOGGER.info("Registered Witch Ward guide HUD");
	}

	private static void handleKey(MinecraftClient client) {
		while (TOGGLE_KEY.wasPressed()) {
			GuideHudMode mode = GuideHudSettings.cycle();
			if (!mode.isVisible() && client.player != null) {
				client.player.sendMessage(Text.translatable("message.witch_ward.guide.hidden", TOGGLE_KEY.getBoundKeyLocalizedText()), true);
			}
		}
	}

	private static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) {
			return;
		}
		GuideProgress progress = GuideClientData.progress();
		GuideHudMode mode = GuideHudSettings.mode();
		if (!GuideHudLayout.shouldShow(
				mode,
				progress != null,
				client.options.hudHidden,
				client.options.debugEnabled,
				client.currentScreen != null
		)) {
			return;
		}
		GuideHudPainter.draw(
				context,
				client.textRenderer,
				client.getWindow().getScaledWidth(),
				client.getWindow().getScaledHeight(),
				sidebarLines(client.world),
				progress,
				mode
		);
	}

	private static int sidebarLines(World world) {
		Scoreboard scoreboard = world.getScoreboard();
		ScoreboardObjective objective = scoreboard.getObjectiveForSlot(Scoreboard.SIDEBAR_DISPLAY_SLOT_ID);
		return objective == null ? 0 : Math.min(MAX_SIDEBAR_LINES, scoreboard.getAllPlayerScores(objective).size());
	}
}
