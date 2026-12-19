package net.haeun.witchward.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import net.haeun.witchward.ritual.AltarRitual;
import net.haeun.witchward.ritual.AltarRitualRegistry;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

/**
 * 제단 의식 레시피 목록을 그립니다.
 */
public final class GrimoireRitualPainter {
	private GrimoireRitualPainter() {
	}

	/**
	 * 등록된 의식의 재료와 결과 줄을 만듭니다.
	 *
	 * @return 표시할 텍스트 줄
	 */
	public static List<Text> lines() {
		List<Text> lines = new ArrayList<>();
		for (AltarRitual ritual : AltarRitualRegistry.all()) {
			lines.add(Text.translatable("ritual.witch_ward." + ritual.id()));
			lines.add(Text.translatable("screen.witch_ward.grimoire.ingredients", ingredientText(ritual.ingredients())));
			lines.add(Text.translatable("screen.witch_ward.grimoire.result", Text.translatable(ritual.successMessageKey())));
			lines.add(Text.empty());
		}
		return lines;
	}

	/**
	 * 의식 목록을 스크롤하며 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param textRenderer 글꼴
	 * @param left 왼쪽
	 * @param top 위쪽
	 * @param width 너비
	 * @param height 높이
	 * @param scroll 스크롤 오프셋
	 */
	public static void draw(DrawContext context, TextRenderer textRenderer, int left, int top, int width, int height, int scroll) {
		int y = top - scroll;
		for (Text line : lines()) {
			if (y + 10 >= top && y <= top + height) {
				for (var wrapped : textRenderer.wrapLines(line, width)) {
					context.drawTextWithShadow(textRenderer, wrapped, left, y, 0xE8E0F0);
					y += 10;
				}
			} else {
				y += 10 * Math.max(1, textRenderer.wrapLines(line, width).size());
			}
		}
	}

	/**
	 * 의식 목록 전체 높이를 반환합니다.
	 *
	 * @param textRenderer 글꼴
	 * @param width 너비
	 * @return 픽셀 높이
	 */
	public static int contentHeight(TextRenderer textRenderer, int width) {
		int height = 0;
		for (Text line : lines()) {
			height += 10 * Math.max(1, textRenderer.wrapLines(line, width).size());
		}
		return height;
	}

	private static Text ingredientText(List<Item> ingredients) {
		String joined = ingredients.stream()
				.map(item -> item.getName().getString())
				.collect(Collectors.joining(", "));
		return Text.literal(joined);
	}
}
