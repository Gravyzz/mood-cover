package academy.moodcover.render;

public record WeightedTransformation(NonlinearTransformation transformation, double weight) {
    public WeightedTransformation {
        if (weight <= 0.0 || !Double.isFinite(weight)) {
            throw new IllegalArgumentException("Вес должен быть положительным и конечным числом");
        }
    }
}
