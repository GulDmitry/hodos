package dev.hodos.cli;

import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.profile.suggest.Counts;
import dev.hodos.adapter.profile.suggest.Draft;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "suggest",
    description =
        "Prints a draft profile counted from a tree's repeated structure; writes nothing.",
    mixinStandardHelpOptions = true)
final class ProfileSuggestCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to count; the working directory.")
  private Path root = Path.of(".");

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    spec.commandLine()
        .getOut()
        .print(new Draft().text(Counts.of(new TreeFiles(root).texts(List.of("**/*.md")))));
    spec.commandLine().getOut().flush();
    return 0;
  }
}
