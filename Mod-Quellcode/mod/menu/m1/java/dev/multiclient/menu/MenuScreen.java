package dev.multiclient.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/** Das Mod-Menü, 26.1 – 26.3. */
public class MenuScreen extends Screen {
	private final MenuModel model = new MenuModel();
	private EditBox search;

	public MenuScreen() {
		super(Component.literal("Multiclient"));
	}

	@Override
	protected void init() {
		MenuModel.Rect r = model.searchRect(this.width, this.height);
		Object old = search == null ? "" : R.call(search, "getValue");
		search = new EditBox(this.font, r.x(), r.y(), r.w(), r.h(), Component.literal(""));
		R.call(search, "setBordered", false);
		R.call(search, "setMaxLength", 32);
		R.call(search, "setHint", Component.literal(L.t("search")));
		R.call(search, "setValue", old == null ? "" : old);
		Consumer<String> responder = model::setSearch;
		R.call(search, "setResponder", responder);
		this.addRenderableWidget(search);
	}

	private void paint(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		R.set(search, "visible", model.showSearch());
		model.draw(Platform.canvas(g, this.font), this.width, this.height, mouseX, mouseY);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!model.editingHud()) super.extractBackground(g, mouseX, mouseY, delta);
		paint(g, mouseX, mouseY);
	}

	public void tick() {
		if (model.closeRequested()) this.onClose();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (model.click(event.button())) return true;
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		model.release();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		model.scroll(vertical);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!Boolean.TRUE.equals(R.call(search, "isFocused")) && matches(event)) { this.onClose(); return true; }
		return super.keyPressed(event);
	}

	/** Ist das die Menü-Taste? (KeyMapping.matches, je nach Version anders benannt) */
	private static boolean matches(KeyEvent event) {
		for (Method m : Platform.MENU.getClass().getMethods()) {
			if (m.getParameterCount() != 1 || m.getReturnType() != boolean.class || !m.getParameterTypes()[0].isInstance(event)) continue;
			if (!m.getName().startsWith("matches")) continue;
			try { return (Boolean) m.invoke(Platform.MENU, event); } catch (Exception ignored) {}
		}
		return false;
	}

	public boolean isPauseScreen() { return false; }

	@Override
	public void onClose() {
		model.close();
		super.onClose();
	}

	public void removed() {
		model.close();
	}
}
