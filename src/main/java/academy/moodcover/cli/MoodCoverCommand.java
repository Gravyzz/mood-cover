package academy.moodcover.cli;

import academy.moodcover.config.AffineSpec;
import academy.moodcover.config.ConfigOverrides;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.FunctionSpec;
import academy.moodcover.config.JsonConfigReader;
import academy.moodcover.config.RunConfig;
import academy.moodcover.output.PngWriter;
import academy.moodcover.render.Render;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "mood-cover", mixinStandardHelpOptions = true)
public final class MoodCoverCommand implements Callable<Integer> {

    @Option(names = "--width", description = "Ширина изображения в пикселях")
    @Nullable
    private Integer width;

    @Option(names = "--height", description = "Высота изображения в пикселях")
    @Nullable
    private Integer height;

    @Option(names = "--config", description = "Путь к JSON-конфигу")
    @Nullable
    private Path configPath;

    @Option(names = "--iterations", description = "Количество итераций")
    @Nullable
    private Integer iterations;

    @Option(names = "--threads", description = "Количество потоков")
    @Nullable
    private Integer threads;

    @Option(names = "--seed", description = "seed")
    @Nullable
    private Long seed;

    @Option(names = "--output", description = "Путь сохранения файла")
    @Nullable
    private String output;

    @Option(names = "--functions", description = "Преобразования в формате имя:вес")
    @Nullable
    private String functions;

    @Option(names = "--affine-params", description = "Аффинные преобразования")
    @Nullable
    private String affineParams;

    @Option(names = "--palette", description = "Палитра изображения")
    @Nullable
    private String palette;

    @Option(names = "--preset", description = "Пресет настроения: chill, energy, focus или party")
    @Nullable
    private String preset;

    @Override
    public Integer call() {
        ConfigOverrides cliOverrides;
        ConfigOverrides jsonOverrides;
        if (configPath != null) {
            try {
                jsonOverrides = new JsonConfigReader().read(configPath);
            } catch (IOException exception) {
                System.err.println("Не удалось прочитать конфиг " + configPath + ": " + exception.getMessage());
                return 2;
            }
        } else {
            jsonOverrides = new ConfigOverrides(null, null, null, null, null, null, null, null, null, null);
        }

        try {
            @Nullable
            List<FunctionSpec> cliFunctions = functions == null ? null : new FunctionOptionParser().parse(functions);

            @Nullable
            List<AffineSpec> cliAffine = affineParams == null ? null : new AffineOptionParser().parse(affineParams);

            cliOverrides = new ConfigOverrides(
                    width, height, iterations, threads, seed, output, cliFunctions, cliAffine, palette, preset);

            RunConfig runConfig = new ConfigResolver().resolve(cliOverrides, jsonOverrides);
            BufferedImage image =
                    new Render().render(runConfig.renderConfig(), new Random(runConfig.seed()), runConfig.threads());
            new PngWriter().write(image, runConfig.output());
            System.out.println("PNG сохранён: " + runConfig.output().toAbsolutePath());
            return 0;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Рендер прерван");
            return 1;
        } catch (ExecutionException exception) {
            System.err.println("Ошибка задачи рендера: " + exception.getCause());
            return 1;
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            return 2;
        } catch (IOException exception) {
            System.err.println("Не удалось сохранить PNG " + exception.getMessage());
            return 1;
        }
    }
}
