package com.daqem.uilib.gui.graph;

import com.daqem.uilib.UILib;
import com.mojang.blaze3d.platform.InputConstants;
import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.InputComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.*;

/**
 * Free-positioned graph. Node geometry is in graph units, with the origin at top left.
 * Override the draw hooks for domain visuals and the edit hooks for persistence.
 * Connections are proposals only. The owner supplies accepted edges via setGraph.
 */
public class GraphCanvas<K> extends InputComponent {
    public record Node<K>(K id, double x, double y, double width, double height) {
        public Node {
            Objects.requireNonNull(id);
            if (!(width > 0 && height > 0) || !Double.isFinite(x + width) || !Double.isFinite(y + height))
                throw new IllegalArgumentException("Invalid graph node");
        }

        public Node<K> move(double dx, double dy) { return new Node<>(id, x + dx, y + dy, width, height); }

        boolean intersects(double left, double top, double right, double bottom) {
            return x <= right && x + width >= left && y <= bottom && y + height >= top;
        }
    }

    public record Edge<K>(K from, K to) {}
    public record Bounds(int x, int y, int width, int height) {
        public int right() { return x + width; }
        public int bottom() { return y + height; }
        public int midY() { return y + height / 2; }
    }

    private enum Gesture { PAN, BOX, MOVE, CONNECT, MAP }
    private final SequencedMap<K, Node<K>> nodes = new LinkedHashMap<>();
    private final SequencedSet<K> selected = new LinkedHashSet<>();
    private List<Edge<K>> edges = List.of();
    private Viewport camera = new Viewport(0, 0, 1);
    protected final Theme theme;
    private double grid = 8;
    private boolean minimap = true;
    private boolean editable = true;
    private Gesture gesture;
    private double startX, startY, currentX, currentY;
    private Node<K> source;
    private final Map<K, Node<K>> originals = new LinkedHashMap<>();

    public GraphCanvas(int x, int y, int width, int height, Component label, Theme theme) {
        super(x, y, width, height, label);
        this.theme = theme;
    }

    public void setGraph(Collection<Node<K>> values, Collection<Edge<K>> links) {
        var next = new LinkedHashMap<K, Node<K>>();
        for (var node : values) {
            if (next.put(node.id, node) != null) throw new IllegalArgumentException("Duplicate node id");
        }
        edges = List.copyOf(links);
        nodes.clear();
        nodes.putAll(next);
        gesture = null;
        originals.clear();
        selected.retainAll(nodes.keySet());
    }

    public List<Node<K>> nodes() { return List.copyOf(nodes.values()); }
    public List<Edge<K>> edges() { return edges; }
    public Set<K> selection() { return Set.copyOf(selected); }
    public Viewport camera() { return camera; }
    public void setCamera(Viewport value) { camera = Objects.requireNonNull(value); }
    public void setMinimap(boolean show) { minimap = show; }
    public void setEditable(boolean value) {
        if (!value) cancelPointer();
        editable = value;
    }
    public void setGrid(double units) {
        if (units < 0 || !Double.isFinite(units)) throw new IllegalArgumentException("Invalid grid");
        grid = units;
    }

    public void select(Collection<K> ids) {
        selected.clear();
        selected.addAll(ids);
        selected.retainAll(nodes.keySet());
        selectionChanged(selection());
    }

    protected void selectionChanged(Set<K> ids) {}
    protected void moved(List<Node<K>> changed) {}
    protected void connect(K from, Optional<K> to, double worldX, double worldY) {}
    protected void activate(Optional<K> id, double worldX, double worldY) {}
    protected Component nodeLabel(K id) { return Component.literal(id.toString()); }

    public double worldX(double screenX) { return camera.worldX(screenX - getTotalX()); }
    public double worldY(double screenY) { return camera.worldY(screenY - getTotalY()); }

    public Bounds bounds(Node<K> node) {
        return new Bounds(getTotalX() + (int) Math.round(camera.localX(node.x)),
                getTotalY() + (int) Math.round(camera.localY(node.y)),
                Math.max(1, (int) Math.round(node.width * camera.zoom())),
                Math.max(1, (int) Math.round(node.height * camera.zoom())));
    }

    public Optional<K> hit(double x, double y) {
        if (!isMouseOver(x, y) || inMap(x, y)) return Optional.empty();
        double wx = worldX(x), wy = worldY(y);
        for (var n : nodes.reversed().values()) {
            if (n.intersects(wx, wy, wx, wy)) return Optional.of(n.id);
        }
        return Optional.empty();
    }

    private record Extent(double x, double y, double w, double h) {}
    private Extent extent() {
        double x = Double.POSITIVE_INFINITY, y = x, right = -x, bottom = -x;
        for (var n : nodes.values()) {
            x = Math.min(x, n.x);
            y = Math.min(y, n.y);
            right = Math.max(right, n.x + n.width);
            bottom = Math.max(bottom, n.y + n.height);
        }
        return new Extent(x, y, right - x, bottom - y);
    }

