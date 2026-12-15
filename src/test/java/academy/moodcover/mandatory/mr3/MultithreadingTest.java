package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads, @TempDir Path tempDir) throws IOException {
        BufferedImage image = readImage(render(tempDir, threads, "cover.png"));

        assertThat(image.getWidth()).isEqualTo(120);
        assertThat(image.getHeight()).isEqualTo(80);
        assertThat(Arrays.stream(pixels(image)).anyMatch(pixel -> pixel != Color.BLACK.getRGB()))
                .as("В изображении есть цветные пиксели")
                .isTrue();
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions(@TempDir Path tempDir) {
        for (int run = 0; run < 3; run++) {
            render(tempDir, 4, "run-" + run + ".png");
        }
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount(@TempDir Path tempDir) throws IOException {
        BufferedImage first = readImage(render(tempDir, 4, "first.png"));
        BufferedImage second = readImage(render(tempDir, 4, "second.png"));

        assertThat(second.getWidth()).isEqualTo(first.getWidth());
        assertThat(second.getHeight()).isEqualTo(first.getHeight());
        assertThat(pixels(second)).containsExactly(pixels(first));
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("config.json"), """
                {"width": 120, "height": 80, "iterations": 50000, "seed": 5}
                """);

        var result = CliRunner.run(
                tempDir,
                null,
                "benchmark",
                "--config",
                "config.json",
                "--threads",
                "1,2,4,8",
                "--output",
                "benchmark.md");

        assertThat(result.exitCode()).as("%s", result).isZero();
        Path report = tempDir.resolve("benchmark.md");
        assertThat(report).isRegularFile();
        String contents = Files.readString(report);

        String number = "\\d+(?:[.,]\\d+)?";
        for (int threads : new int[] {1, 2, 4, 8}) {
            String row = "(?m)^\\h*\\|\\h*" + threads + "\\h*\\|\\h*" + number + "\\h*\\|\\h*" + number + "\\h*\\|";
            assertThat(contents).as("Строка для %s потоков", threads).containsPattern(row);
        }
    }

    private static Path render(Path directory, int threads, String output) {
        var result = CliRunner.run(
                directory,
                null,
                "--width",
                "120",
                "--height",
                "80",
                "--iterations",
                "2500",
                "--seed",
                "5",
                "--threads",
                Integer.toString(threads),
                "--output",
                output);

        assertThat(result.exitCode()).as("%s", result).isZero();
        Path image = directory.resolve(output);
        assertThat(image).isRegularFile();
        return image;
    }

    private static BufferedImage readImage(Path path) throws IOException {
        BufferedImage image = ImageIO.read(path.toFile());
        assertThat(image).as("PNG %s", path).isNotNull();
        return image;
    }

    private static int[] pixels(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        return image.getRGB(0, 0, width, height, null, 0, width);
    }
}
