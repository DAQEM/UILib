# Changelog

All notable changes to UI Lib are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.0-PR1] - 2026-12-16

Backport of UI Lib 9.1.0-PR2 (Minecraft 1.21.1) to Minecraft 1.20.1 on Fabric and Forge. See `migration.md` for the API differences.

### Added
- Added a GUI sprite atlas (`client.sprite.GuiSpriteManager`), because Minecraft 1.20.1 has neither the atlas nor `GuiGraphics#blitSprite`. Sprites in `assets/<namespace>/textures/gui/sprites` and their `gui.scaling` metadata (`stretch`, `tile`, `nine_slice`) work like on newer versions.
- Added the vanilla `widget/*`, `advancements/*`, `recipe_book/*`, `toast/*` and `container/slot` sprites, cut out of the 1.20.1 texture sheets by `assets/uilib/atlases/gui.json`. `widget/scroller`, `widget/scroller_background`, `widget/text_field`, `widget/text_field_highlighted`, `widget/cross_button` and `widget/cross_button_highlighted` have no 1.20.1 sheet and come with UI Lib.
- Added `gui.widget.WidgetSprites` in place of the missing vanilla class.
- Added a background blur (`client.BlurEffect`) for `BlurredBackground`, which Minecraft 1.20.1 does not have.
- Added horizontal scrolling to `ScrollContainer2DWidget` on Minecraft 1.20.1, where vanilla only passes on the vertical scroll.
- Added `getRight()`, `getBottom()` and `setHeight(int)` to `AbstractScrollArea`, which the 1.20.1 `AbstractWidget` does not have.

### Changed
- Ported UI Lib and `testmod` from Minecraft 1.21.1 to Minecraft 1.20.1 and Java 17 (Fabric API `0.92.13+1.20.1`, Fabric Loader `0.20.1`, Fabric Loom `1.10.5`, Forge `47.4.29`, Parchment `2023.09.03`, ModDevGradle (legacy Forge) `2.0.150`, Gradle `8.14.9`).
- Replaced the NeoForge modules with Forge modules. The artifact is now `uilib-forge`.
- `AbstractScreen` and `AbstractContainerScreen` draw their background from `render`, because Minecraft 1.20.1 leaves that to every screen.
- `AbstractScreen` releases the widget that was pressed, even when the mouse is no longer above it.
- `EditBoxWidget` draws its border inside its bounds, so scroll containers do not cut it off, and its cursor blinks without the screen having to tick it.
- The GitHub workflows run on Java 17 without the Gradle daemon and publish from `1.20.1` and `1.20.1-snapshot`.

### Fixed
- Fixed clicks in a `MultiLineEditBoxWidget` not moving the cursor, which is a bug in Minecraft 1.20.1.

## [9.1.0-PR2] - 2026-12-15

Backport of UI Lib 23.1.0 (Minecraft 26.4) to Minecraft 1.21.1. See `migration.md` for the API differences.

### Added
- Added `gui.widget.AbstractScrollArea` (with `ScrollbarSettings`) and `gui.widget.AbstractContainerWidget`, because the scrollable vanilla classes of the same name do not exist in Minecraft 1.21.1.
- Added `CycleButtonWidget.DisplayState`, `CycleButtonWidget.SpriteSupplier` and `CycleButtonWidget#resetValue()` in place of the missing vanilla `CycleButton` equivalents.
- Added `util.GuiSprites` for drawing sprites with blending enabled.
- Added `.github/workflows/publish-snapshot.yml`, which publishes `-PR` versions from `1.21.1-snapshot` to the DAQEM Maven snapshots repository.

### Changed
- Ported UI Lib and `testmod` from Minecraft 26.4 to Minecraft 1.21.1 and Java 21 (Fabric API `0.116.19+1.21.1`, Fabric Loader `0.20.1`, Fabric Loom Remap `1.17.21`, NeoForge `21.1.268`, NeoForm `1.21.1-20240808.144430`, Parchment `2024.11.17`, ModDevGradle `2.0.150`, Gradle `9.9.4`).
- UI Lib's own rendering methods keep their 26.4 names (`extractRenderState`, `extractRenderStateBase`, `extractTooltips`, `extractScrollbar`) and take `GuiGraphics`. Vanilla overrides use the 1.21.1 names (`render`, `renderWidget`, `renderBackground`, `renderString`).
- `AbstractContainerScreen` forwards mouse drags and releases to its widgets and draws the hovered slot tooltip, which Minecraft 1.21.1 does not do by itself.

