# Migration Guide

Breaking API changes and upgrade steps for mods built against UI Lib, ordered newest-first.

---

## 9.1.0-PR2 (Minecraft 1.21.1) → 2.0.0-PR1 (Minecraft 1.20.1)

This is a backport: it describes what changes for code written against UI Lib `9.1.0-PR2` when it is moved to Minecraft 1.20.1.

### Version & Dependency Requirements

- **UI Lib:** `2.0.0-PR1`
- **Minecraft:** `1.20.1`
- **Java:** `17`
- **Gradle:** `8.14.9`
- **Fabric:** Fabric Loader `0.20.1`, Fabric API `0.92.13+1.20.1`, Fabric Loom (`fabric-loom`) `1.10.5`
- **Forge:** `47.4.29`, ModDevGradle (`net.neoforged.moddev.legacyforge`) `2.0.150`

NeoForge is replaced by Forge, so `uilib-neoforge` becomes `uilib-forge`. Neither loader runs on Mojang names: the Fabric jar uses intermediary names and the Forge jar SRG names. Depend on both with `modImplementation`. `uilib-common` keeps its Mojang names for common code.

### Methods Owned by UI Lib

All of them keep their `9.1.0-PR2` signatures, including `extractRenderState`, `extractRenderStateBase`, `extractTooltips`, `extractScrollbar`, `GuiSprites.blit` and the `uilib$` accessors.

### Sprites

Minecraft 1.20.1 has no GUI sprites, so UI Lib adds them:

- Draw sprites with `GuiSprites.blit(guiGraphics, sprite, x, y, width, height)`. There is no `GuiGraphics#blitSprite`.
- Your own files in `assets/<namespace>/textures/gui/sprites` and their `.mcmeta` files work unchanged.
- `WidgetSprites` is `com.daqem.uilib.gui.widget.WidgetSprites`:

```java
// Before (9.1.0-PR2 / 1.21.1)
import net.minecraft.client.gui.components.WidgetSprites;

// After (2.0.0-PR1 / 1.20.1)
import com.daqem.uilib.gui.widget.WidgetSprites;
```

These vanilla sprites are available: `widget/*` except `widget/slot_frame`, `advancements/*`, `recipe_book/*`, `toast/*` except `toast/movement_keys`, `toast/tutorial` and `toast/wooden_planks`, and `container/slot`. Other vanilla sprites show up as the missing texture. Bring your own file, or cut them out of a texture sheet with an `unstitch` source in your own `assets/uilib/atlases/gui.json`.

### Backgrounds

`renderBackground(GuiGraphics, int, int, float)` is now a method of `AbstractScreen` and `AbstractContainerScreen` instead of a vanilla one. `render` calls it, so do not call the vanilla `renderBackground(GuiGraphics)` yourself. Without a custom background, the vanilla 1.20.1 background is drawn.

### Mouse Input

- Minecraft 1.20.1 only has `mouseScrolled(double mouseX, double mouseY, double delta)`. UI Lib's scroll widgets still have `mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)`, which is the one to override. Any other widget or screen has to override the vanilla method.
- `AbstractScreen` and `AbstractContainerScreen` pass a release on to the widget that was pressed, like Minecraft 1.21.1 does. A vanilla 1.20.1 screen only tells the widget below the mouse.

### `EditBoxWidget`

The border is drawn inside the bounds of the widget, like on 1.21.1. A plain vanilla `EditBox` draws it one pixel outside of them. Neither `EditBoxWidget` nor `MultiLineEditBoxWidget` needs `tick()` to be called.

---

## 23.1.0 (Minecraft 26.4) → 9.1.0-PR2 (Minecraft 1.21.1)

This is a backport: it describes what changes for code written against UI Lib `23.1.0` when it is moved to Minecraft 1.21.1.

### Version & Dependency Requirements

- **UI Lib:** `9.1.0-PR2`
- **Minecraft:** `1.21.1`
- **Java:** `21`
- **Gradle:** `9.9.4`
- **Fabric:** Fabric Loader `0.20.1`, Fabric API `0.116.19+1.21.1`, Fabric Loom Remap (`net.fabricmc.fabric-loom-remap`) `1.17.21`
- **NeoForge:** `21.1.268`, ModDevGradle `2.0.150`

On Fabric the published jar uses intermediary names again, so depend on it with `modImplementation`.

### Methods Owned by UI Lib

These keep their 26.4 names. Only the graphics type changes, from `GuiGraphicsExtractor` to `GuiGraphics`, and mouse position and partial tick are always parameters:

