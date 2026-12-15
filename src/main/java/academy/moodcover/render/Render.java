package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Render {
    private static final Logger LOG = LoggerFactory.getLogger(Render.class);
    private static final int PROGRESS_UPDATES = 4;

    public BufferedImage render(RenderConfig config, Random random) {
        PixelBuffer buffer = renderChunk(config, random, config.iterationCount());
        return buffer.toImage();
    }

    public BufferedImage render(RenderConfig config, Random random, int threads)
            throws InterruptedException, ExecutionException {
        if (threads <= 0) {
            throw new IllegalArgumentException("Число потоков должно быть больше нуля");
        }

        int iterations = config.iterationCount();
        int taskCount = Math.min(threads, iterations);
        if (taskCount == 1) {
            return render(config, random);
        }

        int baseIterations = iterations / taskCount;
        int remainder = iterations % taskCount;

        try (ExecutorService pool = Executors.newFixedThreadPool(taskCount)) {
            List<Future<PixelBuffer>> futures = new ArrayList<>(taskCount);

            for (int i = 0; i < taskCount; i++) {
                int chunkIterations = baseIterations + (i < remainder ? 1 : 0);
                Random chunkRandom = new Random(random.nextLong());
                futures.add(pool.submit(() -> renderChunk(config, chunkRandom, chunkIterations)));
            }

            PixelBuffer total = futures.getFirst().get();
            for (int i = 1; i < futures.size(); i++) {
                total.mergeFrom(futures.get(i).get());
            }
            return total.toImage();
        }
    }

    private PixelBuffer renderChunk(RenderConfig config, Random random, int iterationCount) {
        PixelBuffer buffer = new PixelBuffer(config.width(), config.height());
        double x = random.nextDouble() * 2 - 1;
        double y = random.nextDouble() * 2 - 1;
        Point point = new Point(x, y);

        int logInterval = Math.ceilDiv(iterationCount, PROGRESS_UPDATES);

        for (int i = 0; i < iterationCount; i++) {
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
            if (completedIterations % logInterval == 0 || completedIterations == iterationCount) {
                LOG.info("Выполнено итераций: {} из {}", completedIterations, iterationCount);
            }
        }

        return buffer;
    }
}
