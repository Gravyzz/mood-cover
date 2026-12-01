package academy.moodcover.config;

import academy.moodcover.render.AffineTransformation;
import java.nio.file.Path;
import java.util.List;

/** Базовые настройки запуска MoodCover. */
final class ConfigDefaults {
    static final MoodPreset PRESET = MoodPreset.CHILL;
    static final long SEED = 5L;
    static final int THREADS = 1;
    static final Path OUTPUT = Path.of("result.png");
    static final List<AffineTransformation> AFFINE_TRANSFORMATIONS = List.of(
            new AffineTransformation(1.0, 1.0, 0.0, 0.3, 0.5, 0.0),
            new AffineTransformation(-0.4, 0.3, 0.2, 0.3, 0.4, -0.1),
            new AffineTransformation(0.3, -0.5, -0.2, 0.5, 0.3, 0.1));

    private ConfigDefaults() {}
}
