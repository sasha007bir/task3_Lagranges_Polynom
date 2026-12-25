package canvas;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ImageCanvas implements PixelCanvas {
    private final BufferedImage image;
    private final Color background;

    public ImageCanvas(int width, int height, Color background) {
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        this.background = background;
        clear();
    }

    @Override
    public void setPixel(int x, int y, Color color) {
        if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) {
            return;
        }
        image.setRGB(x, y, color.getRGB());
    }

    public void clear() {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                setPixel(x, y, background);
            }
        }
    }

    public BufferedImage toImage() {
        return image;
    }
}
