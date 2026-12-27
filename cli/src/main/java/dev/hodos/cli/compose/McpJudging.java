package dev.hodos.cli.compose;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Span;
import dev.hodos.core.page.Answer;
import dev.hodos.core.port.Judging;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

public final class McpJudging implements Judging {

  private final CommandSpec spec;
  private final Supplier<Path> folder;
  private final CacheOptions options;
  private final Hosting hosting;

  public McpJudging(
      CommandSpec spec, Hosting hosting, Supplier<Path> folder, CacheOptions options) {
    this.hosting = hosting;
    this.spec = spec;
    this.folder = folder;
    this.options = options;
  }

  @Override
  public Answer judged(String scope) {
    Path root = folder.get();
    CacheAssembly cache = CacheAssembly.of(root, options);
    try {
      GateRun run = GateRun.of(spec, hosting, root, Set.of(), cache);
      Optional<Predicate<Finding>> inside = inside(run, root, scope);
      return inside
          .map(within ->
              Answer.of(
                  run.reported(spec).stream()
                      .filter(within)
                      .map(finding -> finding.printed() + "\n")
                      .collect(Collectors.joining())))
          .orElseGet(
              () -> Answer.refused("`" + scope + "` is no file, folder or node id of the tree"));
    } catch (ParameterException e) {
      return Answer.refused(String.valueOf(e.getMessage()));
    } finally {
      cache.finish();
    }
  }

  private static Optional<Predicate<Finding>> inside(GateRun run, Path root, String scope) {
    String path = Path.of(scope).normalize().toString();
    if (Files.exists(root.resolve(path))) {
      return Optional.of(finding ->
          path.isEmpty() || finding.path().equals(path) || finding.path().startsWith(path + "/"));
    }
    return run.tree().graph().nodes().stream()
        .filter(node -> node.id().value().equals(scope))
        .findFirst()
        .map(node -> {
          Span span = node.span();
          return finding ->
              finding.path().equals(span.file())
                  && finding.line() >= span.firstLine()
                  && finding.line() <= span.lastLine();
        });
  }
}
