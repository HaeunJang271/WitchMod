package net.haeun.witchward.client.screen;

import java.util.List;

import com.google.gson.JsonParseException;
import com.mojang.math.Axis;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.divination.DivinationPopupLayout;
import net.haeun.witchward.divination.DivinationTextures;
import net.haeun.witchward.network.DivinationPopupPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/**
 * 룬이나 타로 결과를 카드처럼 띄우는 팝업 화면입니다.
 */
public class DivinationPopupScreen extends Screen {
	private final DivinationPopupPayload payload;
	private DivinationPopupLayout layout;
	private int panelLeft;
	private int panelTop;

	/**
	 * 점술 결과 팝업을 만듭니다.
	 *
	 * @param payload 팝업 데이터
	 */
	public DivinationPopupScreen(DivinationPopupPayload payload) {
		super(Component.translatable("screen.witch_ward.divination"));
		this.payload = payload;
	}

	/**
	 * 닫기 버튼을 배치합니다.
	 */
	@Override
	protected void init() {
		updateLayout();
		addRenderableWidget(Button.builder(Component.translatable("screen.witch_ward.divination.close"), button -> onClose())
				.bounds(this.width / 2 - 50, panelTop + layout.buttonTop(), 100, 20)
				.build());
	}

	/**
	 * 팝업은 게임을 멈추지 않습니다.
	 *
	 * @return 항상 false
	 */
	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/**
	 * 패널 바깥을 누르면 팝업을 닫습니다.
	 *
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @param button 마우스 버튼
	 * @return 처리했으면 true
	 */
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		if (mouseX < panelLeft || mouseX > panelLeft + layout.panelWidth()
				|| mouseY < panelTop || mouseY > panelTop + layout.panelHeight()) {
			onClose();
			return true;
		}
		return false;
	}

	/**
	 * 카드 이미지와 해석을 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @param delta 프레임 보간
	 */
	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		updateLayout();
		context.fill(panelLeft, panelTop, panelLeft + layout.panelWidth(), panelTop + layout.panelHeight(), 0xE0141020);
		context.renderOutline(panelLeft, panelTop, layout.panelWidth(), layout.panelHeight(), 0xFFC9A227);
		drawCard(context);
		drawTexts(context);
		super.render(context, mouseX, mouseY, delta);
	}

	private void updateLayout() {
		layout = DivinationPopupLayout.of(payload.tarot(), !payload.omenJson().isBlank(), this.width, this.height);
		panelLeft = (this.width - layout.panelWidth()) / 2;
		panelTop = Math.max(8, (this.height - layout.panelHeight()) / 2);
	}

	private void drawCard(GuiGraphics context) {
		ResourceLocation texture = payload.tarot() ? DivinationTextures.tarot(payload.id()) : DivinationTextures.rune(payload.id());
		int texW = payload.tarot() ? DivinationTextures.TAROT_WIDTH : DivinationTextures.RUNE_SIZE;
		int texH = payload.tarot() ? DivinationTextures.TAROT_HEIGHT : DivinationTextures.RUNE_SIZE;
		int drawW = layout.cardWidth();
		int drawH = layout.cardHeight();
		int x = panelLeft + (layout.panelWidth() - drawW) / 2;
		int y = panelTop + layout.cardTop();
		context.pose().pushPose();
		if (payload.reversed()) {
			context.pose().translate(x + drawW / 2.0F, y + drawH / 2.0F, 0.0F);
			context.pose().mulPose(Axis.ZP.rotationDegrees(180.0F));
			context.pose().translate(-drawW / 2.0F, -drawH / 2.0F, 0.0F);
		} else {
			context.pose().translate(x, y, 0.0F);
		}
		context.pose().scale(drawW / (float) texW, drawH / (float) texH, 1.0F);
		context.blit(texture, 0, 0, 0.0F, 0.0F, texW, texH, texW, texH);
		context.pose().popPose();
	}

	private void drawTexts(GuiGraphics context) {
		int textTop = panelTop + layout.textTop();
		int textBottom = panelTop + layout.textBottom();
		int textWidth = layout.panelWidth() - 24;
		context.drawCenteredString(
				this.font,
				parse(payload.titleJson()),
				panelLeft + layout.panelWidth() / 2,
				textTop,
				0xF6E7B2
		);
		int y = textTop + 12;
		context.drawString(
				this.font,
				Component.translatable("screen.witch_ward.divination.reading"),
				panelLeft + 12,
				y,
				0xC9A227
		);
		y += 12;
		y = drawWrapped(context, parse(payload.bodyJson()), panelLeft + 12, y, textWidth, textBottom, 0xE8E0F0);
		if (!payload.omenJson().isBlank()) {
			drawWrapped(context, parse(payload.omenJson()), panelLeft + 12, y + 4, textWidth, textBottom, 0xC9A0FF);
		}
	}

	private int drawWrapped(GuiGraphics context, Component text, int x, int y, int width, int bottom, int color) {
		List<FormattedCharSequence> lines = this.font.split(text, width);
		for (FormattedCharSequence line : lines) {
			if (y + 10 > bottom) {
				WitchWardMod.LOGGER.debug("Divination popup reading text was clipped to fit the panel");
				break;
			}
			context.drawString(this.font, line, x, y, color);
			y += 10;
		}
		return y;
	}

	private static Component parse(String json) {
		if (json == null || json.isBlank()) {
			return Component.empty();
		}
		try {
			Component parsed = Component.Serializer.fromJson(json);
			if (parsed == null) {
				WitchWardMod.LOGGER.warn("Divination popup text JSON was empty: {}", json);
				return Component.literal(json);
			}
			return parsed;
		} catch (JsonParseException exception) {
			WitchWardMod.LOGGER.warn("Failed to parse divination popup text: {}", json, exception);
			return Component.literal(json);
		}
	}
}