### Removed
- Removed `IEditBoxWidget`, the `getBorderForArrowNavigation` overrides and the mouse cursor changes, which have no counterpart in Minecraft 1.21.1.

## [23.1.0] - 2026-12-11

### Changed
- Ported UI Lib and `testmod` from Minecraft 26.3 to Minecraft 26.4 (Fabric API `0.169.3+26.4`, Fabric Loader `0.20.1`, Fabric Loom `1.20.1`, NeoForge `26.4.0.19-beta`, NeoForm `26.4-1`, ModDevGradle `2.0.150`, Gradle `9.9.4`).
- Updated GUI rendering methods (`extractRenderState`, `extractWidgetRenderState`, `extractBackground`, `extractContents`, `extractScrollbar`, `extractPanorama`), `IScreenAccessor`, `ScreenAccessor`, and `EditBoxMixin` to single-argument `GuiGraphicsExtractor` using `mouseX()`, `mouseY()`, and `partialTicks()`.
- Migrated `RenderPipelines.GUI_TEXTURED` to `GuiPipeline.TEXTURED`, and replaced removed `Screen#addRenderableOnly`, `AbstractWidget#isHoveredOrFocused()` (`isHighlighted()`), and `Mth.clamp` (`Math.clamp`).
- Updated `CycleButtonWidget`, `uilib.accesswidener`, `META-INF/accesstransformer.cfg`, and `testmod` for the 15-parameter `CycleButton` constructor (`AbstractCycleButton`).
- Updated GitHub Actions workflows (`.github/workflows/publish.yml` and `.github/workflows/test.yml`) for `26.4` / `26.4-dev`.

## [22.1.0] - 2026-10-10

### Changed
- Ported UI Lib and `testmod` from Minecraft 26.2 to Minecraft 26.3 (Fabric API `0.162.0+26.3`, Fabric Loader `0.19.5`, Fabric Loom `1.18-SNAPSHOT`, NeoForge `26.3.0.64-beta`, NeoForm `26.3-1`, ModDevGradle `2.0.148`, Gradle `9.8.0`).
- Updated `testmod` input handling (`TestMod`, `TestScreen`, `TestModNeoForge`) from `GLFW` constants to `InputConstants` (`InputConstants.Type.KEYBOARD`, `InputConstants.UNKNOWN`, `InputConstants.KEY_LEFT`, `InputConstants.KEY_RIGHT`, `InputConstants.PRESS`).
- Cleaned up unused plugin repositories in `settings.gradle`, standardized `rootProject.name` to `UILib`, and updated GitHub Actions workflows for `26.3` / `26.3-dev`.

## [21.1.2] - 2026-08-30

### Added
- Added an overloaded constructor to `AbstractContainerScreen` accepting custom `imageWidth` and `imageHeight` parameters.

### Changed
- Switched mod publishing from `me.shedaniel.unified-publishing` to `me.modmuss50.mod-publish-plugin` (`2.1.1`) in `build.gradle` and `gradle/scripts/publishing.gradle`.
- Updated `.github/workflows/publish.yml` to run Modrinth (`publishModrinth`) and CurseForge (`publishCurseforge`) publishing as separate steps.

## [21.1.1] - 2026-07-04

### Added
- Added `TestOffsetScrollWidgetComponent` to `testmod-common` and registered it in `TestScreen` to cover scroll containers placed at a non-zero local offset.

### Fixed
- Fixed child component offset calculations in `ScrollContainerWidget`, `ScrollContainer2DWidget`, and `SkillTreeWidget` when the scroll container has a non-zero position relative to its parent component (reported by `Kd_Gaming1`).

## [21.1.0] - 2026-06-17

