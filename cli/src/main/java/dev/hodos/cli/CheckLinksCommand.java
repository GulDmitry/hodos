package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.check.LinksGate;
import dev.hodos.core.model.Finding;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "links",
    description = "Every relative link and anchor resolves.",
    mixinStandardHelpOptions = true)
final class CheckLinksCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    List<Finding> findings =
        new LinksGate().findings(new DirectoryTree(root, new MarkdownReader()));
    findings.forEach(finding ->
        spec.commandLine()
            .getOut()
            .printf(
                "%s:%d: %s [%s]%n",
                finding.path(), finding.line(), finding.message(), finding.gate()));
    return findings.isEmpty() ? 0 : 1;
  }
}
