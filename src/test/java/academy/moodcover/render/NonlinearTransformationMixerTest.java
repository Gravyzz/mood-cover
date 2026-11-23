package academy.moodcover.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class NonlinearTransformationMixerTest {

    @Test
    @DisplayName("Результаты преобразований смешиваются с учётом их весов")
    void combinesTransformationsUsingTheirWeights() {
        Point point = new Point(3, 4);
        List<WeightedTransformation> weightedTransformations = List.of(
                new WeightedTransformation(new SphericalTransformation(), 3.0),
                new WeightedTransformation(new HorseshoeTransformation(), 1.0));
        NonlinearTransformationMixer mixer = new NonlinearTransformationMixer(weightedTransformations);
        Point transformationPoint = mixer.apply(point);
        assertThat(transformationPoint.x()).isCloseTo(-0.26, within(1e-9));
        assertThat(transformationPoint.y()).isCloseTo(1.32, within(1e-9));
    }
}
