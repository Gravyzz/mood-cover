package academy.moodcover;

import academy.moodcover.cli.BenchmarkCommand;
import academy.moodcover.cli.MoodCoverCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));
        int exitCode = new CommandLine(new MoodCoverCommand())
                .addSubcommand("benchmark", new BenchmarkCommand())
                .execute(args);
        System.exit(exitCode);
    }
}
