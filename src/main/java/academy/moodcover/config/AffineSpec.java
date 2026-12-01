package academy.moodcover.config;

import org.jspecify.annotations.Nullable;

public record AffineSpec(
        @Nullable Double a,
        @Nullable Double b,
        @Nullable Double c,
        @Nullable Double d,
        @Nullable Double e,
        @Nullable Double f) {}
