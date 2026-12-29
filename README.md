# UILib
A UI Library for Minecraft mods.

## 26.4 editor APIs (client)

All editor APIs live under `com.daqem.uilib.gui`. Keep their construction and
registration in client entry points. The library stores no editor state on
disk and requires no consumer mod.

To build a local development version for integration with another project,
run the following from the repository root. Resolve the matching
`com.daqem.uilib:uilib-{common,fabric,neoforge}:23.2.0-questlines.2`
artifact from Maven Local in the consumer.

```sh
./gradlew --max-workers=2 -Pversion=23.2.0-questlines.2 \
  :common:publishToMavenLocal :fabric:publishToMavenLocal :neoforge:publishToMavenLocal
```

### HUD editor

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
save. Drag snaps to center unless Shift is down. Arrows nudge. Ctrl with arrows
changes anchors while preserving the current position. Shift with arrows edits
scale and opacity. Tab selects hidden entries too, and Space toggles visibility.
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
snapping. Space cycles nodes and arrows nudge or pan. Home fits the graph.
The equals and minus keys zoom at the center. Use `setEditable(false)`
for a viewer and `setGrid(0)` to disable snapping.

### Screens, input and layout

Existing render-only components and the skill tree remain available.

* Subclass `component.InputComponent` and implement vanilla listener methods.
  Give it a translated label for narration. `getTotalX/Y` include all parents.
  Add children before calling `super.init()` on your screen. For late additions
  call `positionUpdated()` on the parent. Both UILib screen types and both
  scroll containers discover interactive descendants. The hovered control
  gets the wheel first, then unhandled scroll events go to the container.
* Extend `LayeredScreen` for paint-order hit testing, capture through button
  release outside a control, and stacked overlays. Return true from
  `mouseClicked` to capture. Tab and Shift-Tab traverse focusable children,
  arrows navigate unless consumed, and typed text goes to the focused listener.
  Call `push(root, Mode.MODAL)` for a dimmed dialog or `Mode.POPUP` for a menu
  that also closes on outside click. Both isolate input and narration. Use
  `Mode.FLOATING` to leave lower controls accessible. Escape or `pop()` closes
  the top layer. Check `hasModal()` before handling global shortcuts.
  Rebuilds clear the stack. Override `InputComponent.cancelPointer()` to
  discard a preview when a modal or rebuild interrupts a captured drag.
* `layout.Layouts.row`, `column`, `grid` and `anchor` position measured
  components and widgets once, in parent-local pixels. Reapply on resize.
  `layout.DockPanel` follows a parent edge. Use its size callback to reflow
  adjacent content. Leave four pixels for the grip. Drag it or use arrows
  with optional Shift for larger steps.
* `Theme` supplies ARGB colors and a map of GUI sprites. Use `sprite` and
  `item` for scaled icons, `progress` with a fraction, and `animate` with
  elapsed and duration in milliseconds. Use `Theme.DEFAULT` or pass your own.

### Forms and menus

The following example belongs in a `LayeredScreen`. Import
`com.daqem.uilib.gui.form.*` and `com.daqem.uilib.gui.layout.Layouts`.

```java
var count = new Field<>(12d, value -> value == Math.rint(value)
        ? List.of() : List.of(integerRequired), this::saveCount);
var amount = new NumberField(font, 120, countLabel, 1, 64, 1, count);
var visible = Controls.checkbox(120, visibleLabel, new Field<>(true, this::saveVisible));
var choice = Popups.dropdown(this, font, 120, choiceLabel, Theme.DEFAULT,
        options, option -> option.displayName(), new Field<>(initial, this::saveChoice));
Layouts.column(8, 8, 4, List.of(amount, visible, choice));
addWidgets(List.of(amount, visible, choice));
```

`Field<T>` accepts an optional validator returning localized error components.
`submit` retains the last accepted value on error. Listen for changes to
persist, rebuild or update dependent controls. Widgets read the initial value
on construction. Rebuild them after an external value replacement. Number
fields retain invalid drafts. The step controls wheel increments. Use a
validator to enforce integer values. `Slider` uses the step for snapping.
`Controls.colorPicker` edits an ARGB integer. `Controls.tabs` takes a list
of labels and a zero-based integer field. `Controls.search` returns an edit
box wired to a filter.

For a context menu, handle `event.isRightMouse()` and call
`Popups.menu(screen, x, y, width, title, theme, actions)`. Each
`Popups.Action` pairs a label with a callback. `Popups.show` accepts a
custom popup component. A `SearchPicker<T>` can also be embedded directly.
It filters display names and aliases and accepts a custom cell painter.
For items, blocks or entities pass the appropriate client registry to
`SearchPicker.registry` with a translated name function and an item icon
function (use `ItemStack.EMPTY` for text only). Enable tags for # searches.
The callback receives a `Choice` with an id and tag flag. Recreate on reload.

`VirtualList<T>` uses fixed-size cells and a single scroll widget. Call
`setItems` to replace the data, `select` to reveal an index, and optionally
`onReorder` for an immutable reordered copy on drag release or Shift-arrow.
`VirtualTree<T>` takes a child provider and unique keys. Set roots with
`setRoots`. Click or press Enter to expand. An iterative traversal skips
repeated keys. Only visible rows are drawn.

`RichTextEditor` combines a `MultiLineEditBoxWidget`, formatting buttons and a
scrollable `RichTextView`. The built-in inline parser supports non-nested
bold, italic and strikethrough. Supply a parser and a list of `Format` marker
pairs for other formats. The parser receives incomplete drafts too. Use
`wrap(prefix, suffix)` for custom actions, and `source()` to access the plain
text. A standalone `RichTextView` accepts any styled component via `setContent`.

### Verification

Run the shared tests against all three classpaths and compile both test mods.

```sh
./gradlew --max-workers=2 :common:test :fabric:test :neoforge:test :testmod-fabric:compileJava :testmod-neoforge:compileJava
```

The NeoForge test mod runs on 26.4.0.25-beta to meet Knot 23.3.0's minimum.
The library itself still targets 26.4.0.19-beta.

In a test-mod client press F12 in a world for the editor demo. The original
test menu remains separately bindable. With mc-test installed, run
`mc-test run .` (add `--headed` on a desktop without Xvfb).
