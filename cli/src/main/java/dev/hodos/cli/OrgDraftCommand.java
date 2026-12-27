package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.adapter.openspec.OpenSpecFormat;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.DraftChecks;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.draft.DraftRequest;
import dev.hodos.core.org.draft.Drafts;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "draft",
    description =
        "Asks the model for requirements over the facts of one capability and writes those that"
            + " pass the gates, under the draft marker, beside its fact page.",
    mixinStandardHelpOptions = true)
final class OrgDraftCommand implements Callable<Integer> {

  private static final String FACTS = "facts.md";
  private static final int TOKEN_CAP = 6000;
  private static final Pattern ROW = Pattern.compile("^\\| `(#[^`]+)` \\|", Pattern.MULTILINE);

  @Parameters(index = "0", paramLabel = "<capability>", description = "The capability's name.")
  private String capability = "";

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
      final Model model =
          new ModelDrivers(System.getenv(), new JdkHttp(), HodosCommand.clockOf(spec))
              .model(configuration.nav())
              .orElseThrow(() ->
                  new ParameterException(
                      spec.commandLine(), "hodos.yml names no model under the key `model`"));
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
              .map(node -> node.span().file())
              .filter(file -> file.endsWith("/" + capability + "/" + FACTS))
              .toList();
      if (pages.size() != 1) {
        throw new ParameterException(
            spec.commandLine(),
            pages.isEmpty()
                ? "no fact page for the capability `" + capability + "`"
                : "the capability `" + capability + "` has fact pages " + pages + "; name one");
      }
      String page = pages.getFirst();
      Set<String> held = new HashSet<>();
      tree.graph().nodes().forEach(node -> held.add(node.id().value()));
      Matcher row = ROW.matcher(tree.text(page).orElse(""));
      while (row.find()) {
        if (!held.contains(row.group(1))) {
          throw new ParameterException(
              spec.commandLine(),
              "the fact page lists `"
                  + row.group(1)
                  + "`, which this tree no longer holds; run `hodos org generate`");
        }
      }
      String store = page.substring(0, page.lastIndexOf('/', page.length() - FACTS.length() - 2));
      Drafts.Result result =
          new Drafts(
                  model,
                  new DraftChecks(root, configuration, draftPage(page)),
                  new OpenSpecFormat())
              .draft(request(tree, page, store));
      result
          .refused()
          .forEach(refusal -> spec.commandLine().getErr().printf("%s\n", refusal.text()));
      if (!result.kept().isEmpty()) {
        Path target = root.resolve(draftPage(page));
        Files.writeString(
            target, result.page(capability, Files.exists(target) ? Files.readString(target) : ""));
      }
      spec.commandLine()
          .getOut()
          .printf("%d drafted, %d refused\n", result.kept().size(), result.refused().size());
      return 0;
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot draft under " + root, e);
    }
  }

  private static String draftPage(String factPage) {
    return factPage.substring(0, factPage.length() - FACTS.length()) + Drafts.PAGE;
  }

  private DraftRequest request(SpecTree tree, String page, String store) {
    List<Node> nodes = tree.graph().nodes();
    return new DraftRequest(
        capability,
        tree.text(page).orElse(""),
        names(nodes, NodeKind.CONTAINER, "description"),
        names(nodes, NodeKind.COPY_KEY, ""),
        names(nodes, NodeKind.TEST, ""),
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.TERM)
            .filter(node -> node.span().file().startsWith(store + "/"))
            .map(node -> node.id().value())
            .toList(),
        TOKEN_CAP,
        new OpenSpecFormat());
  }

  private static List<String> names(List<Node> nodes, NodeKind kind, String field) {
    return nodes.stream()
        .filter(node -> node.kind() == kind)
        .filter(node -> field.isEmpty() || !node.fields().getOrDefault(field, "").isBlank())
        .map(node ->
            field.isEmpty()
                ? node.id().value()
                : node.id().value() + ": " + node.fields().get(field))
        .toList();
  }
}
