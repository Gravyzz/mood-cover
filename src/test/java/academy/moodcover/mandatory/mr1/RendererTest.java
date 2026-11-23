package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import academy.moodcover.output.PngWriter;
import academy.moodcover.render.AffineTransformation;
import academy.moodcover.render.ColoredAffineTransformation;
import academy.moodcover.render.HorseshoeTransformation;
import academy.moodcover.render.Point;
import academy.moodcover.render.Render;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.SinusoidalTransformation;
import academy.moodcover.render.SphericalTransformation;
import academy.moodcover.render.SwirlTransformation;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: однопоточный рендерер. */
@DisplayName("MR1. Рендерер")
class RendererTest {

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        Point startPoint = new Point(4, 2);
        AffineTransformation transformation = new AffineTransformation(0.5, 2, 1, -1, 3, 4);
        Point newPoint = transformation.apply(startPoint);
        Point expectedPoint = new Point(7, 6);
        assertThat(newPoint).isEqualTo(expectedPoint);
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        Point startPointSin = new Point(Math.PI / 2, -Math.PI / 2);
        Point expectedPointSin = new Point(1, -1);
        Point newPointSin = new SinusoidalTransformation().apply(startPointSin);
        assertThat(newPointSin).isEqualTo(expectedPointSin);

        Point startPointSpher = new Point(1, -2);
        Point expectedPointSpher = new Point(0.2, -0.4);
        Point newPointSpher = new SphericalTransformation().apply(startPointSpher);
        assertThat(newPointSpher).isEqualTo(expectedPointSpher);

        Point startPointSwirl = new Point(0, 1);
        Point expectedPointSwirl = new Point(-0.5403023059, 0.8414709848);
        Point newPointSwirl = new SwirlTransformation().apply(startPointSwirl);
        assertThat(newPointSwirl.x()).isCloseTo(expectedPointSwirl.x(), within(1e-9));
        assertThat(newPointSwirl.y()).isCloseTo(expectedPointSwirl.y(), within(1e-9));

        Point startPointHors = new Point(3, 4);
        Point expectedPointHors = new Point(-1.4, 4.8);
        Point newPointHors = new HorseshoeTransformation().apply(startPointHors);
        assertThat(newPointHors).isEqualTo(expectedPointHors);

        Point origin = new Point(0, 0);
        Point newPointHorsZero = new HorseshoeTransformation().apply(origin);
        Point newPointSpherZero = new SphericalTransformation().apply(origin);
        assertThat(newPointHorsZero).isEqualTo(origin);
        assertThat(newPointSpherZero).isEqualTo(origin);
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize(@TempDir Path tempDir) throws IOException {
        RenderConfig config = testConfig();
        Path output = tempDir.resolve("test.png");
        BufferedImage image = new Render().render(config, new Random(42));

        new PngWriter().write(image, output);

        assertThat(Files.isRegularFile(output)).isTrue();
        assertThat(Files.size(output)).isPositive();
        assertThat(Files.readAllBytes(output)).startsWith(PNG_SIGNATURE);
        BufferedImage savedImage = ImageIO.read(output.toFile());
        assertThat(savedImage).isNotNull();
        assertThat(savedImage.getWidth()).isEqualTo(config.width());
        assertThat(savedImage.getHeight()).isEqualTo(config.height());
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage() {
        RenderConfig config = testConfig();
        Render render = new Render();

        BufferedImage first = render.render(config, new Random(42));
        BufferedImage second = render.render(config, new Random(42));

        assertThat(pixelsOf(first)).containsExactly(pixelsOf(second));
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage() {
        RenderConfig config = testConfig();
        Render render = new Render();

        BufferedImage first = render.render(config, new Random(42));
        BufferedImage second = render.render(config, new Random(43));

        assertThat(pixelsOf(first)).isNotEqualTo(pixelsOf(second));
    }

    private static RenderConfig testConfig() {
        return new RenderConfig(
                32,
                24,
                200,
                List.of(
                        new ColoredAffineTransformation(new AffineTransformation(0.5, 0, -0.4, 0, 0.5, 0.2), Color.RED),
                        new ColoredAffineTransformation(
                                new AffineTransformation(0.5, 0, 0.4, 0, 0.5, -0.2), Color.BLUE)),
                new SinusoidalTransformation());
    }

    private static int[] pixelsOf(BufferedImage image) {
        int width = image.getWidth();
        return image.getRGB(0, 0, width, image.getHeight(), null, 0, width);
    }
}
