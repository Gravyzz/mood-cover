package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

public final class Render {

    public BufferedImage render(RenderConfig config, Random random) {
        PixelBuffer buffer = new PixelBuffer(config.width(), config.height());
        double x = random.nextDouble() * 2 - 1;
        double y = random.nextDouble() * 2 - 1;
        Point point = new Point(x, y);
        for (int i = 0; i < config.iterationCount(); i++) {
            List<ColoredAffineTransformation> affineTransformations = config.affineTransformations();
            ColoredAffineTransformation coloredAffineTransformation =
                    affineTransformations.get(random.nextInt(affineTransformations.size()));
            Point transformationAffinePoint =
                    coloredAffineTransformation.transformation().apply(point);
            point = config.nonlinearTransformation().apply(transformationAffinePoint);
            double imageX = (point.x() + 1.0) / 2.0 * config.width();
            double imageY = (point.y() + 1.0) / 2.0 * config.height();

            if (imageX >= 0.0 && imageX < config.width() && imageY >= 0.0 && imageY < config.height()) {
                int pixelX = (int) imageX;
                int pixelY = (int) imageY;
                buffer.addHit(pixelX, pixelY, coloredAffineTransformation.color());
            }
        }
        return buffer.toImage();
    }
}
