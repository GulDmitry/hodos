package dev.hodos.core.index;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.UnknownKindException;
import dev.hodos.core.nav.ModelException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public final class Verbs {

  private final Index index;
  private final Reading reading;
  private final Caps caps;

  public Verbs(Index index, Reading reading, Caps caps) {
    this.index = index;
    this.reading = reading;
    this.caps = caps;
  }

  public Answer answer(Verb verb, List<String> given, Optional<String> continued) {
    String label = verb.label();
    if (continued.isEmpty() && given.getFirst().isEmpty()) {
      return Answer.refused(
          "`" + label + "` needs its `" + verb.parameters().getFirst() + "` or a continuation id");
    }
    String hash = index.meta().hash();
    Optional<Continuation> decoded = continued.flatMap(Continuation::of);
    if (continued.isPresent() && decoded.isEmpty()) {
      return Answer.refused("`" + continued.get() + "` is no continuation id");
    }
    Continuation asked = decoded.orElseGet(() -> new Continuation(label, given, 0, hash));
    Optional<String> refused = asked.refused(label, verb.parameters().size(), hash);
    if (refused.isPresent()) {
      return Answer.refused(refused.get());
    }
    Answer whole = whole(verb, asked.arguments());
    return whole.refusal().isPresent()
        ? whole
        : Answer.of(new Capped(cap(verb)).part(whole.text(), asked));
  }

  private Answer searched(String query, Optional<NodeKind> kind) {
    try {
      return Answer.of(new Search(index, reading.dense()).answer(query, kind));
    } catch (ModelException e) {
      return Answer.refused(
          Objects.requireNonNullElse(e.getMessage(), "the embedding model failed"));
    }
  }

  private Answer whole(Verb verb, List<String> arguments) {
    String first = arguments.getFirst();
    Lookup lookup = new Lookup(index);
    return switch (verb) {
      case ROUTE -> Answer.of(new Routes(index, caps.routeCapabilities()).answer(first));
      case SEARCH -> kind(arguments.get(1), "kind", NodeKind::named, kind -> searched(first, kind));
      case OPEN ->
          lookup
              .node(first)
              .map(node -> Answer.of(new Open(reading.tree()).answer(node)))
              .orElseGet(() -> Answer.refused(lookup.unknown(first)));
      case NEIGHBOURS ->
          lookup.node(first).isEmpty()
              ? Answer.refused(lookup.unknown(first))
              : kind(
                  arguments.get(1),
                  "edge",
                  EdgeKind::named,
                  kind -> Answer.of(new Neighbours(index).answer(first, kind)));
    };
  }

  private int cap(Verb verb) {
    return switch (verb) {
      case ROUTE -> caps.routeTokens();
      case SEARCH -> caps.searchTokens();
      case OPEN -> caps.openTokens();
      case NEIGHBOURS -> caps.neighboursTokens();
    };
  }

  private static <K> Answer kind(
      String named, String source, Named<K> kinds, Function<Optional<K>, Answer> answer) {
    if (named.isEmpty()) {
      return answer.apply(Optional.empty());
    }
    try {
      return answer.apply(Optional.of(kinds.named(named, source)));
    } catch (UnknownKindException e) {
      return Answer.refused(Objects.requireNonNullElse(e.getMessage(), named));
    }
  }

  @FunctionalInterface
  private interface Named<K> {
    K named(String name, String source);
  }
}
