package dev.hodos.cli;

import dev.hodos.adapter.profile.FixtureRun;
import dev.hodos.adapter.profile.Profiles;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "test",
    description = "Builds each fixture beside a profile and compares it with its expected graph.",
    mixinStandardHelpOptions = true)
final class ProfileTestCommand implements Callable<Integer> {

  @Parameters(index = "0", paramLabel = "<name>", description = "The profile to test.")
  private String name = "";

  @Parameters(
      index = "1",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree whose profiles/ folder is searched first; the working directory.")
  private Path root = Path.of(".");

  @Option(names = "--coverage", description = "Lists every rule no fixture fires.")
  private boolean coverage;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    FixtureRun run;
    try {
      run = new Profiles().test(name, root);
    } catch (IllegalArgumentException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    run.differences().forEach(spec.commandLine().getOut()::println);
    if (coverage) {
      run.unfired()
          .forEach(rule ->
              spec.commandLine().getOut().println("rule `" + rule + "` is fired by no fixture"));
    }
    return run.differences().isEmpty() ? 0 : 1;
  }
}
