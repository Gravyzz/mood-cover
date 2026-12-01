package academy.moodcover.config;

import academy.moodcover.render.RenderConfig;
import java.nio.file.Path;

public record RunConfig(RenderConfig renderConfig, long seed, Path output, int threads) {
    public RunConfig {
        if (threads <= 0) {
            throw new IllegalArgumentException("Количество потоков должно быть больше 0");
        }
        if (!output.toString().endsWith(".png")) {
            throw new IllegalArgumentException("Выходной файл должен иметь расширение .png");
        }
    }
}
