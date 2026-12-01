package academy.moodcover.cli;

import academy.moodcover.config.AffineSpec;
import java.util.ArrayList;
import java.util.List;

public final class AffineOptionParser {
    private static final int COEFFICIENT_COUNT = 6;

    public List<AffineSpec> parse(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        List<AffineSpec> affineSpecs = new ArrayList<>();
        String[] listText = text.split(";", -1);
        for (String entry : listText) {
            String[] coefficientsString = entry.split(",", -1);
            if (coefficientsString.length != COEFFICIENT_COUNT) {
                throw new IllegalArgumentException("Ожидалось шесть коэффициентов a, b, c, d, e, f");
            }
            double[] coefficients = new double[COEFFICIENT_COUNT];
            for (int i = 0; i < coefficientsString.length; i++) {
                String coefficientText = coefficientsString[i].strip();
                try {
                    coefficients[i] = Double.parseDouble(coefficientText);
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Недопустимый формат числа: " + coefficientText, exception);
                }
            }
            // Порядок коэффициентов a, b, c, d, e, f задан форматом параметра.
            @SuppressWarnings("checkstyle:MagicNumber")
            AffineSpec spec = new AffineSpec(
                    coefficients[0],
                    coefficients[1],
                    coefficients[2],
                    coefficients[3],
                    coefficients[4],
                    coefficients[5]);
            affineSpecs.add(spec);
        }
        return affineSpecs;
    }
}
