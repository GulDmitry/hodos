package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.openspec.OpenSpecFormat;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.draft.Acceptance;
import dev.hodos.core.org.draft.Drafts;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "accept",
    description =
        "Accepts a drafted requirement: removes its draft marker and stamps the facts it"
            + " specifies.",
    mixinStandardHelpOptions = true)
final class OrgAcceptCommand implements Callable<Integer> {

  @Parameters(index = "0", paramLabel = "<requirement>", description = "The requirement's name.")
  private String requirement = "";

  @Option(
      names = "--tree",
      paramLabel = "<directory>",
      description = "The organization tree. Default `.`.")
  private Path root = Path.of(".");

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
      SpecTree tree =
          assembly.coded(
              root,
              configuration,
              files,
              assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
      List<String> pages =
          tree.graph().nodes().stream()
              .filter(node -> node.kind() == NodeKind.DOCUMENT)
              .map(Node::span)
              .map(span -> span.file())
              .filter(file -> file.endsWith("/" + Drafts.PAGE) || file.equals(Drafts.PAGE))
              .toList();
      for (String page : pages) {
        Optional<String> accepted =
            tree.text(page)
                .flatMap(text -> new Acceptance(new OpenSpecFormat()).accept(text, requirement));
        if (accepted.isPresent()) {
          Files.writeString(root.resolve(page), accepted.get());
          spec.commandLine().getOut().printf("accepted `%s` in %s\n", requirement, page);
          return 0;
        }
      }
      throw new ParameterException(
          spec.commandLine(),
          "no draft page holds a requirement `" + requirement + "` under the draft marker");
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot accept a draft under " + root, e);
    }
  }
}
