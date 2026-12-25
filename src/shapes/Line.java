package shapes;

import canvas.PixelCanvas;

import java.awt.Color;
public class Line implements Drawable {
    private static final int MAX_LENGTH = 5000;

    private final int x1, y1, x2, y2;
    private final Color color;

    public Line(int x1, int y1, int x2, int y2, Color color) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
    }

    @Override
    public void draw(PixelCanvas canvas) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        if (dx > MAX_LENGTH || dy > MAX_LENGTH) {
            return;
        }

        int stepX = x1 < x2 ? 1 : -1;
        int stepY = y1 < y2 ? 1 : -1;
        int error = dx - dy;
        int x = x1;
        int y = y1;

        while (true) {
            canvas.setPixel(x, y, color);
            if (x == x2 && y == y2) {
                return;
            }
            int doubled = 2 * error;
            if (doubled > -dy) {
                error -= dy;
                x += stepX;
            }
            if (doubled < dx) {
                error += dx;
                y += stepY;
            }
        }
    }
}
