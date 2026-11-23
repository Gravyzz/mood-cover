package academy.moodcover.output;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class PngWriter {
    public void write(BufferedImage image, Path output) throws IOException {
        if (!output.toString().endsWith(".png")) {
            throw new IllegalArgumentException("Формат файла должен быть .png");
        }
        boolean written = ImageIO.write(image, "png", output.toFile());
        if (!written) {
            throw new IOException("Не удалось найти средство записи PNG");
        }
    }
}
