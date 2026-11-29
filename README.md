# HUD Opacity (Fabric, Minecraft Java 26.3)

Client-side mod. Press **O** in game (rebind under Controls > HUD Opacity) to open a small panel with an
opacity slider (0-100%), Reset and Done. The value is saved to `config/hudopacity.json`. Press the key again to close.

## Status: written but NOT compiled or run

This was written without access to the 26.3 jars (the build sandbox had no network), using the published
26.3 Fabric docs, the NeoForge 26.2->26.3 primer and a public listing of the 26.3 sources. Treat it as a
first draft. Expect to fix a few imports on first compile.

## Build

Easiest: take the official `fabric-example-mod` branch `26.3` (it has the Gradle wrapper), delete its example
code, copy this project's `src/` and the version values from `gradle.properties` into it, then:

    ./gradlew build        # needs JDK 25
    # jar: build/libs/hud-opacity-0.1.0.jar

Or use these Gradle files directly: install Gradle 9.6, run `gradle wrapper --gradle-version 9.6.0`, then `./gradlew build`.
Check https://fabricmc.net/develop/ for the current Loader / Fabric API versions.

## How it works (and why it should coexist with Sodium, Vulkan and Raised)

- `HudMixin` wraps `Hud.extractRenderState(GuiGraphicsExtractor, DeltaTracker)` so opacity applies only while the
  HUD is being extracted. Menus, inventories and tooltips are untouched.
- `GuiGraphicsExtractorMixin` multiplies the alpha of colors at the private leaf methods `innerFill`, `innerBlit`
  and `innerTiledBlit`, matching parameters by name (`color`, `col`, `col1`, `col2`).
- All of this happens on the CPU while vanilla records colors for later drawing. The mod makes no OpenGL or Vulkan
  calls, so it is independent of the graphics backend and of Sodium (which replaces world rendering, not GUI extraction).
- Raised moves HUD layers by transforming the pose; this mod changes colors, so they do not compete for the same
  data. Both wrap/hook `Hud` methods, and priority 1100 plus `@WrapMethod` keeps them nesting cleanly.
  Not tested together yet.

## Known gaps (to confirm in game)

1. **Text** (chat, scoreboard, action bar, item counts) and **item icons** are not faded yet. Text goes straight to
   the GUI render state and items are drawn from an item atlas, so they need their own hooks. Quickest fix is
   once someone confirms the real 26.3 signatures (see below).
2. **Mixin targets are unverified.** If the names/params differ, the game still starts (`required: false`,
   `defaultRequire: 0`) but the HUD will not fade. The menu shows a status line (green = hooks firing, red = not),
   and `latest.log` gets a one-time warning after ~20 seconds in a world.
3. Imports I am least sure of: `net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper`,
   `Identifier.fromNamespaceAndPath`, `AbstractSliderButton` constructor, `Screen.extractBackground`.
   Let your IDE auto-fix the import; if a method signature differs, run Loom's `genSources` and adjust.

## If something does not work

Send `logs/latest.log` (or the crash report) and the status line from the menu. To check names yourself:

    ./gradlew genSources
    # then open GuiGraphicsExtractor and look at innerFill / innerBlit / innerTiledBlit and how text is submitted