### Changed
- Ported UI Lib and `testmod` from Minecraft 26.1.1 to Minecraft 26.2 (Fabric API `0.152.1+26.2`, Fabric Loader `0.19.3`, NeoForge `26.2.0.1-beta`, NeoForm `26.2-1`, Gradle `9.5.0`).
- Updated active screen lookups from `Minecraft.getInstance().screen` to `Minecraft.getInstance().gui.screen()` across `BlurredBackground`, `ColorBackground`, `GradientBackground`, `PanoramaBackground`, `AbstractComponent`, `AbstractWidgetMixin`, and `testmod`.

## [20.1.4] - 2026-07-04

### Fixed
- Backported the `ScrollContainerWidget`, `ScrollContainer2DWidget`, and `SkillTreeWidget` offset positioning fix (and `TestOffsetScrollWidgetComponent`) to Minecraft 26.1.1 (reported by `Kd_Gaming1`).

## [20.1.3] - 2026-05-05

### Changed
- Added Minecraft `26.1.2` to `supported_minecraft_versions` (`26.1, 26.1.1, 26.1.2`).

### Fixed
- Updated `accesstransformer.cfg` (`public-f`) and `uilib.accesswidener` (`extendable`) so `EditBox#onValueChange(String)` is not marked `final` and can be overridden cleanly.

## [20.1.2] - 2026-04-07

### Changed
- Renamed rendering methods across APIs, components, widgets, and mixins for consistency with Minecraft 26.1's `GuiGraphicsExtractor` API:
  - `IRenderable#render` -> `extractRenderState` and `IRenderable#renderBase` -> `extractRenderStateBase` across all component classes.
  - `IScreenAccessor#uilib$renderBlurredBackground` -> `uilib$extractBlurredBackground` and `IScreenAccessor#uilib$renderPanoramaBackground` -> `uilib$extractPanoramaBackground`.
  - `ISkillTreeWidget#renderTooltips`, `ISkillTreeItemWidget#renderTooltips`, and `SkillTreeMovingComponent#renderTooltips` -> `extractTooltips` (and `renderConnections` -> `extractConnections`).

## [20.1.1] - 2026-04-07

### Fixed
- Fixed Fabric access widener packaging and `fabric.mod.json` configuration so `uilib.accesswidener` applies properly on Fabric (`fabric`, `testmod-fabric`, and `buildSrc` multiloader scripts).

## [20.1.0] - 2026-04-04

### Added
- Added `IScrollAreaAccessor` API interface (implemented by `AbstractScrollAreaAccessor`).
- Added NeoForge `META-INF/accesstransformer.cfg` covering `MultiLineEditBox`, `CycleButton`, and `EditBox#onValueChange`.

### Changed
- Ported UI Lib and `testmod` from Minecraft 1.21.11 to Minecraft 26.1.1 (supporting `26.1` and `26.1.1`; Java 25, Fabric API `0.145.3+26.1.1`, Fabric Loader `0.18.6`, Fabric Loom `1.15.5`, NeoForge `26.1.1.1-beta`, NeoForm `26.1.1-1`, ModDevGradle `2.0.141`, Gradle `9.2.0`).
- Migrated the multi-loader build setup from Architectury Loom to native Fabric Loom + ModDevGradle with `buildSrc` convention plugins (`multiloader-common.gradle`, `multiloader-loader.gradle`), removing `architectury.common.json`.
- Migrated rendering APIs, components, widgets, and mixins from `GuiGraphics` to `GuiGraphicsExtractor`, updating `EditBoxMixin`, `ScreenAccessor`, and `ScreenMixin` targets.
- Updated `uilib.accesswidener` namespace from `named` to `official`.

### Fixed
- Fixed GitHub Actions workflows and Maven/unified publishing configuration for the new multi-loader Gradle setup.

## [19.1.0] - 2026-02-19

### Fixed
- Fixed `EditBoxMixin` mixin conflict (`#58`) by moving the `@Redirect` in `renderWidget` from `GuiGraphics#blitSprite` to `EditBox#isBordered()` and capturing `GuiGraphics` at method head.
- Fixed `neoforge_version` property expansion in `neoforge.mods.toml` and `gradle/scripts/platform.gradle`.
- Fixed platform-specific `archiveClassifier` names for shadow and remapped sources jars.

## [19.0.2] - 2026-02-04

