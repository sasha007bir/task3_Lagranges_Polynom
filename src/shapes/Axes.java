package shapes;

import canvas.Coordinates;
import canvas.PixelCanvas;

import java.awt.Color;

public class Axes implements Drawable {
    private final Coordinates coords;
    private final int width, height;
    private final Color color;

    public Axes(Coordinates coords, int width, int height, Color color) {
        this.coords = coords;
        this.width = width;
        this.height = height;
        this.color = color;
    }

    @Override
    public void draw(PixelCanvas canvas) {
        int ox = (int) Math.round(coords.toScreenX(0));
        int oy = (int) Math.round(coords.toScreenY(0));
        new Line(0, oy, width - 1, oy, color).draw(canvas);
        new Line(ox, 0, ox, height - 1, color).draw(canvas);

        int fromX = (int) Math.ceil(coords.toMathX(0));
        int toX = (int) Math.floor(coords.toMathX(width));
        for (int k = fromX; k <= toX; k++) {
            int sx = (int) Math.round(coords.toScreenX(k));
            new Line(sx, oy - 3, sx, oy + 3, color).draw(canvas);
        }

        int fromY = (int) Math.ceil(coords.toMathY(height));
        int toY = (int) Math.floor(coords.toMathY(0));
        for (int k = fromY; k <= toY; k++) {
            int sy = (int) Math.round(coords.toScreenY(k));
            new Line(ox - 3, sy, ox + 3, sy, color).draw(canvas);
        }
    }
}
