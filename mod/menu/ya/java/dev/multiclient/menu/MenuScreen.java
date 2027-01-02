package dev.multiclient.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Das Mod-Menü, 1.21.4 – 1.21.8. */
public class MenuScreen extends Screen {
	private final MenuModel model = new MenuModel();
	private TextFieldWidget search;

	public MenuScreen() {
		super(Text.literal("Multiclient"));
	}

	@Override
	protected void init() {
		MenuModel.Rect r = model.searchRect(this.width, this.height);
		String old = search == null ? "" : search.getText();
		search = new TextFieldWidget(this.textRenderer, r.x(), r.y(), r.w(), r.h(), Text.literal(""));
		search.setDrawsBackground(false);
		search.setMaxLength(32);
		search.setPlaceholder(Text.literal(L.t("search")));
		search.setText(old);
		search.setChangedListener(model::setSearch);
		this.addDrawableChild(search);
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		if (!model.editingHud()) super.renderBackground(ctx, mouseX, mouseY, delta);
		search.visible = model.showSearch();
		model.draw(Platform.canvas(ctx, this.textRenderer), this.width, this.height, mouseX, mouseY);
	}

	@Override
	public void tick() {
		if (model.closeRequested()) this.close();
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (model.click(button)) return true;
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		model.release();
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		model.scroll(vertical);
		return true;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!search.isFocused() && Platform.MENU.matchesKey(keyCode, scanCode)) { this.close(); return true; }
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean shouldPause() { return false; }

	@Override
	public void close() {
		model.close();
		super.close();
	}

	@Override
	public void removed() {
		model.close();
	}
}