### Fixed
- Renamed the NeoForge mod entrypoint from `com.daqem.uilib.forge.UILibForge` to `com.daqem.uilib.neoforge.UILibNeoForge` and updated the mixin package in `neoforge/src/main/resources/uilib.mixins.json`.

## [19.0.1] - 2026-02-04

### Changed
- Refactored Gradle configuration into modular scripts under `gradle/scripts/` (`dependencies.gradle`, `java.gradle`, `maven-publishing.gradle`, `platform.gradle`, `publishing.gradle`).
- Updated Minecraft 1.21.11 dependencies (Fabric API `0.141.3+1.21.11`, Fabric Loader `0.18.4`, NeoForge `21.11.38-beta`, Parchment `1.21.11:2025.12.20`).

## [19.0.0] - 2025-12-20

### Changed
- Ported UI Lib to Minecraft 1.21.11 (Fabric API `0.140.0+1.21.11`, Fabric Loader `0.18.3`, NeoForge `21.11.0-beta`) and adopted the major-version-per-Minecraft-release versioning scheme.
- Migrated `ResourceLocation` references to `Identifier` across `UILib`, sprite components, `EditBoxMixin`, and `testmod`.
- Updated `ButtonWidget`, `CustomButtonWidget`, `CycleButtonWidget`, `MultiLineEditBoxWidget`, `ScrollContainer2DWidget`, and `SkillTreeWidget` for Minecraft 1.21.11 widget API changes.
- Extracted the built-in test UI into dedicated `testmod-common`, `testmod-fabric`, and `testmod-neoforge` subprojects.

### Removed
- Removed the Architectury API dependency (including `EventKeyPressed` and Architectury metadata/dependency declarations on Fabric and NeoForge).

## [2.1.4-1.21.9] / [2.1.4-1.21.6] - 2025-10-18

### Added
- Added `IScreen#children()` to the screen API.

### Fixed
- Fixed `instanceof AbstractScreen` checks in `AbstractWidgetMixin` and `ScreenMixin` to check `IScreen` instead, enabling `AbstractContainerScreen` and custom `IScreen` implementations to inherit widget positioning and narration support.

## [2.1.3-1.21.9] - 2025-10-03

### Added
- Added `AbstractScrollAreaAccessor` mixin (`uilib$isScrolling()`).

### Changed
- Ported UI Lib v2 from Minecraft 1.21.6 to Minecraft 1.21.9 (Fabric API `0.134.0+1.21.9`, NeoForge `21.9.9-beta`, Architectury `18.0.3`), updating input handling, `ScrollContainerWidget`, `ScrollContainer2DWidget`, `SkillTreeWidget`, and `TestScreen`.

## [2.1.3-1.21.6] - 2025-09-08

### Added
- Added the Skill Tree UI system (`ISkillTree`, `ISkillTreeItem`, `ISkillTreeWidget`, `ISkillTreeItemWidget`, `AbstractSkillTree`, `AbstractSkillTreeItem`, `SkillTreePositioner`, `SkillTreeComponent`, `SkillTreeMovingComponent`, `SkillTreeWidget`).
- Added `ScrollContainer2DWidget` for 2D panning/scrolling containers and `CustomButtonWidget` for custom sprite-backed buttons.

## [2.1.2-1.21.6] - 2025-09-07

### Added
- Added `AbstractContainerScreen` for UI Lib v2.

## [2.1.1-1.21.6] - 2025-09-07

### Removed
- Removed leftover debug logging from `ScreenMixin`.

## [2.1.0-1.21.6] - 2025-09-07

### Added
- Added `CombinedBackground`, `EmptyComponent`, `ColorComponent`, and `GradientComponent`.

### Changed
- Renamed `AbstractColorBackground` to `ColorBackground` and `AbstractGradientBackground` to `GradientBackground`.
- Retargeted builds to Minecraft 1.21.6 so a single release supports Minecraft `1.21.6`, `1.21.7`, and `1.21.8`.

## [2.0.2-1.21.7] - 2025-09-06

### Fixed
- Changed `ValidationErrors#minValue` and `ValidationErrors#maxValue` parameter types from `int` to `Number`.

## [2.0.1-1.21.7] - 2025-09-06

