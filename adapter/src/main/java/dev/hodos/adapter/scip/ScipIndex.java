package dev.hodos.adapter.scip;

import com.google.protobuf.ByteString;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Span;
import dev.hodos.core.org.Ownership;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The references one repository makes to a symbol another defines, read from {@code index.scip}
 * files that a pipeline wrote; no indexer is run. Each pair of repositories gets one {@code
 * depends-on} edge, at the first reference in path and line order. A symbol two repositories define
 * joins nothing. An index written for another commit than the checkout is refused, naming both.
 */
public final class ScipIndex {

  public static final String ID = "scip";

  private static final int DEFINITION = 1;
  private static final String LOCAL = "local ";

  private ScipIndex() {}

  public static List<String> notices(List<Input> inputs) {
    return inputs.isEmpty()
        ? List.of("no SCIP index was read, so no reference between mounts was joined")
        : List.of();
  }

  public static Fragment references(List<Input> inputs) {
    List<Diagnostic> diagnostics = new ArrayList<>();
    Map<String, List<Occurrence>> read = new TreeMap<>();
    inputs.forEach(input -> read(input, read, diagnostics));
    if (!diagnostics.isEmpty()) {
      return new Fragment(List.of(), List.of(), diagnostics);
    }
    return new Fragment(List.of(), edges(read), List.of());
  }

  private static void read(
      Input input, Map<String, List<Occurrence>> read, List<Diagnostic> diagnostics) {
    Span whole = new Span(input.file(), 1, 1);
    if (!input.indexed().isEmpty()
        && !input.checkedOut().isEmpty()
        && !input.indexed().equals(input.checkedOut())) {
      diagnostics.add(
          new Diagnostic(
              "parse-error",
              "index of mount "
                  + input.mount()
                  + " was written for commit "
                  + input.indexed()
                  + " but the checkout is at "
                  + input.checkedOut(),
              List.of(whole)));
      return;
    }
    try {
      read.put(input.mount(), Wire.occurrences(input));
    } catch (IOException e) {
      diagnostics.add(
          new Diagnostic("parse-error", String.valueOf(e.getMessage()), List.of(whole)));
    }
  }

  private static void keepFirst(
      Map<List<String>, Occurrence> first, List<String> owners, String mount, Occurrence each) {
    if (owners.size() == 1 && !owners.getFirst().equals(mount)) {
      first.merge(
          List.of(mount, owners.getFirst()),
          each,
          (one, other) -> one.span().compareTo(other.span()) <= 0 ? one : other);
    }
  }

  private static List<Edge> edges(Map<String, List<Occurrence>> read) {
    Map<String, List<String>> definers = new HashMap<>();
    read.forEach((mount, occurrences) ->
        occurrences.stream()
            .filter(each -> (each.roles() & DEFINITION) != 0)
            .forEach(each ->
                definers.computeIfAbsent(each.symbol(), _ -> new ArrayList<>()).add(mount)));
    Map<List<String>, Occurrence> first =
        new TreeMap<>(
            Comparator.comparing((List<String> pair) -> pair.getFirst())
                .thenComparing(List::getLast));
    read.forEach((mount, occurrences) ->
        occurrences.stream()
            .filter(each -> (each.roles() & DEFINITION) == 0)
            .filter(each -> !each.symbol().isEmpty() && !each.symbol().startsWith(LOCAL))
            .forEach(each ->
                keepFirst(first, definers.getOrDefault(each.symbol(), List.of()), mount, each)));
    return first.entrySet().stream()
        .map(pair ->
            new Edge(
                Ownership.repositoryId(pair.getKey().getFirst()),
                EdgeKind.DEPENDS_ON,
                Ownership.repositoryId(pair.getKey().getLast()),
                pair.getValue().span(),
                pair.getValue().symbol(),
                pair.getValue().symbol()))
        .toList();
  }

  public record Input(
      String mount,
      String root,
      String file,
      ByteString index,
      String indexed,
      String checkedOut) {}

  record Occurrence(String symbol, int roles, Span span) {}
}
