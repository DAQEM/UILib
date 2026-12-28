# UILib
A UI Library for Minecraft mods.

## 26.4 editor APIs (client)

Development artifacts for HUD integration are available locally as
`com.daqem.uilib:uilib-{common,fabric,neoforge}:23.2.0-questlines.1` via Maven Local.
Register measured entries when opening `com.daqem.uilib.gui.hud.HudEditorScreen`.

```java
var state = new HudPlacement(HudPlacement.Anchor.END, HudPlacement.Anchor.START,
        8, 8, 1f, 1f, true);
var entry = new HudElement(label, 100, 12, state,
        (graphics, opacity) -> drawAtOrigin(graphics, opacity), this::saveSettings);
var screen = new HudEditorScreen(title, List.of(entry));
```

The renderer receives a translated and scaled pose. Apply the opacity argument to
your colors. Use `entry.draw(graphics, width, height, currentSettings)` in your
HUD layer. START and END measure inward, CENTER is a signed displacement.
Add one to legacy bottom offsets that reserve the last pixel and subtract it on
save. Drag snaps to center unless Shift is down. Arrows nudge, Shift with arrows
edits scale and opacity, Tab selects hidden entries too, and Space toggles them.
The save callback receives a complete immutable placement on release or key edit.
