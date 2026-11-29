package dev.hudopacity.mixin;

import dev.hudopacity.HudOpacity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Multiplies the alpha of colors at the three private "leaf" draw methods that every rectangle,
 * gradient and sprite blit funnels into. Hooking only the leaves (not the public overloads)
 * means a color is scaled exactly once even when public overloads call each other.
 *
 * <p>Targets are matched by method name and by parameter name, so this does not depend on an exact
 * descriptor. If a name does not exist in 26.3, that handler is skipped (defaultRequire is 0)
 * rather than touching the wrong argument. The menu shows whether the hooks fired.
 *
 * <p>NOT covered yet: text and item icons take other paths (text goes straight to the GUI render
 * state, items are drawn from an item atlas). See README, "Known gaps".
 */
@Mixin(value = GuiGraphicsExtractor.class, priority = 1100)
public abstract class GuiGraphicsExtractorMixin {
	@ModifyVariable(method = {"innerFill", "innerBlit", "innerTiledBlit"}, at = @At("HEAD"), argsOnly = true, name = "color", require = 0)
	private int hudopacity$color(int color) {
		return HudOpacity.scale(color);
	}

	@ModifyVariable(method = {"innerFill", "innerBlit", "innerTiledBlit"}, at = @At("HEAD"), argsOnly = true, name = "col", require = 0)
	private int hudopacity$col(int col) {
		return HudOpacity.scale(col);
	}

	@ModifyVariable(method = {"innerFill", "innerBlit", "innerTiledBlit"}, at = @At("HEAD"), argsOnly = true, name = "col1", require = 0)
	private int hudopacity$col1(int col1) {
		return HudOpacity.scale(col1);
	}

	@ModifyVariable(method = {"innerFill", "innerBlit", "innerTiledBlit"}, at = @At("HEAD"), argsOnly = true, name = "col2", require = 0)
	private int hudopacity$col2(int col2) {
		return HudOpacity.scale(col2);
	}
}
