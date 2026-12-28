package dev.hodos.cli;

import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.index.SummariesFile;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.index.Summary;
import dev.hodos.core.index.SummaryWriter;
import dev.hodos.core.port.Model;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class IndexWrite {

  private final CommandSpec spec;
  private final Path root;

  IndexWrite(CommandSpec spec, Path root) {
    this.spec = spec;
    this.root = root;
  }

  int run(Indexing.Indexed indexed) {
    Configuration configuration = indexed.configuration();
    Model model = model(configuration);
    SummariesFile file =
        new SummariesFile(
            root, HodosCommand.locationsOf(spec).summaries(configuration.reach().summaries()));
    SummaryWriter.Written written =
        new SummaryWriter(
                model,
                new Summary(configuration.caps().summaryChars()),
                new SummaryWriter.Asking(
                    configuration.nav().model().orElseThrow().name(),
                    Duration.ofSeconds(configuration.nav().limits().seconds())))
            .write(indexed.index(), indexed.tree(), file.read());
    file.write(written.entries());
    spec.commandLine()
        .getOut()
        .printf(
            "%d model calls, %d requirements kept in %s\n",
            written.calls(), written.entries().size(), configuration.reach().summaries());
    written.failure().ifPresent(failure -> spec.commandLine().getErr().printf("%s\n", failure));
    return written.failure().isPresent() ? 1 : 0;
  }

  private Model model(Configuration configuration) {
    Optional<Model> configured;
    try {
      configured =
          new ModelDrivers(System.getenv(), new JdkHttp(), HodosCommand.clockOf(spec))
              .model(configuration.nav());
    } catch (ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return configured.orElseThrow(() ->
        new ParameterException(
            spec.commandLine(),
            "`index --write` needs a model, and hodos.yml names none under the key `model`"));
  }
}
