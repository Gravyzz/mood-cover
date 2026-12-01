package academy.moodcover.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;

public final class JsonConfigReader {
    public ConfigOverrides read(Path path) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        ConfigOverrides overrides = mapper.readValue(path.toFile(), ConfigOverrides.class);
        if (overrides == null) {
            throw new IOException("Ожидался JSON-объект с настройками");
        }
        return overrides;
    }
}
