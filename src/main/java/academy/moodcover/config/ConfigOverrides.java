package academy.moodcover.config;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record ConfigOverrides(
        @Nullable Integer width,
        @Nullable Integer height,
        @Nullable Integer iterations,
        @Nullable Integer threads,
        @Nullable Long seed,
        @Nullable String output,
        @Nullable List<FunctionSpec> functions,
        @Nullable List<AffineSpec> affineParams,
        @Nullable String palette,
        @Nullable String preset) {}
