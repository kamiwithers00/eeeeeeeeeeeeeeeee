package dev.hudopacity;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HudOpacityClient implements ClientModInitializer {
	public static final String MOD_ID = "hudopacity";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping openKey;
	private static int lastSlot = -1;
	private static int ticksInWorld;
	private static boolean warned;

	@Override
	public void onInitializeClient() {
		HudOpacityConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.hudopacity.open",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_O,
				category
		));

		// Mark where the vanilla hotbar is drawn so only it gets the scroll boost.
		HudElementRegistry.attachElementBefore(VanillaHudElements.HOTBAR,
				Identifier.fromNamespaceAndPath(MOD_ID, "hotbar_begin"),
				(graphics, deltaTracker) -> HudOpacity.setInsideHotbar(true));
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
				Identifier.fromNamespaceAndPath(MOD_ID, "hotbar_end"),
				(graphics, deltaTracker) -> HudOpacity.setInsideHotbar(false));

		// Open the menu from in-game (no screen open), and watch for hotbar slot changes (scrolling or number keys).
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) {
				lastSlot = -1;
			} else {
				int slot = client.player.getInventory().getSelectedSlot();
				if (lastSlot != -1 && slot != lastSlot) {
					HudOpacity.pokeHotbar();
				}
				lastSlot = slot;
			}

			while (openKey.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					client.gui.setScreen(new OpacityScreen(null));
				}
			}
			watchHooks(client.player != null);
		});

		// Pressing the same key again while the menu is open closes it.
		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof OpacityScreen menu) {
				ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
					if (openKey.matches(keyEvent)) {
						menu.onClose();
					}
				});
			}
		});

		LOGGER.info("HUD Opacity loaded (opacity {}%)", Math.round(HudOpacityConfig.opacity * 100));
	}

	/** One-time warning if the render hooks never fire, so a broken mixin target is easy to spot. */
	private static void watchHooks(boolean inWorld) {
		if (warned || !inWorld) {
			return;
		}
		if (++ticksInWorld < 400) {
			return;
		}
		if (HudOpacity.hudPasses == 0) {
			warned = true;
			LOGGER.warn("HUD Opacity: the Hud.extractRenderState hook never ran. The HudMixin target does not match this game build.");
		} else if (HudOpacityConfig.opacity < 0.99f && HudOpacity.scaledColors == 0) {
			warned = true;
			LOGGER.warn("HUD Opacity: the HUD hook runs but no colors were scaled. The GuiGraphicsExtractor leaf-method names or parameter names do not match this game build.");
		}
	}
}
