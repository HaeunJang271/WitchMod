package net.haeun.witchward.client.screen;

import net.haeun.witchward.client.GrimoireClientData;
import net.haeun.witchward.client.GuideHudOverlay;
import net.haeun.witchward.client.GuideHudSettings;
import net.haeun.witchward.grimoire.GrimoireCatalog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 룬, 타로, 의식 레시피, 조합법을 보여 주는 그리모어 화면입니다.
 */
public class GrimoireScreen extends Screen {
	private enum Tab {
		RUNE,
		TAROT,
		RITUAL,
		RECIPE
	}

	private static final int LIST_HEIGHT = 168;
	/** 조합법 격자가 닫기 버튼에 가리지 않는 높이입니다. */
	private static final int RECIPE_LIST_HEIGHT = 158;
	private static final int GUIDE_BUTTON_WIDTH = 86;

	private Tab tab = Tab.RUNE;
	private int scroll;
	private String detailId;
	private boolean detailTarot;
	private GrimoireRecipePainter recipes;

	/**
	 * 그리모어 화면을 만듭니다.
	 */
	public GrimoireScreen() {
		super(Component.translatable("screen.witch_ward.grimoire"));
	}

	/**
	 * 탭 버튼을 배치합니다.
	 */
	@Override
	protected void init() {
		int left = panelLeft();
		this.recipes = new GrimoireRecipePainter(this.minecraft.level);
		addRenderableWidget(tabButton(left + 8, 74, Tab.RUNE, runeTabLabel()));
		addRenderableWidget(tabButton(left + 85, 74, Tab.TAROT, tarotTabLabel()));
		addRenderableWidget(tabButton(left + 162, 62, Tab.RITUAL, Component.translatable("screen.witch_ward.grimoire.rituals")));
		addRenderableWidget(tabButton(left + 227, 65, Tab.RECIPE, Component.translatable("screen.witch_ward.grimoire.recipes")));
		addRenderableWidget(Button.builder(guideHudLabel(), button -> {
			GuideHudSettings.toggleVisible();
			button.setMessage(guideHudLabel());
		})
				.bounds(left + panelWidth() - 8 - GUIDE_BUTTON_WIDTH, panelTop() + 4, GUIDE_BUTTON_WIDTH, 14)
				.tooltip(Tooltip.create(Component.translatable("screen.witch_ward.grimoire.guide_hud.tooltip", GuideHudOverlay.TOGGLE_KEY.getTranslatedKeyMessage())))
				.build());
		addRenderableWidget(Button.builder(Component.translatable("screen.witch_ward.divination.close"), button -> onClose())
				.bounds(this.width / 2 - 40, panelTop() + panelHeight() - 24, 80, 18)
				.build());
	}

	/**
	 * 격자나 상세 보기를 클릭합니다.
	 *
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @param button 마우스 버튼
	 * @return 처리했으면 true
	 */
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (detailId != null) {
			detailId = null;
			return true;
		}
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		if (tab == Tab.RITUAL || tab == Tab.RECIPE) {
			return false;
		}
		boolean tarot = tab == Tab.TAROT;
		String hit = GrimoireCatalogPainter.hitId(tarot, gridLeft(), gridTop(), scroll, mouseX, mouseY);
		if (hit == null) {
			return false;
		}
		boolean unlocked = tarot ? GrimoireClientData.collection().hasTarot(hit) : GrimoireClientData.collection().hasRune(hit);
		if (unlocked) {
			detailId = hit;
			detailTarot = tarot;
		}
		return true;
	}

	/**
	 * 목록을 스크롤합니다.
	 *
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @param amount 스크롤 양
	 * @return 처리했으면 true
	 */
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		if (detailId != null) {
			return true;
		}
		int max = Math.max(0, contentHeight() - listHeight());
		scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(amount) * (tab == Tab.RECIPE ? GrimoireRecipePainter.ENTRY_HEIGHT : 16)));
		return true;
	}

	/**
	 * 그리모어 화면을 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @param delta 프레임 보간
	 */
	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		if (detailId != null) {
			context.fill(0, 0, this.width, this.height, 0xE0100C18);
			GrimoireCatalogPainter.drawDetail(context, this.font, detailTarot, detailId, this.width, this.height);
			return;
		}
		int left = panelLeft();
		int top = panelTop();
		context.fill(left, top, left + panelWidth(), top + panelHeight(), 0xF0141020);
		context.renderOutline(left, top, panelWidth(), panelHeight(), 0xFFC9A227);
		context.drawCenteredString(this.font, this.title, this.width / 2, top + 6, 0xF6E7B2);
		ItemStack hovered = ItemStack.EMPTY;
		if (tab == Tab.RITUAL) {
			GrimoireRitualPainter.draw(context, this.font, left + 12, gridTop(), panelWidth() - 24, listHeight(), scroll);
		} else if (tab == Tab.RECIPE) {
			hovered = this.recipes.draw(context, this.font, left + 12, gridTop(), panelWidth() - 24, listHeight(), scroll, mouseX, mouseY);
		} else {
			GrimoireCatalogPainter.drawGrid(context, this.font, tab == Tab.TAROT, gridLeft(), gridTop(), scroll);
		}
		super.render(context, mouseX, mouseY, delta);
		if (!hovered.isEmpty()) {
			context.renderTooltip(this.font, hovered, mouseX, mouseY);
		}
	}

	private Button tabButton(int x, int width, Tab target, Component label) {
		return Button.builder(label, button -> {
			tab = target;
			scroll = 0;
			detailId = null;
		}).bounds(x, panelTop() + 20, width, 18).build();
	}

	private static Component guideHudLabel() {
		return Component.translatable("screen.witch_ward.grimoire.guide_hud." + (GuideHudSettings.mode().isVisible() ? "on" : "off"));
	}

	private Component runeTabLabel() {
		return Component.translatable("screen.witch_ward.grimoire.runes", GrimoireClientData.collection().runeCount(), GrimoireCatalog.runeIds().size());
	}

	private Component tarotTabLabel() {
		return Component.translatable("screen.witch_ward.grimoire.tarot", GrimoireClientData.collection().tarotCount(), GrimoireCatalog.tarotIds().size());
	}

	private int contentHeight() {
		if (tab == Tab.RITUAL) {
			return GrimoireRitualPainter.contentHeight(this.font, panelWidth() - 24);
		}
		if (tab == Tab.RECIPE) {
			return this.recipes.contentHeight();
		}
		return GrimoireCatalogPainter.contentHeight(tab == Tab.TAROT);
	}

	private int listHeight() {
		return tab == Tab.RECIPE ? RECIPE_LIST_HEIGHT : LIST_HEIGHT;
	}

	private int panelWidth() {
		return 300;
	}

	private int panelHeight() {
		return 230;
	}

	private int panelLeft() {
		return (this.width - panelWidth()) / 2;
	}

	private int panelTop() {
		return Math.max(8, (this.height - panelHeight()) / 2);
	}

	private int gridLeft() {
		return panelLeft() + 16;
	}

	private int gridTop() {
		return panelTop() + 44;
	}
}