### Added
- Added `ScrollContainerWidget` and split parent hierarchy interfaces into `IComponentsParent` and `IWidgetsParent`.
- Added widget input validation support (`IInputValidatable`, `ValidationErrors`, `EditBoxMixin`, `widget/text_field_error` sprite, and validation rendering in `EditBoxWidget` and `MultiLineEditBoxWidget`).

## [2.0.0-1.21.7] - 2025-09-05

### Added
- Rebuilt UI Lib from the ground up as UI Lib v2 on Minecraft 1.21.7 with a component and vanilla-widget-backed architecture (`AbstractScreen`, `AbstractComponent`, `IScreen`, `IScreenAccessor`, `IComponent`, `IWidget`, `IParent`, `IRenderable`, `ICenterable`).
- Added screen backgrounds (`AbstractBackground`, `BlurredBackground`, `DarkenedBackground`, `PanoramaBackground`, `AbstractColorBackground`, `AbstractGradientBackground`).
- Added core components (`AbstractSpriteComponent`, `SpriteComponent`, `ItemComponent`, `TextComponent`, `ScrollingTextComponent`, `TruncatedTextComponent`, `MultiLineTextComponent`, `TruncatedMultiLineTextComponent`, `TextAlign`).
- Added widget wrappers (`ButtonWidget`, `CycleButtonWidget`, `EditBoxWidget`, `MultiLineEditBoxWidget`) and supporting mixins (`AbstractWidgetMixin`, `ScreenAccessor`, `ScreenMixin`).

### Removed
- Removed legacy UI Lib v1 components, custom event interfaces, advancement screen components, and custom texture abstractions.

## [1.0.3-1.21.5] - 2025-07-11

### Changed
- Maintenance release updating `gradle.properties` for Minecraft 1.21.5.

## [1.0.2-1.21.5] - 2025-03-27

### Fixed
- Fixed `TextureComponent` rendering in Minecraft 1.21.5 by correcting the `GuiGraphics#blit` arguments.

## [1.0.1-1.21.5] - 2025-03-26

### Fixed
- Fixed NeoForge `neoforge_loader_version` requirement (`10` -> `7`) on Minecraft 1.21.5.

## [1.0-1.21.5] - 2025-03-26

### Changed
- Ported UI Lib v1 to Minecraft 1.21.5.

## [1.0.1-1.21.1] - 2025-07-11

### Changed
- Maintenance release updating `gradle.properties` for Minecraft 1.21.1.

## [1.0-1.21.1] - 2025-01-22

### Changed
- Promoted UI Lib v1 for Minecraft 1.21 / 1.21.1 to stable `1.0`.

## [0.3.9-1.21] - 2024-10-21

### Changed
- Added Minecraft `1.21.1` to supported versions and updated NeoForge (`21.0.110-beta`) and Architectury (`13.0.6`).

## [0.3.8.1-1.21] - 2024-09-05

### Fixed
- Fixed background rendering order in `AbstractScreen` where the blurred background rendered after components and screen ticks.

## [0.3.8-1.21] - 2024-09-04

### Added
- Added `ScreenAccessor` mixin and `IScreenAccessor` interface.

### Removed
- Removed legacy Forge subproject and `ExpectPlatform` boilerplate.

## [0.3.7.1-1.21] - 2024-07-07

### Fixed
- Fixed minor bugs in `ButtonComponent`, `CycleButtonComponent`, `SliderComponent`, and `ScrollContentComponent`.

## [0.3.7-1.21] - 2024-07-04

### Added
- Added input validation (`IInputValidatable`, `widget/text_field_error` sprite) and `SoundManager`.

### Fixed
- Fixed issues across IO components (`TextBoxComponent`, `MultiLineTextBoxComponent`, `ButtonComponent`, `CycleButtonComponent`, `SliderComponent`) and scroll components (`ScrollBarComponent`, `ScrollContentComponent`, `ScrollPanelComponent`).

## [0.3.6-1.21] - 2024-07-02

### Added
- Added IO components (`ButtonComponent`, `CycleButtonComponent`, `SliderComponent`, `TextBoxComponent`, `MultiLineTextBoxComponent`, `AbstractScrollComponent`, `IIOComponent`, `IOComponentEntry`) and `AbstractSpriteComponent`.
- Added input event interfaces (`ICharTypable`, `IKeyPressable`, `IMouseReleasable` and corresponding event callbacks).

