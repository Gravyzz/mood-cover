package academy.moodcover.config;

import java.util.List;
import java.util.Locale;

public enum MoodPreset {
    CHILL(
            1920,
            1080,
            2500,
            Palette.WARM,
            List.of(
                    new FunctionSpec("swirl", 1.0),
                    new FunctionSpec("horseshoe", 0.8),
                    new FunctionSpec("spherical", 0.6),
                    new FunctionSpec("sinusoidal", 0.4))),
    ENERGY(
            1600,
            900,
            5000,
            Palette.NEON,
            List.of(
                    new FunctionSpec("swirl", 1.5),
                    new FunctionSpec("horseshoe", 1.0),
                    new FunctionSpec("sinusoidal", 0.3))),
    FOCUS(
            1400,
            1000,
            3500,
            Palette.COLD,
            List.of(new FunctionSpec("sinusoidal", 1.2), new FunctionSpec("spherical", 0.4))),
    PARTY(
            1600,
            1600,
            8000,
            Palette.PASTEL,
            List.of(
                    new FunctionSpec("horseshoe", 1.4),
                    new FunctionSpec("swirl", 1.2),
                    new FunctionSpec("spherical", 0.7)));

    private final int width;
    private final int height;
    private final int iterations;
    private final Palette palette;
    // Конструктор сохраняет неизменяемую копию списка через List.copyOf.
    @SuppressWarnings("ImmutableEnumChecker")
    private final List<FunctionSpec> functions;

    MoodPreset(int width, int height, int iterations, Palette palette, List<FunctionSpec> functions) {
        this.width = width;
        this.height = height;
        this.iterations = iterations;
        this.palette = palette;
        this.functions = List.copyOf(functions);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int iterations() {
        return iterations;
    }

    public Palette palette() {
        return palette;
    }

    public List<FunctionSpec> functions() {
        return functions;
    }

    public static MoodPreset fromName(String name) {
        String nameUp = name.toUpperCase(Locale.ROOT);
        try {
            return MoodPreset.valueOf(nameUp);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Неизвестный пресет: " + name);
        }
    }
}
