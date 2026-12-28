package dev.hodos.nav.ablate;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

public final class RecommendationAblation {

  private static final String FLATTEN_INDEX = "flatten-index";

  private RecommendationAblation() {}

  public static boolean applies(String kind) {
    return FLATTEN_INDEX.equals(kind);
  }

  public static String refusal(String kind) {
    return "no ablation for recommendation kind `" + kind + "`; one of: " + FLATTEN_INDEX;
  }

  public static MutatedTree apply(SpecTree clean, Recommendation recommendation, Mutator mutator) {
    if (!applies(recommendation.kind())) {
      throw new CaseException(refusal(recommendation.kind()));
    }
    Rewrite rewrite = new Rewrite(clean, mutator);
    List<String> targets = recommendation.targets();
    String entry = targets.getFirst();
    Set<String> required = Set.copyOf(targets.subList(1, targets.size()));
    List<String> files =
        clean.graph().nodes().stream()
            .filter(node -> required.contains(node.id().value()))
            .map(node -> node.span().file())
            .distinct()
            .sorted()
            .toList();
    int written = (int) clean.text(entry).orElse("").lines().count();
    IntStream.range(0, files.size())
        .forEach(index -> {
          int line = written + index + 1;
          link(rewrite, mutator, new Span(entry, line, line), files.get(index));
        });
    return rewrite.tree();
  }

  private static void link(Rewrite rewrite, Mutator mutator, Span span, String file) {
    Path relative = Path.of(span.file()).resolveSibling("").relativize(Path.of(file));
    String reference = relative.toString().replace(relative.getFileSystem().getSeparator(), "/");
    String line = mutator.page(file, reference).lines().toList().getLast();
    rewrite.line(span.file(), span.firstLine(), _ -> Optional.of(line));
    rewrite.edge(
        List.of(),
        List.of(
            new Edge(
                new CanonicalId(span.file()),
                EdgeKind.LINKS,
                new CanonicalId(file),
                span,
                reference,
                file)));
    rewrite.injected();
  }
}
