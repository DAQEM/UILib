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

### Graph canvas

Add a `gui.graph.GraphCanvas<K>` to a `gui.LayeredScreen` with `addComponent`.
Keys identify nodes independently from their geometry. For example,

```java
var graph = new GraphCanvas<String>(0, 0, 320, 180, label, Theme.DEFAULT) {
    @Override protected void moved(List<Node<String>> changed) { savePositions(changed); }
    @Override protected void connect(String from, Optional<String> to, double x, double y) {
        proposeLink(from, to, x, y);
    }
};
graph.setGraph(List.of(new GraphCanvas.Node<>("a", 0, 0, 40, 20),
                       new GraphCanvas.Node<>("b", 96, 24, 32, 32)),
               List.of(new GraphCanvas.Edge<>("a", "b")));
graph.fit();
addComponent(graph);
```

All input coordinates and draw bounds are absolute GUI pixels. Node positions
are graph-space top lefts. Use `worldX/Y`, `bounds`, `hit`, `camera` and
`setCamera` for coordinate conversion and session restore. Override
`drawEdge`, `drawNode`, `nodeLabel`, `selectionChanged` and `activate` (double
click) as needed. Supply accepted links with `setGraph`. Dangling endpoints
are skipped. Supply any number of incoming edges per node.

Wheel zooms at the cursor. Alt-drag or middle drag pans. Drag the minimap to
recenter, drag empty space to box select, Shift-click to toggle selection,
and drag a right handle to propose a link. Shift during drag bypasses grid
snapping. Space cycles nodes and arrows nudge or pan. Use `setEditable(false)`
for a viewer and `setGrid(0)` to disable snapping.
