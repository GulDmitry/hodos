package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "route",
    mixinStandardHelpOptions = true,
    footerHeading = "%nExample:%n",
    footer = "  hodos route \"fix the links of check/src/LinksGate.java\"")
final class RouteCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      arity = "0..1",
      paramLabel = "<task>",
      description = "Words or a changed file, never a folder.")
  private String task = "";

  @Mixin private final VerbOptions options = new VerbOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (task.isBlank()
        || Files.isDirectory(Path.of(task))
        || Files.isDirectory(options.root().resolve(task))) {
      throw new ParameterException(
          spec.commandLine(),
          "<task> takes words or a file path it changes, never a folder or nothing: `"
              + task
              + "`.\nExample:\n"
              + String.join("\n", spec.usageMessage().footer()));
    }
    options.answer(Verb.ROUTE, List.of(task));
    return 0;
  }
}
