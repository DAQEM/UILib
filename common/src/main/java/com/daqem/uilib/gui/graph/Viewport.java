package com.daqem.uilib.gui.graph;

/** The graph-space point at the viewport's top left and the pixels per graph unit. */
public record Viewport(double x, double y, double zoom) {
    public Viewport {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(zoom) || zoom <= 0) {
            throw new IllegalArgumentException("Invalid graph camera");
        }
    }

    public double worldX(double localX) { return x + localX / zoom; }
    public double worldY(double localY) { return y + localY / zoom; }
    public double localX(double worldX) { return (worldX - x) * zoom; }
    public double localY(double worldY) { return (worldY - y) * zoom; }

    public Viewport zoomAt(double localX, double localY, double factor) {
        double next = Math.clamp(zoom * factor, .05, 8);
        return new Viewport(worldX(localX) - localX / next, worldY(localY) - localY / next, next);
    }

    public Viewport pan(double dx, double dy) {
        return new Viewport(x - dx / zoom, y - dy / zoom, zoom);
    }
}
