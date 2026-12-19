package net.haeun.witchward.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;

import net.haeun.witchward.client.GrimoireClientData;
import net.haeun.witchward.divination.DivinationTextures;
import net.haeun.witchward.divination.RuneType;
import net.haeun.witchward.divination.TarotCard;
import net.haeun.witchward.grimoire.GrimoireCatalog;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * 그리모어 룬·타로 썸네일과 상세 보기를 그립니다.
 */
public final class GrimoireCatalogPainter {
	private GrimoireCatalogPainter() {
	}

	/**
	 * 룬 또는 타로 격자를 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param textRenderer 글꼴
	 * @param tarot 타로 탭이면 true
	 * @param left 격자 왼쪽
	 * @param top 격자 위쪽
	 * @param scroll 스크롤 오프셋
	 */
	public static void drawGrid(DrawContext context, TextRenderer textRenderer, boolean tarot, int left, int top, int scroll) {
		var ids = tarot ? GrimoireCatalog.tarotIds() : GrimoireCatalog.runeIds();
		int columns = tarot ? 9 : 8;
		int thumbW = tarot ? 22 : 28;
		int thumbH = tarot ? 36 : 28;
		int gap = 4;
		for (int i = 0; i < ids.size(); i++) {
			int col = i % columns;
			int row = i / columns;
			int x = left + col * (thumbW + gap);
			int y = top + row * (thumbH + gap) - scroll;
			if (y + thumbH < top - 4 || y > top + 168) {
				continue;
			}
			drawThumb(context, textRenderer, tarot, ids.get(i), x, y, thumbW, thumbH);
		}
	}

	/**
	 * 클릭한 격자 칸의 ID를 찾습니다.
	 *
	 * @param tarot 타로 탭이면 true
	 * @param left 격자 왼쪽
	 * @param top 격자 위쪽
	 * @param scroll 스크롤 오프셋
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @return 칸 ID, 없으면 null
	 */
	public static String hitId(boolean tarot, int left, int top, int scroll, double mouseX, double mouseY) {
		var ids = tarot ? GrimoireCatalog.tarotIds() : GrimoireCatalog.runeIds();
		int columns = tarot ? 9 : 8;
		int thumbW = tarot ? 22 : 28;
		int thumbH = tarot ? 36 : 28;
		int gap = 4;
		for (int i = 0; i < ids.size(); i++) {
			int x = left + (i % columns) * (thumbW + gap);
			int y = top + (i / columns) * (thumbH + gap) - scroll;
			if (mouseX >= x && mouseX < x + thumbW && mouseY >= y && mouseY < y + thumbH) {
				return ids.get(i);
			}
		}
		return null;
	}

	/**
	 * 해금된 항목의 큰 그림과 한 줄 해석을 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param textRenderer 글꼴
	 * @param tarot 타로이면 true
	 * @param id 항목 ID
	 * @param screenWidth 화면 너비
	 * @param screenHeight 화면 높이
	 */
	public static void drawDetail(DrawContext context, TextRenderer textRenderer, boolean tarot, String id, int screenWidth, int screenHeight) {
		int panelW = 240;
		int panelH = 210;
		int left = (screenWidth - panelW) / 2;
		int top = (screenHeight - panelH) / 2;
		context.fill(left, top, left + panelW, top + panelH, 0xFF141020);
		context.drawBorder(left, top, panelW, panelH, 0xFFC9A227);
		int texW = tarot ? DivinationTextures.TAROT_WIDTH : DivinationTextures.RUNE_SIZE;
		int texH = tarot ? DivinationTextures.TAROT_HEIGHT : DivinationTextures.RUNE_SIZE;
		int drawH = tarot ? 120 : 64;
		int drawW = Math.max(32, texW * drawH / texH);
		int x = left + (panelW - drawW) / 2;
		int y = top + 12;
		Identifier texture = tarot ? DivinationTextures.tarot(id) : DivinationTextures.rune(id);
		context.fill(x - 2, y - 2, x + drawW + 2, y + drawH + 2, 0xFF1A1424);
		context.getMatrices().push();
		context.getMatrices().translate(x, y, 0.0F);
		context.getMatrices().scale(drawW / (float) texW, drawH / (float) texH, 1.0F);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		context.drawTexture(texture, 0, 0, 0.0F, 0.0F, texW, texH, texW, texH);
		context.getMatrices().pop();
		context.drawCenteredTextWithShadow(textRenderer, nameOf(tarot, id), left + panelW / 2, top + 140, 0xF6E7B2);
		var lines = textRenderer.wrapLines(lineOf(tarot, id), panelW - 24);
		int textY = top + 154;
		for (var line : lines) {
			context.drawTextWithShadow(textRenderer, line, left + 12, textY, 0xE8E0F0);
			textY += 10;
		}
	}

	/**
	 * 격자 내용 전체 높이를 반환합니다.
	 *
	 * @param tarot 타로 탭이면 true
	 * @return 픽셀 높이
	 */
	public static int contentHeight(boolean tarot) {
		int count = tarot ? GrimoireCatalog.tarotIds().size() : GrimoireCatalog.runeIds().size();
		int columns = tarot ? 9 : 8;
		int thumbH = tarot ? 36 : 28;
		int rows = (count + columns - 1) / columns;
		return rows * (thumbH + 4);
	}

	private static void drawThumb(DrawContext context, TextRenderer textRenderer, boolean tarot, String id, int x, int y, int w, int h) {
		boolean unlocked = tarot ? GrimoireClientData.collection().hasTarot(id) : GrimoireClientData.collection().hasRune(id);
		context.fill(x, y, x + w, y + h, 0xFF1A1424);
		if (!unlocked) {
			context.drawBorder(x, y, w, h, 0xFF3A3048);
			context.drawCenteredTextWithShadow(textRenderer, Text.literal("?"), x + w / 2, y + h / 2 - 4, 0xFF6A6078);
			return;
		}
		int texW = tarot ? DivinationTextures.TAROT_WIDTH : DivinationTextures.RUNE_SIZE;
		int texH = tarot ? DivinationTextures.TAROT_HEIGHT : DivinationTextures.RUNE_SIZE;
		Identifier texture = tarot ? DivinationTextures.tarot(id) : DivinationTextures.rune(id);
		context.getMatrices().push();
		context.getMatrices().translate(x, y, 0.0F);
		context.getMatrices().scale(w / (float) texW, h / (float) texH, 1.0F);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		context.drawTexture(texture, 0, 0, 0.0F, 0.0F, texW, texH, texW, texH);
		context.getMatrices().pop();
		context.drawBorder(x, y, w, h, 0xFFC9A227);
	}

	private static Text nameOf(boolean tarot, String id) {
		if (tarot) {
			for (TarotCard card : TarotCard.values()) {
				if (card.id().equals(id)) {
					return Text.translatable(card.nameKey());
				}
			}
		} else {
			for (RuneType rune : RuneType.values()) {
				if (rune.id().equals(id)) {
					return Text.translatable(rune.nameKey());
				}
			}
		}
		return Text.literal(id);
	}

	private static Text lineOf(boolean tarot, String id) {
		if (tarot) {
			for (TarotCard card : TarotCard.values()) {
				if (card.id().equals(id)) {
					return Text.translatable(card.meaningKey(false));
				}
			}
		} else {
			for (RuneType rune : RuneType.values()) {
				if (rune.id().equals(id)) {
					return Text.translatable(rune.fortuneKey());
				}
			}
		}
		return Text.empty();
	}
}
