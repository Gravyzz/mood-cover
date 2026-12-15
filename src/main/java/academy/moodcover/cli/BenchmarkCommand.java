package academy.moodcover.cli;

import academy.moodcover.config.ConfigOverrides;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.JsonConfigReader;
import academy.moodcover.config.RunConfig;
import academy.moodcover.output.PngWriter;
import academy.moodcover.render.Render;
import academy.moodcover.render.RenderConfig;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "benchmark", mixinStandardHelpOptions = true, description = "Сравнение времени рендера")
public final class BenchmarkCommand implements Callable<Integer> {
    private static final ConfigOverrides NO_CLI_OVERRIDES =
            new ConfigOverrides(null, null, null, null, null, null, null, null, null, null);
    private static final double NANOS_PER_MILLISECOND = 1_000_000.0;

    @Option(names = "--config", required = true, description = "Путь к JSON-конфигу")
    private @Nullable Path configPath;

    @Option(names = "--threads", split = ",", defaultValue = "1,2,4,8", description = "Числа потоков через запятую")
    private List<Integer> threadCounts = new ArrayList<>();

    @Option(names = "--output", description = "Путь к Markdown-отчёту")
    private Path reportPath = Path.of("benchmark.md");

    @Override
    public Integer call() {
        Path input = configPath;
        if (input == null || !threadCounts.contains(1) || threadCounts.stream().anyMatch(count -> count <= 0)) {
            System.err.println("Укажи --config и положительные числа потоков, включая 1 для сравнения");
            return 2;
        }

        ConfigOverrides json;
        try {
            json = new JsonConfigReader().read(input);
        } catch (IOException exception) {
            System.err.println("Не удалось прочитать конфиг " + input + ": " + exception.getMessage());
            return 2;
        }

        try {
            RunConfig config = new ConfigResolver().resolve(NO_CLI_OVERRIDES, json);
            writeReport(input, json, config);
            System.out.println("Отчёт сохранён: " + reportPath.toAbsolutePath());
            return 0;
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            return 2;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Benchmark прерван");
            return 1;
        } catch (ExecutionException exception) {
            System.err.println("Ошибка задачи рендера: " + exception.getCause());
            return 1;
        } catch (IOException exception) {
            System.err.println("Не удалось сохранить результат benchmark: " + exception.getMessage());
            return 1;
        }
    }

    private void writeReport(Path input, ConfigOverrides json, RunConfig config)
            throws InterruptedException, ExecutionException, IOException {
        Render renderer = new Render();
        Measurement baseline = measure(renderer, config, 1);
        Path previewPath = reportPath.resolveSibling(reportPath.getFileName() + ".png");
        RenderConfig settings = config.renderConfig();
        StringBuilder report = new StringBuilder("""
                # MoodCover benchmark

                - Конфиг: `%s`
                - Размер: %d × %d
                - Итерации: %d
                - Seed: %d
                - PNG: `%s`

                Параметры, прочитанные из JSON:

                ```text
                %s
                ```

                | Threads | Time ms | Speedup |
                | ---: | ---: | ---: |
                """.formatted(
                        input,
                        settings.width(),
                        settings.height(),
                        settings.iterationCount(),
                        config.seed(),
                        previewPath.toAbsolutePath(),
                        json));

        appendRow(report, 1, baseline.nanos(), baseline.nanos());
        for (int threads : threadCounts) {
            if (threads != 1) {
                Measurement measurement = measure(renderer, config, threads);
                appendRow(report, threads, measurement.nanos(), baseline.nanos());
            }
        }

        new PngWriter().write(baseline.image(), previewPath);
        Files.writeString(reportPath, report);
    }

    private static Measurement measure(Render renderer, RunConfig config, int threads)
            throws InterruptedException, ExecutionException {
        Random random = new Random(config.seed());
        long start = System.nanoTime();
        BufferedImage image = renderer.render(config.renderConfig(), random, threads);
        long nanos = Math.max(1L, System.nanoTime() - start);
        return new Measurement(image, nanos);
    }

    private static void appendRow(StringBuilder report, int threads, long nanos, long baselineNanos) {
        double millis = nanos / NANOS_PER_MILLISECOND;
        double speedup = (double) baselineNanos / nanos;
        report.append(String.format(Locale.ROOT, "| %d | %.3f | %.2f |%n", threads, millis, speedup));
    }

    private record Measurement(BufferedImage image, long nanos) {}
}
