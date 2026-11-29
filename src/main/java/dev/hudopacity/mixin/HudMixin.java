package dev.hudopacity.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.hudopacity.HudOpacity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Scopes the opacity to the HUD only, so inventories, menus and tooltips are untouched.
 *
 * <p>Wrapping (instead of injecting at HEAD and RETURN) means other mods that hook the same
 * method, such as Raised, nest cleanly with this one, and the flag is always cleared even if
 * something throws.
 */
@Mixin(value = Hud.class, priority = 1100)
public abstract class HudMixin {
	@WrapMethod(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V")
	private void hudopacity$scope(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
		boolean previous = HudOpacity.enterHud();
		try {
			original.call(graphics, deltaTracker);
		} finally {
			HudOpacity.exitHud(previous);
		}
	}
}
