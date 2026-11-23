package academy.moodcover.render;

import java.util.List;

public class NonlinearTransformationMixer implements NonlinearTransformation {

    private final List<WeightedTransformation> weightedTransformations;

    public NonlinearTransformationMixer(List<WeightedTransformation> weightedTransformations) {
        if (weightedTransformations == null || weightedTransformations.isEmpty()) {
            throw new IllegalArgumentException("Список должен быть не пуст");
        }
        this.weightedTransformations = List.copyOf(weightedTransformations);
    }

    @Override
    public Point apply(Point point) {
        double sumX = 0.0;
        double sumY = 0.0;
        double totalWeight = 0.0;
        for (WeightedTransformation entry : weightedTransformations) {
            totalWeight += entry.weight();
            Point transformedPoint = entry.transformation().apply(point);
            sumX += transformedPoint.x() * entry.weight();
            sumY += transformedPoint.y() * entry.weight();
        }
        return new Point(sumX / totalWeight, sumY / totalWeight);
    }
}
