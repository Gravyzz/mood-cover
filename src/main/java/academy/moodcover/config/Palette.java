package academy.moodcover.config;

import java.awt.Color;
import java.util.List;
import java.util.Locale;

public enum Palette {
    WARM(List.of(new Color(242, 92, 84), new Color(255, 153, 51), new Color(255, 211, 107))),
    COLD(List.of(new Color(64, 123, 255), new Color(74, 199, 230), new Color(170, 227, 255))),
    NEON(List.of(new Color(255, 48, 180), new Color(57, 255, 20), new Color(116, 71, 255))),
    PASTEL(List.of(new Color(255, 179, 193), new Color(192, 170, 245), new Color(169, 226, 208))),
    MONO(List.of(new Color(105, 105, 105), new Color(175, 175, 175), new Color(235, 235, 235)));

    // Конструктор сохраняет неизменяемую копию списка через List.copyOf.
    @SuppressWarnings("ImmutableEnumChecker")
    private final List<Color> colors;

    Palette(List<Color> colors) {
        this.colors = List.copyOf(colors);
    }

    public List<Color> colors() {
        return colors;
    }

    public static Palette fromName(String name) {
        String nameUp = name.toUpperCase(Locale.ROOT);
        try {
            return Palette.valueOf(nameUp);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Неизвестная палитра: " + name);
        }
    }
}
