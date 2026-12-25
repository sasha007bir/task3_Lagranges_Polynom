package shapes;

import canvas.Coordinates;
import canvas.PixelCanvas;

import java.awt.Color;
import java.util.function.DoubleUnaryOperator;
public class FunctionGraph implements Drawable {
    private static final double STEP = 0.5;
    private static final double MAX_COORD = 100000;

    private final double[] sx;
    private final double[] sy;
    private final Color color;

    public FunctionGraph(DoubleUnaryOperator f, Coordinates coords, int width, Color color) {
        this.color = color;
        int count = (int) (width / STEP) + 1;
        sx = new double[count];
        sy = new double[count];
        for (int i = 0; i < count; i++) {
            sx[i] = i * STEP;
            double y = f.applyAsDouble(coords.toMathX(sx[i]));
            sy[i] = coords.toScreenY(y);
        }
    }

    @Override
    public void draw(PixelCanvas canvas) {
        for (int i = 1; i < sx.length; i++) {
            if (isValid(i - 1) && isValid(i)) {
                new Line((int) Math.round(sx[i - 1]), (int) Math.round(sy[i - 1]),
                        (int) Math.round(sx[i]), (int) Math.round(sy[i]), color).draw(canvas);
            }
        }
    }

    /** Ближайшая к (x, y) точка графика в экранных координатах или null, если график весь за экраном. */
    public double[] findNearest(double x, double y) {
        int best = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < sx.length; i++) {
            if (!isValid(i)) {
                continue;
            }
            double dx = sx[i] - x;
            double dy = sy[i] - y;
            double dist = dx * dx + dy * dy;   // корень брать не нужно: сравнивать квадраты тоже можно
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        if (best < 0) {
            return null;
        }
        return new double[]{sx[best], sy[best]};
    }

    // Для NaN и бесконечности сравнение даёт false, поэтому они тоже отсекаются
    private boolean isValid(int i) {
        return Math.abs(sy[i]) < MAX_COORD;
    }
}
