package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.config.ConfigOverrides;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.JsonConfigReader;
import academy.moodcover.config.Palette;
import academy.moodcover.config.RunConfig;
import academy.moodcover.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {

    private static final ConfigOverrides NO_OVERRIDES =
            new ConfigOverrides(null, null, null, null, null, null, null, null, null, null);

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option, @TempDir Path tempDir) {
        var result = CliRunner.run(tempDir, null, option, "0");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(tempDir.resolve("result.png")).doesNotExist();
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("config.json"), """
                {"functions": []}
                """);

        var result = CliRunner.run(tempDir, null, "--config", "config.json");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(result.stderr()).contains("Список должен быть не пуст");
        assertThat(tempDir.resolve("result.png")).doesNotExist();
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected(@TempDir Path tempDir) {
        var result = CliRunner.run(tempDir, null, "--functions", "spiral:1.0");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(result.stderr()).contains("Неизвестное преобразование", "spiral");
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected(@TempDir Path tempDir) {
        var result = CliRunner.run(tempDir, null, "--output", "cover.txt");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(result.stderr()).contains(".png");
        assertThat(tempDir.resolve("cover.txt")).doesNotExist();
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("config.json"), """
                {"width": 120, "height": 80, "iterations": 200, "output": "cover.png"}
                """);

        var result = CliRunner.run(tempDir, null, "--config", "config.json");

        assertThat(result.exitCode()).as("%s", result).isZero();
        Path output = tempDir.resolve("cover.png");
        assertThat(output).isRegularFile();
        var image = ImageIO.read(output.toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(120);
        assertThat(image.getHeight()).isEqualTo(80);
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("broken.json"), "{\"width\": }");

        var result = CliRunner.run(tempDir, null, "--config", "broken.json");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(result.stderr()).contains("Не удалось прочитать конфиг", "broken.json");
        assertThat(tempDir.resolve("result.png")).doesNotExist();
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps(@TempDir Path tempDir) throws IOException {
        Path path = Files.writeString(tempDir.resolve("config.json"), """
                {"iterations": 1500}
                """);
        ConfigOverrides jsonOverrides = new JsonConfigReader().read(path);

        RunConfig config = new ConfigResolver().resolve(NO_OVERRIDES, jsonOverrides);

        assertThat(config.renderConfig().width()).isEqualTo(1920);
        assertThat(config.renderConfig().height()).isEqualTo(1080);
        assertThat(config.renderConfig().iterationCount()).isEqualTo(1500);
        assertThat(config.renderConfig().affineTransformations().getFirst().color())
                .isEqualTo(Palette.WARM.colors().getFirst());
        assertThat(config.threads()).isEqualTo(1);
        assertThat(config.seed()).isEqualTo(5L);
        assertThat(config.output()).isEqualTo(Path.of("result.png"));

        RunConfig defaults = new ConfigResolver().resolve(NO_OVERRIDES, NO_OVERRIDES);
        assertThat(defaults.renderConfig().iterationCount()).isEqualTo(2500);
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson(@TempDir Path tempDir) throws IOException {
        Path path = Files.writeString(tempDir.resolve("config.json"), """
                {"threads": 2}
                """);
        ConfigOverrides jsonOverrides = new JsonConfigReader().read(path);
        ConfigOverrides cliOverrides = new ConfigOverrides(null, null, null, 4, null, null, null, null, null, null);

        RunConfig config = new ConfigResolver().resolve(cliOverrides, jsonOverrides);

        assertThat(config.threads()).isEqualTo(4);
    }

    @Test
    @DisplayName("Пресет заполняет поля, пропущенные в CLI и JSON")
    void presetFillsFieldsMissingFromCliAndJson(@TempDir Path tempDir) throws IOException {
        Path path = Files.writeString(tempDir.resolve("config.json"), """
                {"preset": "focus", "width": 200, "height": 100, "palette": "cold", "seed": 17}
                """);
        ConfigOverrides jsonOverrides = new JsonConfigReader().read(path);
        ConfigOverrides cliOverrides =
                new ConfigOverrides(320, null, null, null, null, null, null, null, null, "energy");

        RunConfig config = new ConfigResolver().resolve(cliOverrides, jsonOverrides);

        assertThat(config.renderConfig().width()).isEqualTo(320);
        assertThat(config.renderConfig().height()).isEqualTo(100);
        assertThat(config.renderConfig().iterationCount()).isEqualTo(5000);
        assertThat(config.renderConfig().affineTransformations().getFirst().color())
                .isEqualTo(Palette.COLD.colors().getFirst());
        assertThat(config.seed()).isEqualTo(17L);
    }

    @Test
    @DisplayName("Явные размеры из JSON переопределяют размеры пресета из того же файла")
    void jsonDimensionsOverridePresetFromSameFile(@TempDir Path tempDir) throws IOException {
        Path path = Files.writeString(tempDir.resolve("config.json"), """
                {"preset": "energy", "width": 640, "height": 480}
                """);
        ConfigOverrides jsonOverrides = new JsonConfigReader().read(path);

        RunConfig config = new ConfigResolver().resolve(NO_OVERRIDES, jsonOverrides);

        assertThat(config.renderConfig().width()).isEqualTo(640);
        assertThat(config.renderConfig().height()).isEqualTo(480);
        assertThat(config.renderConfig().iterationCount()).isEqualTo(5000);
    }
}
