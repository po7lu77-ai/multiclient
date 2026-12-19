package dev.itemstyles;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menü für 26.1 – 26.3. */
public class StyleScreen extends Screen {
	private final MenuModel model = new MenuModel();

	public StyleScreen() {
		super(Component.literal("Item Styles"));
	}

	@Override
	protected void init() {
		for (MenuModel.ButtonSpec b : model.buttons(this.width, this.height, this::rebuildWidgets, this::onClose)) {
			Button w = Button.builder(Component.literal(b.label()), btn -> b.onPress().run()).pos(b.x(), b.y()).size(b.w(), b.h()).build();
			w.active = b.active();
			this.addRenderableWidget(w);
		}
	}

	private MenuModel.Canvas canvas(GuiGraphicsExtractor g) {
		return new MenuModel.Canvas() {
			public void fill(int x1, int y1, int x2, int y2, int color) { g.fill(x1, y1, x2, y2, color); }
			public void text(String s, int x, int y, int color) { g.text(font, Component.literal(s).getVisualOrderText(), x, y, color, true); }
			public int width(String s) { return font.width(s); }
		};
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractBackground(g, mouseX, mouseY, delta);
		model.drawBackground(canvas(g), this.width, this.height);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		model.drawForeground(canvas(g), this.width, this.height, mouseX, mouseY);
	}
}
