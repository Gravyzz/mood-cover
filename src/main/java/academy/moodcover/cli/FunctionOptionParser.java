package academy.moodcover.cli;

import academy.moodcover.config.FunctionSpec;
import java.util.ArrayList;
import java.util.List;

public final class FunctionOptionParser {
    public List<FunctionSpec> parse(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        List<FunctionSpec> functionSpecs = new ArrayList<>();
        String[] listText = text.split(",", -1);
        for (String entry : listText) {
            String[] parts = entry.split(":", -1);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new IllegalArgumentException("Ожидается пара имя:вес");
            }
            String name = parts[0].strip();
            String weightString = parts[1].strip();
            double weight;
            try {
                weight = Double.parseDouble(weightString);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Некорректный вес функции " + name + ": " + weightString, exception);
            }
            functionSpecs.add(new FunctionSpec(name, weight));
        }
        return functionSpecs;
    }
}
