package canvas;

public class Coordinates {
    private final double originX;
    private final double originY;
    private final double scale;

    public Coordinates(double originX, double originY, double scale) {
        this.originX = originX;
        this.originY = originY;
        this.scale = scale;
    }

    public double toScreenX(double x) {
        return originX + x * scale;
    }

    public double toScreenY(double y) {
        return originY - y * scale;
    }

    public double toMathX(double screenX) {
        return (screenX - originX) / scale;
    }

    public double toMathY(double screenY) {
        return (originY - screenY) / scale;
    }
}
