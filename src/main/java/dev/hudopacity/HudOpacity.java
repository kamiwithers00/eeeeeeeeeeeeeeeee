package dev.hudopacity;

/**
 * Runtime state shared by the mixins.
 *
 * <p>Everything here happens on the render thread during the GUI "extract" phase,
 * when vanilla records colors into the GUI render state. No OpenGL or Vulkan calls
 * are made, so the same code works on either graphics backend and alongside
 * Sodium, which does not touch GUI extraction.
 */
public final class HudOpacity {
	private static boolean insideHud;

	/** How many times the HUD hook ran. Used only for the status line in the menu. */
	public static long hudPasses;
	/** How many colors were actually scaled. Used only for the status line in the menu. */
	public static long scaledColors;

	private HudOpacity() {}

	/** Marks the start of Hud.extractRenderState. Returns the previous state for restoring. */
	public static boolean enterHud() {
		boolean previous = insideHud;
		insideHud = true;
		hudPasses++;
		return previous;
	}

	public static void exitHud(boolean previous) {
		insideHud = previous;
	}

	/** Multiplies the alpha channel of an ARGB color by the configured opacity, only while the HUD is being extracted. */
	public static int scale(int argb) {
		float opacity = HudOpacityConfig.opacity;
		if (!insideHud || opacity >= 0.999f) {
			return argb;
		}
		int alpha = argb >>> 24;
		int scaled = Math.round(alpha * opacity);
		scaledColors++;
		return (scaled << 24) | (argb & 0x00FFFFFF);
	}
}