| Type | 1.21.1 signature |
| --- | --- |
| `IRenderable` | `extractRenderState(GuiGraphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight)` |
| `IRenderable` | `extractRenderStateBase(GuiGraphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight)` |
| `ISkillTreeWidget`, `ISkillTreeItemWidget` | `extractTooltips(GuiGraphics, int mouseX, int mouseY)` |
| `AbstractScrollArea` | `extractScrollbar(GuiGraphics, int mouseX, int mouseY)` |
| `AbstractScrollArea` | `updateScrolling(double mouseX, double mouseY, int button)` |
| `IScreenAccessor` | `uilib$extractBlurredBackground(GuiGraphics, float partialTick)` |
| `IScreenAccessor` | `uilib$extractPanoramaBackground(GuiGraphics, float partialTick)` |

> **Note:** `9.1.0-PR1` named these `render`, `renderBase` and `renderTooltips`. Code written against PR1 has to switch to the names above.

### Vanilla Overrides

| 26.4 | 1.21.1 |
| --- | --- |
| `Renderable#extractRenderState(GuiGraphicsExtractor)`, including `IBackground` | `render(GuiGraphics, int, int, float)` |
| `extractWidgetRenderState(GuiGraphicsExtractor)`, `extractContents(GuiGraphicsExtractor)` on buttons | `renderWidget(GuiGraphics, int, int, float)` |
| `extractDefaultLabel(ActiveTextCollector)` on buttons | `renderString(GuiGraphics, Font, int color)` |
| `extractBackground(GuiGraphicsExtractor)` on screens | `renderBackground(GuiGraphics, int, int, float)` |
| `mouseClicked(MouseButtonEvent, boolean)` | `mouseClicked(double, double, int)` |
| `mouseReleased(MouseButtonEvent)` | `mouseReleased(double, double, int)` |
| `mouseDragged(MouseButtonEvent, double, double)` | `mouseDragged(double, double, int, double, double)` |
| `onClick(MouseButtonEvent, boolean)`, `onRelease(MouseButtonEvent)` | `onClick(double, double)`, `onRelease(double, double)` |
| `keyPressed(KeyEvent)`, `charTyped(CharacterEvent)` | `keyPressed(int, int, int)`, `charTyped(char, int)` |
| `Identifier` | `ResourceLocation` |

Minecraft 1.21.1 offers every click to every child of a screen instead of only to the one under the mouse. A widget that overrides `mouseClicked` has to check `isMouseOver` itself.

### Scroll Widgets

`ScrollContainerWidget`, `ScrollContainer2DWidget` and `SkillTreeWidget` extend UI Lib's own `com.daqem.uilib.gui.widget.AbstractContainerWidget` and `AbstractScrollArea` instead of the vanilla classes:

- `ScrollbarSettings` is `com.daqem.uilib.gui.widget.AbstractScrollArea.ScrollbarSettings`.
- `scrolling` is a `protected` field, so subclasses can read and set it without a mixin accessor.

### `CycleButtonWidget`

The constructors keep their 26.4 parameter order. `DisplayState` and `SpriteSupplier` are nested in `CycleButtonWidget` instead of `CycleButton`:

```java
// Before (23.1.0 / 26.4)
CycleButton.DisplayState.VALUE

// After (9.1.0-PR2 / 1.21.1)
CycleButtonWidget.DisplayState.VALUE
```

### Sprites

`GuiGraphics#blitSprite` has no pipeline parameter and does not enable blending. Use `GuiSprites.blit(guiGraphics, sprite, x, y, width, height)`, or the overload with an `alpha` parameter, for sprites with translucent pixels.

### `AbstractContainerScreen`

Draw the container texture in `renderBg`, which is empty by default and is also called when a custom background is set. The tooltip of the hovered slot is drawn for you.

### Removed

- `IEditBoxWidget` (`uilib$updateTextPosition`): `EditBox` in 1.21.1 computes the text position every frame.
- `getBorderForArrowNavigation` overrides and cursor requests (`requestCursor`).

---

## 22.x (Minecraft 26.3) → 23.1.0 (Minecraft 26.4)

### Version & Dependency Requirements

- **UI Lib:** `23.1.0`
- **Minecraft:** `26.4`
- **Java:** `25`
- **Gradle:** `9.9.4` (Fabric Loom `1.20.1` requires Gradle `9.9.0+`)
- **Fabric:** Fabric Loader `0.20.1`, Fabric API `0.169.3+26.4`, Fabric Loom `1.20.1`
- **NeoForge:** `26.4.0.19-beta`, NeoForm `26.4-1`, ModDevGradle `2.0.150`

### `IScreenAccessor`

`Screen#extractPanorama` dropped its `partialTicks` parameter in Minecraft 26.4, so `IScreenAccessor` was updated to match:

```java
// Before (22.x / 26.3)
screenAccessor.uilib$extractPanoramaBackground(guiGraphics, partialTick);

// After (23.1.0 / 26.4)
screenAccessor.uilib$extractPanoramaBackground(guiGraphics);
```

### `CycleButtonWidget` Constructors