## [0.3.5.1-1.21] - 2024-06-24

### Fixed
- Excluded `architectury.common.json` from the NeoForge jar.

## [0.3.5-1.21] - 2024-06-19

### Changed
- Ported UI Lib to Minecraft 1.21 and Java 21, and added JUnit testing support.

## [0.3.5] - 2024-03-24

### Added
- Added `SelectionListComponent`, `SelectionItemComponent`, and `ISelectionItem`.

### Changed
- Updated how component input events are dispatched across `AbstractScreen`, `AbstractContainerScreen`, and `IRenderable`.

## [0.3.4] - 2024-03-19

### Fixed
- Adjusted `TabComponent` tooltip positioning.

## [0.3.3] - 2024-03-19

### Fixed
- Fixed rendering issues in `AbstractScreen` and `AbstractContainerScreen`.

## [0.3.2] - 2024-03-18

### Added
- Added `AbstractContainerScreen` support.

## [0.3.1] - 2024-02-20

### Fixed
- Fixed the right navigation arrow always appearing in `TabsContainerComponent`.

### Removed
- Removed unused test components.

## [0.3] - 2024-02-19

### Added
- Added Advancement screen components (`AdvancementsComponent`, `AdvancementTreeComponent`, `AdvancementTreeContainerComponent`, `AdvancementComponent`, `AdvancementWindowComponent`, `AdvancementBackgroundComponent`).
- Added `TabComponent`, `TabsContainerComponent`, `ArrowComponent`, `ArrowButtonComponent`, and tooltip support.

## [0.2.12] - 2024-02-15

### Added
- Added `IScreen#getFont()`.

## [0.2.11] - 2023-12-30

### Fixed
- Fixed `ConcurrentModificationException` in `AbstractScreen` event handling.

## [0.2.10] - 2023-12-30

### Fixed
- Fixed scroll content jumping to the bottom in `ScrollContentComponent` when the scroll panel was not completely filled.

## [0.2.9] - 2023-12-30

### Fixed
- Fixed scroll wheel color not updating to white in `ScrollBarComponent` when content changed.

## [0.2.8] - 2023-12-28

### Fixed
- Fixed `SolidColorComponent` size calculation.

## [0.2.7] - 2023-12-28

### Fixed
- Fixed `SolidColorComponent` positioning.

## [0.2.6] - 2023-12-28

### Added
- Added `SolidColorComponent` and improved text utilities.

## [0.2.5] - 2023-12-21

### Changed
- Moved `setColor` handling in `AbstractComponent`.

## [0.2.4] - 2023-12-21

### Added
- Added render-before-parent support to `IComponent` and `AbstractComponent`.
- Added Modrinth publishing support alongside CurseForge.

### Fixed
- Fixed `isHovered` detection on scaled components.

## [0.2.3] - 2023-12-14

### Fixed
- Fixed minor bugs in `AbstractComponent`, `TextComponent`, `ScrollBarComponent`, `ScrollContentComponent`, and `Textures`.

## [0.2.2] - 2023-12-13

### Added
- Added `AdvancementHoverComponent`, `AdvancementHoverBarComponent`, `AdvancementIconComponent`, `ItemComponent`, and `MultiLineText` / `MultiLineUtils`.

## [0.2.1] - 2023-11-16

### Changed
- Refactored scroll bar and scroll panel logic into `ScrollPanelComponent`, `ScrollBarComponent`, `ScrollContentComponent`, and `ScrollWheelComponent`, and added `IScrollBar#getDimension()`.

## [0.2] - 2023-11-13

### Added
- Added interactive component event interfaces (`IClickable`, `IHoverable`, `IDraggable`, `IScrollable`) and initial scroll panel and scrollbar functionality.

## [0.1] - 2023-11-10

### Added
- Initial release of UI Lib for Minecraft 1.20.1 (Fabric and Forge), providing `AbstractScreen`, backgrounds (`ColorBackground`, `GradientBackground`, `TextureBackground`), `AbstractComponent`, `TextureComponent`, `NineSlicedTextureComponent`, `IconComponent`, text rendering, and color manipulation utilities.