    public void centerOn(double x, double y) {
        camera = new Viewport(x - getWidth() / (2 * camera.zoom()), y - getHeight() / (2 * camera.zoom()), camera.zoom());
    }

    public void fit() {
        if (nodes.isEmpty()) return;
        var box = extent();
        double zoom = Math.min((getWidth() - 24) / box.w, (getHeight() - 24) / box.h);
        camera = new Viewport(0, 0, Math.clamp(zoom, .05, 8));
        centerOn(box.x + box.w / 2, box.y + box.h / 2);
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (gesture == null) camera = camera.zoomAt(x - getTotalX(), y - getTotalY(), Math.pow(1.2, dy));
        return true;
    }

    @Override public void cancelPointer() {
        if (gesture == Gesture.MOVE) nodes.putAll(originals);
        originals.clear();
        gesture = null;
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        cancelPointer();
        startX = currentX = e.x();
        startY = currentY = e.y();
        if (e.isMiddleMouse() || (e.isLeftMouse() && e.hasAltDown())) {
            gesture = Gesture.PAN;
            return true;
        }
        if (!e.isLeftMouse()) return false;
        if (inMap(startX, startY)) {
            gesture = Gesture.MAP;
            seekMap();
            return true;
        }
        var id = hit(startX, startY);
        if (twice) {
            activate(id, worldX(startX), worldY(startY));
            return true;
        }
        if (editable) {
            for (var node : nodes.reversed().values()) {
                var b = bounds(node);
                if (Math.abs(b.right() - startX) <= 4 && Math.abs(b.midY() - startY) <= 4) {
                    source = node;
                    gesture = Gesture.CONNECT;
                    return true;
                }
            }
        }
        if (id.isEmpty()) {
            if (!e.hasShiftDown()) selected.clear();
            gesture = editable ? Gesture.BOX : Gesture.PAN;
        } else {
            K key = id.get();
            if (!e.hasShiftDown() && !selected.contains(key)) selected.clear();
            if (e.hasShiftDown() && selected.contains(key)) selected.remove(key);
            else selected.add(key);
            if (editable && selected.contains(key)) {
                source = nodes.get(key);
                gesture = Gesture.MOVE;
                originals.clear();
                selected.forEach(k -> originals.put(k, nodes.get(k)));
            }
        }
        selectionChanged(selection());
        return true;
    }

    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (gesture == null) return false;
        currentX = e.x();
        currentY = e.y();
        switch (gesture) {
            case PAN -> camera = camera.pan(dx, dy);
            case MAP -> seekMap();
            case MOVE -> {
                double x = (currentX - startX) / camera.zoom();
                double y = (currentY - startY) / camera.zoom();
                if (grid > 0 && !e.hasShiftDown()) {
                    x = Math.round((source.x + x) / grid) * grid - source.x;
                    y = Math.round((source.y + y) / grid) * grid - source.y;
                }
                for (var n : originals.values()) nodes.put(n.id, n.move(x, y));
            }
            default -> {}
        }
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent e) {
        Gesture done = gesture;
        gesture = null;
        if (done == Gesture.MOVE) {
            var changed = originals.values().stream().filter(n -> !n.equals(nodes.get(n.id))).map(n -> nodes.get(n.id)).toList();
            originals.clear();
            if (!changed.isEmpty()) moved(changed);
        } else if (done == Gesture.CONNECT) {
            connect(source.id, hit(e.x(), e.y()), worldX(e.x()), worldY(e.y()));
        } else if (done == Gesture.BOX) {
            for (var n : nodes.values()) {
                if (n.intersects(worldX(Math.min(startX, e.x())), worldY(Math.min(startY, e.y())),
                        worldX(Math.max(startX, e.x())), worldY(Math.max(startY, e.y())))) selected.add(n.id);
            }
            selectionChanged(selection());
        }
        return done != null;
    }

    @Override public boolean keyPressed(KeyEvent key) {
        if (gesture != null) return true;
        if (key.key() == InputConstants.KEY_HOME) fit();
        else if (key.key() == InputConstants.KEY_EQUALS || key.key() == InputConstants.KEY_MINUS) {
            camera = camera.zoomAt(getWidth() / 2d, getHeight() / 2d, key.key() == InputConstants.KEY_EQUALS ? 1.2 : 1 / 1.2);
        } else if (key.isSelectAll()) select(nodes.keySet());
        else if (key.isSelection() && !nodes.isEmpty()) {
            var keys = List.copyOf(nodes.keySet());
            K id = keys.get(selected.isEmpty() ? 0 : (keys.indexOf(selected.getFirst()) + 1) % keys.size());
            var n = nodes.get(id);
            centerOn(n.x + n.width / 2, n.y + n.height / 2);
            select(List.of(id));
        } else if (key.isLeft() || key.isRight() || key.isUp() || key.isDown()) {
            int dx = key.isLeft() ? -1 : key.isRight() ? 1 : 0;
            int dy = key.isUp() ? -1 : key.isDown() ? 1 : 0;
            if (editable && !selected.isEmpty()) {
                for (K id : selected) nodes.put(id, nodes.get(id).move(dx, dy));
                moved(selected.stream().map(nodes::get).toList());
            } else camera = camera.pan(-dx * 10, -dy * 10);
        } else return false;
        return true;
    }

    @Override public void updateNarration(NarrationElementOutput output) {
        super.updateNarration(output);
        output.add(NarratedElementType.USAGE, UILib.translatable("graph.help", selected.size(), nodes.size()));
        if (!selected.isEmpty()) output.add(NarratedElementType.HINT, nodeLabel(selected.getFirst()));
    }

    protected void drawNode(GuiGraphicsExtractor g, Node<K> node, Bounds b, boolean selected, boolean hovered) {
        g.fill(b.x, b.y, b.right(), b.bottom(), theme.panel());
        g.outline(b.x, b.y, b.width, b.height, selected ? theme.accent() : hovered ? theme.text() : theme.border());
    }

    protected void drawEdge(GuiGraphicsExtractor g, Edge<K> edge, Bounds from, Bounds to) {
        line(g, from.right(), from.midY(), to.x, to.midY(), theme.border());
    }

    protected void line(GuiGraphicsExtractor g, int x, int y, int endX, int endY, int color) {
        int mid = x + (endX - x) / 2;
        g.horizontalLine(x, mid, y, color);
        g.verticalLine(mid, y, endY, color);
        g.horizontalLine(mid, endX, endY, color);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float tick, int w, int h) {
        int x = getTotalX(), y = getTotalY(), right = x + getWidth(), bottom = y + getHeight();
        g.enableScissor(x, y, right, bottom);
        try {
            g.fill(x, y, right, bottom, theme.background());
            for (var edge : edges) {
                var from = nodes.get(edge.from);
                var to = nodes.get(edge.to);
                if (from != null && to != null) {
                    var a = bounds(from);
                    var b = bounds(to);
                    if (Math.max(a.right(), b.right()) >= x && Math.min(a.x, b.x) < right
                            && Math.max(a.bottom(), b.bottom()) >= y && Math.min(a.y, b.y) < bottom)
                        drawEdge(g, edge, a, b);
                }
            }
            var hover = hit(mx, my).orElse(null);
            for (var n : nodes.values()) {
                var b = bounds(n);
                if (b.right() < x || b.x >= right || b.bottom() < y || b.y >= bottom) continue;
                drawNode(g, n, b, selected.contains(n.id), n.id.equals(hover));
                if (editable) g.fill(b.right() - 2, b.midY() - 2, b.right() + 3, b.midY() + 3, theme.accent());
            }
            if (gesture == Gesture.BOX) {
                g.outline((int) Math.min(startX, currentX), (int) Math.min(startY, currentY),
                        (int) Math.abs(currentX - startX), (int) Math.abs(currentY - startY), theme.accent());
            } else if (gesture == Gesture.CONNECT) {
                var b = bounds(source);
                line(g, b.right(), b.midY(), mx, my, theme.accent());
            }
            if (showMap()) drawMap(g);
        } finally {
            g.disableScissor();
        }
    }

    private boolean inMap(double x, double y) {
        return showMap() && x >= mapX() && x < mapX() + 80 && y >= mapY() && y < mapY() + 48;
    }

    private boolean showMap() { return minimap && !nodes.isEmpty() && getWidth() >= 180 && getHeight() >= 100; }
    private int mapX() { return getTotalX() + getWidth() - 84; }
    private int mapY() { return getTotalY() + getHeight() - 52; }

    private Viewport mapCamera() {
        var box = extent();
        double zoom = Math.min(76 / box.w, 44 / box.h);
        return new Viewport(box.x + box.w / 2 - 40 / zoom, box.y + box.h / 2 - 24 / zoom, zoom);
    }

    private void seekMap() {
        var map = mapCamera();
        centerOn(map.worldX(currentX - mapX()), map.worldY(currentY - mapY()));
    }

    private void drawMap(GuiGraphicsExtractor g) {
        var map = mapCamera();
        int x = mapX(), y = mapY();
        g.enableScissor(x, y, x + 80, y + 48);
        try {
            g.fill(x, y, x + 80, y + 48, theme.panel());
            for (var node : nodes.values()) {
                int left = x + (int) map.localX(node.x), top = y + (int) map.localY(node.y);
                g.fill(left, top, left + Math.max(1, (int) (node.width * map.zoom())),
                        top + Math.max(1, (int) (node.height * map.zoom())), selected.contains(node.id) ? theme.accent() : theme.border());
            }
            g.outline(x + (int) map.localX(camera.x()), y + (int) map.localY(camera.y()),
                    (int) (getWidth() * map.zoom() / camera.zoom()), (int) (getHeight() * map.zoom() / camera.zoom()), theme.text());
        } finally {
            g.disableScissor();
        }
    }
}
