package shapes;

import canvas.PixelCanvas;

import java.awt.Color;

public class PointMarker implements Drawable {
    private static final int DEFAULT_HALF_SIZE = 3;

    private final int x, y;
    private final Color color;
    private final int halfSize;

    public PointMarker(int x, int y, Color color) {
        this(x, y, color, DEFAULT_HALF_SIZE);
    }

    public PointMarker(int x, int y, Color color, int halfSize) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.halfSize = halfSize;
    }

    @Override
    public void draw(PixelCanvas canvas) {
        for (int dy = -halfSize; dy <= halfSize; dy++) {
            for (int dx = -halfSize; dx <= halfSize; dx++) {
                canvas.setPixel(x + dx, y + dy, color);
            }
        }
    }
}
