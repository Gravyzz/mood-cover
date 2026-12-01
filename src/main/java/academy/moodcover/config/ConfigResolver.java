package academy.moodcover.config;

import academy.moodcover.render.AffineTransformation;
import academy.moodcover.render.ColoredAffineTransformation;
import academy.moodcover.render.HorseshoeTransformation;
import academy.moodcover.render.NonlinearTransformation;
import academy.moodcover.render.NonlinearTransformationMixer;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.SinusoidalTransformation;
import academy.moodcover.render.SphericalTransformation;
import academy.moodcover.render.SwirlTransformation;
import academy.moodcover.render.WeightedTransformation;
import java.awt.Color;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class ConfigResolver {

    private <T> T choose(@Nullable T cliValue, @Nullable T jsonValue, T defaultValue) {
        if (cliValue != null) {
            return cliValue;
        }
        if (jsonValue != null) {
            return jsonValue;
        }
        return defaultValue;
    }

    private <T> T chooseWithPreset(
            @Nullable T cliValue, @Nullable T presetValue, @Nullable T jsonValue, T defaultValue) {
        if (cliValue != null) {
            return cliValue;
        }
        return choose(presetValue, jsonValue, defaultValue);
    }

    private RenderConfig resolveRenderConfig(
            ConfigOverrides cliOverrides, ConfigOverrides jsonOverrides, @Nullable MoodPreset selectedPreset) {
        int width = chooseWithPreset(
                cliOverrides.width(),
                selectedPreset == null ? null : selectedPreset.width(),
                jsonOverrides.width(),
                ConfigDefaults.PRESET.width());

        int height = chooseWithPreset(
                cliOverrides.height(),
                selectedPreset == null ? null : selectedPreset.height(),
                jsonOverrides.height(),
                ConfigDefaults.PRESET.height());

        int iterations = chooseWithPreset(
                cliOverrides.iterations(),
                selectedPreset == null ? null : selectedPreset.iterations(),
                jsonOverrides.iterations(),
                ConfigDefaults.PRESET.iterations());

        NonlinearTransformation nonlinear =
                resolveNonlinearTransformation(cliOverrides.functions(), jsonOverrides.functions(), selectedPreset);

        List<ColoredAffineTransformation> affineRules = resolveAffineRules(cliOverrides, jsonOverrides, selectedPreset);

        return new RenderConfig(width, height, iterations, affineRules, nonlinear);
    }

    private NonlinearTransformation resolveNonlinearTransformation(
            @Nullable List<FunctionSpec> cliFunctions,
            @Nullable List<FunctionSpec> jsonFunctions,
            @Nullable MoodPreset selectedPreset) {
        List<FunctionSpec> functions = chooseWithPreset(
                cliFunctions,
                selectedPreset == null ? null : selectedPreset.functions(),
                jsonFunctions,
                ConfigDefaults.PRESET.functions());

        return createMixer(functions);
    }

    private List<ColoredAffineTransformation> resolveAffineRules(
            ConfigOverrides cliOverrides, ConfigOverrides jsonOverrides, @Nullable MoodPreset selectedPreset) {
        @Nullable List<AffineSpec> affineSpecs = cliOverrides.affineParams();
        if (affineSpecs == null) {
            affineSpecs = jsonOverrides.affineParams();
        }

        String paletteName = chooseWithPreset(
                cliOverrides.palette(),
                selectedPreset == null ? null : selectedPreset.palette().name(),
                jsonOverrides.palette(),
                ConfigDefaults.PRESET.palette().name());
        List<Color> paletteColors = Palette.fromName(paletteName).colors();

        List<AffineTransformation> transformations = collectAffineTransformations(affineSpecs);

        return buildColoredAffineRules(transformations, paletteColors);
    }

    private List<AffineTransformation> collectAffineTransformations(@Nullable List<AffineSpec> affineSpecs) {
        if (affineSpecs == null) {
            return ConfigDefaults.AFFINE_TRANSFORMATIONS;
        }

        List<AffineTransformation> transformations = new ArrayList<>();
        for (AffineSpec spec : affineSpecs) {
            if (spec == null) {
                throw new IllegalArgumentException("Ожидалось описание аффинного правила");
            }
            transformations.add(createAffineTransformation(spec));
        }

        return transformations;
    }

    private List<ColoredAffineTransformation> buildColoredAffineRules(
            List<AffineTransformation> transformations, List<Color> paletteColors) {
        List<ColoredAffineTransformation> result = new ArrayList<>();

        for (int i = 0; i < transformations.size(); i++) {
            Color color = paletteColors.get(i % paletteColors.size());
            result.add(new ColoredAffineTransformation(transformations.get(i), color));
        }

        return result;
    }

    private NonlinearTransformation createMixer(List<FunctionSpec> functions) {
        List<WeightedTransformation> weightedTransformationList = new ArrayList<>();
        for (FunctionSpec function : functions) {
            if (function == null) {
                throw new IllegalArgumentException("Ожидалось описание функции");
            }
            String name = function.name();
            Double weight = function.weight();
            if (name == null || weight == null) {
                throw new IllegalArgumentException("Вес и имя должны существовать");
            }
            weightedTransformationList.add(new WeightedTransformation(createTransformation(name), weight));
        }
        return new NonlinearTransformationMixer(weightedTransformationList);
    }

    private NonlinearTransformation createTransformation(String name) {
        return switch (name) {
            case "swirl" -> new SwirlTransformation();
            case "horseshoe" -> new HorseshoeTransformation();
            case "spherical" -> new SphericalTransformation();
            case "sinusoidal" -> new SinusoidalTransformation();
            default -> throw new IllegalArgumentException("Неизвестное преобразование: " + name);
        };
    }

    private AffineTransformation createAffineTransformation(AffineSpec spec) {
        double a = requireCoefficient(spec.a(), "a");
        double b = requireCoefficient(spec.b(), "b");
        double c = requireCoefficient(spec.c(), "c");
        double d = requireCoefficient(spec.d(), "d");
        double e = requireCoefficient(spec.e(), "e");
        double f = requireCoefficient(spec.f(), "f");
        return new AffineTransformation(a, b, c, d, e, f);
    }

    private double requireCoefficient(@Nullable Double value, String name) {
        if (value == null || !Double.isFinite(value)) {
            throw new IllegalArgumentException("Коэффициент " + name + " должен быть задан и быть конечным числом");
        }
        return value;
    }

    public RunConfig resolve(ConfigOverrides cliOverrides, ConfigOverrides jsonOverrides) {
        @Nullable String presetName = cliOverrides.preset();
        if (presetName == null) {
            presetName = jsonOverrides.preset();
        }

        @Nullable MoodPreset selectedPreset = presetName == null ? null : MoodPreset.fromName(presetName);

        RenderConfig renderConfig = resolveRenderConfig(cliOverrides, jsonOverrides, selectedPreset);

        int threads = choose(cliOverrides.threads(), jsonOverrides.threads(), ConfigDefaults.THREADS);
        long seed = choose(cliOverrides.seed(), jsonOverrides.seed(), ConfigDefaults.SEED);
        String output = choose(cliOverrides.output(), jsonOverrides.output(), ConfigDefaults.OUTPUT.toString());

        return new RunConfig(renderConfig, seed, Path.of(output), threads);
    }
}
