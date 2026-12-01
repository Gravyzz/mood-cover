package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Render {
    private static final Logger LOG = LoggerFactory.getLogger(Render.class);
    private static final int PROGRESS_UPDATES = 4;

    public BufferedImage render(RenderConfig config, Random random) {
        PixelBuffer buffer = new PixelBuffer(config.width(), config.height());
        double x = random.nextDouble() * 2 - 1;
        double y = random.nextDouble() * 2 - 1;
        Point point = new Point(x, y);
        int totalIterations = config.iterationCount();
        int logInterval = Math.ceilDiv(totalIterations, PROGRESS_UPDATES);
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
            int completedIterations = i + 1;
            if (completedIterations % logInterval == 0 || completedIterations == totalIterations) {
                LOG.info("Выполнено итераций: {} из {}", completedIterations, totalIterations);
            }
        }
        return buffer.toImage();
    }
}
