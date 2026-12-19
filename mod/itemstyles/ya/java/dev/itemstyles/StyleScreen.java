package dev.itemstyles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Menü für 1.21.4 – 1.21.11. */
public class StyleScreen extends Screen {
	private final MenuModel model = new MenuModel();

	public StyleScreen() {
		super(Text.literal("Item Styles"));
	}

	@Override
	protected void init() {
		for (MenuModel.ButtonSpec b : model.buttons(this.width, this.height, this::clearAndInit, this::close)) {
			ButtonWidget w = ButtonWidget.builder(Text.literal(b.label()), btn -> b.onPress().run()).dimensions(b.x(), b.y(), b.w(), b.h()).build();
			w.active = b.active();
			this.addDrawableChild(w);
		}
	}

	private MenuModel.Canvas canvas(DrawContext ctx) {
		return new MenuModel.Canvas() {
			public void fill(int x1, int y1, int x2, int y2, int color) { ctx.fill(x1, y1, x2, y2, color); }
			public void text(String s, int x, int y, int color) { ctx.drawTextWithShadow(textRenderer, s, x, y, color); }
			public int width(String s) { return textRenderer.getWidth(s); }
		};
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		model.drawBackground(canvas(ctx), this.width, this.height);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		model.drawForeground(canvas(ctx), this.width, this.height, mouseX, mouseY);
	}
}
