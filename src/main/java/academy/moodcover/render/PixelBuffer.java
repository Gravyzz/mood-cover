package academy.moodcover.render;

import java.awt.Color;
import java.awt.image.BufferedImage;

public final class PixelBuffer {
    private int width;
    private int height;
    private final int[][] hitCounts;
    private final long[][] redSums;
    private final long[][] greenSums;
    private final long[][] blueSums;

    public PixelBuffer(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Высота и ширина должны быть положительными");
        }
        this.width = width;
        this.height = height;
        this.hitCounts = new int[height][width];
        this.redSums = new long[height][width];
        this.greenSums = new long[height][width];
        this.blueSums = new long[height][width];
    }

    public void addHit(int x, int y, Color color) {
        hitCounts[y][x]++;
        redSums[y][x] += color.getRed();
        greenSums[y][x] += color.getGreen();
        blueSums[y][x] += color.getBlue();
    }

    public void mergeFrom(PixelBuffer other) {
        if (width != other.width || height != other.height) {
            throw new IllegalArgumentException("Размеры буферов должны совпадать");
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                hitCounts[y][x] += other.hitCounts[y][x];
                redSums[y][x] += other.redSums[y][x];
                greenSums[y][x] += other.greenSums[y][x];
                blueSums[y][x] += other.blueSums[y][x];
            }
        }
    }

    public BufferedImage toImage() {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int hits = hitCounts[y][x];
                if (hits == 0) {
                    continue;
                }
                int red = (int) Math.round(redSums[y][x] / (double) hits);
                int green = (int) Math.round(greenSums[y][x] / (double) hits);
                int blue = (int) Math.round(blueSums[y][x] / (double) hits);
                Color color = new Color(red, green, blue);
                image.setRGB(x, y, color.getRGB());
            }
        }
        return image;
    }
}
