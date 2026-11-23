package academy.moodcover.render;

import java.util.List;

public record RenderConfig(
        int width,
        int height,
        int iterationCount,
        List<ColoredAffineTransformation> affineTransformations,
        NonlinearTransformation nonlinearTransformation) {
    public RenderConfig {
        if (width <= 0) {
            throw new IllegalArgumentException("Ширина должна быть больше 0");
        }
        if (height <= 0) {
            throw new IllegalArgumentException("Высота должна быть больше 0");
        }
        if (iterationCount <= 0) {
            throw new IllegalArgumentException("Количество итераций должно быть больше 0");
        }
        if (affineTransformations == null || affineTransformations.isEmpty()) {
            throw new IllegalArgumentException("Список аффинных наборов должен быть непустой");
        }

        if (nonlinearTransformation == null) {
            throw new IllegalArgumentException("Нелинейное правило должно быть передано");
        }
        affineTransformations = List.copyOf(affineTransformations);
    }
}
