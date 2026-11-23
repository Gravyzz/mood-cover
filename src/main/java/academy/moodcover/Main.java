package academy.moodcover;

import academy.moodcover.output.PngWriter;
import academy.moodcover.render.AffineTransformation;
import academy.moodcover.render.ColoredAffineTransformation;
import academy.moodcover.render.HorseshoeTransformation;
import academy.moodcover.render.NonlinearTransformationMixer;
import academy.moodcover.render.Render;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.SinusoidalTransformation;
import academy.moodcover.render.SphericalTransformation;
import academy.moodcover.render.SwirlTransformation;
import academy.moodcover.render.WeightedTransformation;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    private static final long DEMO_SEED = 42L;
    private static final Path DEMO_OUTPUT = Path.of("result.png");

    private static final RenderConfig DEMO_CONFIG = new RenderConfig(
            800,
            600,
            50_000,
            List.of(
                    new ColoredAffineTransformation(new AffineTransformation(1, 1, 0.0, 0.3, 0.5, 0.0), Color.RED),
                    new ColoredAffineTransformation(
                            new AffineTransformation(-0.4, 0.3, 0.2, 0.3, 0.4, -0.1), Color.BLUE),
                    new ColoredAffineTransformation(
                            new AffineTransformation(0.3, -0.5, -0.2, 0.5, 0.3, 0.1), Color.GREEN)),
            new NonlinearTransformationMixer(List.of(
                    new WeightedTransformation(new SwirlTransformation(), 1.0),
                    new WeightedTransformation(new HorseshoeTransformation(), 0.8),
                    new WeightedTransformation(new SphericalTransformation(), 0.6),
                    new WeightedTransformation(new SinusoidalTransformation(), 0.4))));

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        BufferedImage image = new Render().render(DEMO_CONFIG, new Random(DEMO_SEED));
        try {
            new PngWriter().write(image, DEMO_OUTPUT);
            System.out.println("PNG сохранён: " + DEMO_OUTPUT.toAbsolutePath());
        } catch (IOException exception) {
            LOG.error("Не удалось сохранить PNG: {}", DEMO_OUTPUT.toAbsolutePath(), exception);
            System.exit(1);
        }
    }
}