In Minecraft 26.4, `CycleButton` now extends `AbstractCycleButton`, and its constructor dropped the redundant leading `Component message` parameter (16 parameters → 15 parameters). Both `CycleButtonWidget` constructors were updated accordingly:

```java
// Before (22.x / 26.3) — 11-argument overload (or 16-argument overload)
new CycleButtonWidget<>(
    x, y, width, height,
    message, name,
    index, initialValue, defaultValueSupplier,
    CycleButton.ValueListSupplier.create(values),
    valueStringifier
);

// After (23.1.0 / 26.4) — 10-argument overload (or 15-argument overload)
new CycleButtonWidget<>(
    x, y, width, height,
    name,
    index, initialValue, defaultValueSupplier,
    CycleButton.ValueListSupplier.create(values),
    valueStringifier
);
```

> **Note:** `ValueListSupplier` and `OnValueChange` moved from `CycleButton` to `AbstractCycleButton`. They remain accessible as `CycleButton.ValueListSupplier` and `CycleButton.OnValueChange` in Java source, though bytecode descriptors (such as Access Wideners, Access Transformers, or Mixins) now reference `AbstractCycleButton$ValueListSupplier` and `AbstractCycleButton$OnValueChange`.

### Single-Argument `GuiGraphicsExtractor` Rendering Overrides

Minecraft 26.4 moved `mouseX`, `mouseY`, and `partialTicks` onto `GuiGraphicsExtractor` (`guiGraphics.mouseX()`, `guiGraphics.mouseY()`, `guiGraphics.partialTicks()`). Any subclass overriding vanilla or `IBackground` rendering methods must update its override signatures.

#### Screens (`AbstractScreen` / `AbstractContainerScreen`)

```java
// Before
@Override
public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
    super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
}

// After
@Override
public void extractBackground(GuiGraphicsExtractor guiGraphics) {
    super.extractBackground(guiGraphics);
}
```

#### Backgrounds (`IBackground` / `AbstractBackground` / built-in backgrounds)

Applies to custom `IBackground` implementations and overrides of `BlurredBackground`, `ColorBackground`, `CombinedBackground`, `GradientBackground`, `DarkenedBackground`, and `PanoramaBackground`:

```java
// Before
@Override
public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) { ... }

// After
@Override
public void extractRenderState(GuiGraphicsExtractor guiGraphics) { ... }
```

#### Components (`AbstractComponent` / `IRenderable`)

- **`IRenderable#extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight)` and `extractRenderStateBase(...)` are unchanged.** Custom subclasses of `AbstractComponent` do **not** need signature changes for their component render method.
- Only the `Renderable` bridge method on `AbstractComponent` changed:

```java
// Before
@Override
public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) { ... }

// After
@Override
public void extractRenderState(GuiGraphicsExtractor guiGraphics) { ... }
```

#### Widgets

| Class | Old Signature | New Signature |
| --- | --- | --- |
| `ButtonWidget`, `CustomButtonWidget` | `extractContents(GuiGraphicsExtractor, int, int, float)` | `extractContents(GuiGraphicsExtractor)` |
| `EditBoxWidget`, `MultiLineEditBoxWidget` | `extractWidgetRenderState(GuiGraphicsExtractor, int, int, float)` | `extractWidgetRenderState(GuiGraphicsExtractor)` |
| `ScrollContainerWidget`, `ScrollContainer2DWidget`, `SkillTreeWidget` | `extractWidgetRenderState(GuiGraphicsExtractor, int, int, float)` | `extractWidgetRenderState(GuiGraphicsExtractor)` |
| `ScrollContainer2DWidget`, `SkillTreeWidget` | `extractScrollbar(GuiGraphicsExtractor, int, int)` | `extractScrollbar(GuiGraphicsExtractor)` |

If your widget or background override needs pointer coordinates or partial ticks, read them from `guiGraphics`:

```java
int mouseX = guiGraphics.mouseX();
int mouseY = guiGraphics.mouseY();
float partialTick = guiGraphics.partialTicks();
```

### Related Minecraft 26.4 GUI Changes

If your UI Lib components or widgets call vanilla GUI helpers directly, note these 26.4 removals/renames:

- **`RenderPipelines.GUI_TEXTURED` → `GuiPipeline.TEXTURED`:**
  ```java
  // Before
  import net.minecraft.client.renderer.RenderPipelines;
  guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);

  // After
  import net.minecraft.client.gui.GuiPipeline;
  guiGraphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
  ```
- **`Screen#addRenderableOnly` removed:** Use `AbstractScreen#addComponent` / `AbstractContainerScreen#addComponent` (which adds to `renderables` via `IScreenAccessor`) instead of `this.addRenderableOnly(...)`.
- **`AbstractWidget#isHoveredOrFocused()` → `AbstractWidget#isHighlighted()`:** Use `this.isHighlighted()` inside custom widgets.
- **`Mth.clamp(...)` removed:** Use Java's `Math.clamp(...)` instead.
