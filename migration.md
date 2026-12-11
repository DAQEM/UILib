# Migration Guide

Breaking API changes and upgrade steps for mods built against UI Lib, ordered newest-first.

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
