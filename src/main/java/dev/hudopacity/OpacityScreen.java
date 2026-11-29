package dev.hudopacity;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Small panel at the top of the screen with an opacity slider. It does not dim or blur the
 * background, so the HUD underneath can be judged live while dragging.
 */
public class OpacityScreen extends Screen {
	private static final int WIDTH = 200;

	/** Screen to return to when closed; null returns to the game. */
	private final Screen parent;

	public OpacityScreen(Screen parent) {
		super(Component.translatable("hudopacity.screen.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int x = this.width / 2 - WIDTH / 2;
		int y = 36;

		this.addRenderableWidget(new OpacitySlider(x, y, WIDTH, 20, HudOpacityConfig.opacity));

		this.addRenderableWidget(Button.builder(Component.translatable("hudopacity.reset"), button -> {
			HudOpacityConfig.opacity = 1.0f;
			this.rebuildWidgets();
		}).bounds(x, y + 26, WIDTH / 2 - 2, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("hudopacity.done"), button -> this.onClose())
				.bounds(x + WIDTH / 2 + 2, y + 26, WIDTH / 2 - 2, 20).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		// Intentionally empty: no blur or dimming, so the HUD stays visible for live preview.
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
		graphics.centeredText(this.font, statusLine(), this.width / 2, 36 + 26 + 26, statusColor());
	}

	private static Component statusLine() {
		if (HudOpacity.hudPasses == 0) {
			return Component.translatable("hudopacity.status.no_hud");
		}
		if (HudOpacityConfig.opacity >= 0.99f) {
			return Component.translatable("hudopacity.status.slider_hint");
		}
		if (HudOpacity.scaledColors == 0) {
			return Component.translatable("hudopacity.status.no_color");
		}
		return Component.translatable("hudopacity.status.ok");
	}

	private static int statusColor() {
		if (HudOpacity.hudPasses == 0) {
			return 0xFFFF5555;
		}
		if (HudOpacityConfig.opacity >= 0.99f) {
			return 0xFFAAAAAA;
		}
		return HudOpacity.scaledColors == 0 ? 0xFFFF5555 : 0xFF55FF55;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		HudOpacityConfig.save();
		this.minecraft.gui.setScreen(this.parent);
	}

	private static final class OpacitySlider extends AbstractSliderButton {
		OpacitySlider(int x, int y, int width, int height, double initial) {
			super(x, y, width, height, Component.empty(), initial);
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.translatable("hudopacity.slider", Math.round(this.value * 100)));
		}

		@Override
		protected void applyValue() {
			HudOpacityConfig.opacity = HudOpacityConfig.clamp((float) this.value);
		}
	}
}
