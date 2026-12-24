package dev.hodos.rules;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.nav.Case;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class StandFiles {

  static final String OWN = "hodos";

  private static final Pattern ROW = Pattern.compile("^\\| (.+?) \\| \\[");
  private static final Pattern CORPUS =
      Pattern.compile("^([\\w-]+): \\{(?:commit: (\\w+))?\\}$", Pattern.MULTILINE);
  private static final Pattern CASE_ROW =
      Pattern.compile("^row: '((?:[^']|'')*)'$", Pattern.MULTILINE);
  private static final String READ_FIRST = "## Read before you plan or change";

  private final Path root = Path.of(System.getProperty("hodos.root"));

  Path cases() {
    return root.resolve("stand/cases");
  }

  List<Case> read() {
    return new CaseReader().read(cases());
  }

  Map<String, Optional<String>> commits() {
    return CORPUS
        .matcher(text(root.resolve("stand/corpora.yml")))
        .results()
        .collect(
            Collectors.toMap(
                corpus -> corpus.group(1),
                corpus -> Optional.ofNullable(corpus.group(2)),
                (one, _) -> one,
                TreeMap::new));
  }

  Set<String> ids(String corpus) {
    return OWN.equals(corpus)
        ? new DirectoryTree(root, new Profiles().reader("openspec", root))
            .graph().nodes().stream()
                .filter(node -> node.kind() == NodeKind.REQUIREMENT)
                .filter(node -> node.span().file().startsWith("openspec/specs/"))
                .map(Node::id)
                .map(CanonicalId::value)
                .collect(Collectors.toSet())
        : Set.copyOf(text(root.resolve("stand/corpora/" + corpus + ".ids")).lines().toList());
  }

  List<String> readFirstRows() {
    String agents = text(root.resolve("AGENTS.md"));
    String table = agents.substring(agents.indexOf(READ_FIRST));
    return table
        .substring(0, table.indexOf("\n## ", READ_FIRST.length()))
        .lines()
        .map(ROW::matcher)
        .filter(Matcher::find)
        .map(row -> row.group(1))
        .toList();
  }

  List<String> caseRows() {
    Path folder = cases();
    try (Stream<Path> files = Files.walk(folder)) {
      return files
          .filter(file -> file.toString().endsWith(".yml"))
          .flatMap(file -> CASE_ROW.matcher(text(file)).results())
          .map(row -> row.group(1).replace("''", "'"))
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the cases under " + folder, e);
    }
  }

  static String words(String text) {
    return "-" + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-") + "-";
  }

  private static String text(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
