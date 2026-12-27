package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * Joins the containers of two mounts by what one sends and the other serves: a client's request
 * against an operation, a document's operation name against a schema field, a queue published
 * against a queue listened to. A repository reaches its container through {@code owns}. A request
 * that matches two operations joins nothing and gives one {@code ambiguous-call} diagnostic; a
 * repository owning two containers joins nothing and gives one {@code ambiguous-owner}.
 */
public final class Calls {

  public static final String AMBIGUOUS_CALL = "ambiguous-call";
  public static final String AMBIGUOUS_OWNER = "ambiguous-owner";

  private static final Pattern PARAMETER = Pattern.compile("\\{[^/}]*}|:[A-Za-z_]\\w*");
  private static final Pattern SPACES = Pattern.compile("\\s+");

  private final List<Edge> owns;
  private final List<Diagnostic> diagnostics = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();

  private Calls(List<Edge> owns) {
    this.owns = owns.stream().filter(edge -> edge.kind() == EdgeKind.OWNS).toList();
  }

  public static Fragment join(List<Edge> owns, List<Surface> surfaces) {
    return new Calls(owns).join(surfaces);
  }

  private Fragment join(List<Surface> surfaces) {
    Map<CanonicalId, CanonicalId> containers = new TreeMap<>();
    surfaces.forEach(
        surface -> owner(surface).ifPresent(owner -> containers.put(surface.repository(), owner)));
    surfaces.forEach(surface -> requests(surface, surfaces, containers));
    surfaces.forEach(surface -> queues(surface, surfaces, containers));
    return new Fragment(List.of(), edges, diagnostics);
  }

  private Optional<CanonicalId> owner(Surface surface) {
    List<CanonicalId> held =
        owns.stream()
            .filter(edge -> edge.from().equals(surface.repository()))
            .map(Edge::to)
            .toList();
    return switch (held.size()) {
      case 0 -> Optional.empty();
      case 1 -> Optional.of(held.getFirst());
      default -> {
        diagnostics.add(
            new Diagnostic(
                AMBIGUOUS_OWNER,
                surface.repository().value(),
                List.of(
                    owns.stream()
                        .filter(edge -> edge.from().equals(surface.repository()))
                        .findFirst()
                        .orElseThrow()
                        .span())));
        yield Optional.empty();
      }
    };
  }

  private void requests(
      Surface caller, List<Surface> surfaces, Map<CanonicalId, CanonicalId> containers) {
    for (Call request : caller.requests()) {
      List<Map.Entry<Surface, String>> matching =
          surfaces.stream()
              .filter(other -> !other.repository().equals(caller.repository()))
              .flatMap(other -> other.serves().stream().map(served -> Map.entry(other, served)))
              .filter(served -> matches(request.text(), served.getValue()))
              .toList();
      List<Map.Entry<Surface, String>> chosen = exact(request.text(), matching);
      switch (chosen.size()) {
        case 0 -> {}
        case 1 ->
            edge(
                containers.get(caller.repository()),
                EdgeKind.DEPENDS_ON,
                containers.get(chosen.getFirst().getKey().repository()),
                request);
        default ->
            diagnostics.add(
                new Diagnostic(AMBIGUOUS_CALL, request.text(), List.of(request.span())));
      }
    }
  }

  private void queues(
      Surface publisher, List<Surface> surfaces, Map<CanonicalId, CanonicalId> containers) {
    for (Call published : publisher.publishes()) {
      surfaces.stream()
          .filter(other -> !other.repository().equals(publisher.repository()))
          .filter(other -> other.listens().contains(published.text()))
          .forEach(listener ->
              edge(
                  containers.get(listener.repository()),
                  EdgeKind.CONSUMES,
                  containers.get(publisher.repository()),
                  published));
    }
  }

  private void edge(
      @Nullable CanonicalId from, EdgeKind kind, @Nullable CanonicalId to, Call call) {
    if (from != null && to != null && !from.equals(to)) {
      Edge joined = new Edge(from, kind, to, call.span(), call.text(), call.text());
      if (!edges.contains(joined)) {
        edges.add(joined);
      }
    }
  }

  private static List<Map.Entry<Surface, String>> exact(
      String request, List<Map.Entry<Surface, String>> matching) {
    String shape = shape(request);
    List<Map.Entry<Surface, String>> same =
        matching.stream().filter(served -> shape(served.getValue()).equals(shape)).toList();
    return same.isEmpty() ? matching : same;
  }

  private static boolean matches(String request, String operation) {
    String[] asked = shape(request).split("/", -1);
    String[] served = shape(operation).split("/", -1);
    if (asked.length != served.length) {
      return false;
    }
    for (int at = 0; at < asked.length; at++) {
      boolean wild = "{}".equals(asked[at]) || "{}".equals(served[at]);
      if (!wild && !asked[at].equals(served[at])) {
        return false;
      }
    }
    return true;
  }

  private static String shape(String operation) {
    String text = SPACES.matcher(operation.strip()).replaceAll(" ");
    int space = text.indexOf(' ');
    if (space < 0 || !text.substring(space + 1).startsWith("/")) {
      return text;
    }
    String path = text.substring(space + 1);
    int query = path.indexOf('?');
    String bare = query < 0 ? path : path.substring(0, query);
    return text.substring(0, space).toUpperCase(Locale.ROOT)
        + " "
        + untrailed(PARAMETER.matcher(bare).replaceAll("{}"));
  }

  private static String untrailed(String path) {
    return path.length() > 1 && path.endsWith("/")
        ? untrailed(path.substring(0, path.length() - 1))
        : path;
  }

  public record Call(String text, Span span) {}

  public record Surface(
      CanonicalId repository,
      Set<String> serves,
      List<Call> requests,
      List<Call> publishes,
      Set<String> listens) {

    public Surface {
      serves = new TreeSet<>(serves);
      requests = List.copyOf(requests);
      publishes = List.copyOf(publishes);
      listens = new TreeSet<>(listens);
    }
  }
}
