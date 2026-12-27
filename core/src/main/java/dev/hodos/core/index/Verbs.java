package dev.hodos.core.index;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.UnknownKindException;
import dev.hodos.core.page.Answer;
import dev.hodos.core.page.Capped;
import dev.hodos.core.page.Continuation;
import dev.hodos.core.port.ModelException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Verbs {

  private final IndexReads index;
  private final Reading reading;
  private final Caps caps;

  public Verbs(IndexReads index, Reading reading, Caps caps) {
    this.index = index;
    this.reading = reading;
    this.caps = caps;
  }

  public Answer answer(Verb verb, List<String> given, Optional<String> continued) {
    return answer(verb, given, continued, Optional.empty());
  }

  /** A page of {@code pageTokens} tokens, or of the verb's cap when none is given. */
  public Answer answer(
      Verb verb, List<String> given, Optional<String> continued, Optional<Integer> pageTokens) {
    String label = verb.label();
    if (continued.isEmpty()) {
      Optional<String> refused = unasked(verb, given);
      if (refused.isPresent()) {
        return Answer.refused(refused.get());
      }
    }
    String hash = index.stats().hash();
    Optional<Continuation> decoded = continued.flatMap(Continuation::of);
    if (continued.isPresent() && decoded.isEmpty()) {
      return Answer.refused("`" + continued.get() + "` is no continuation id");
    }
    Continuation asked = decoded.orElseGet(() -> new Continuation(label, given, 0, hash));
    Optional<String> refused = asked.refused(label, verb.takes(asked.arguments().size()), hash);
    if (refused.isPresent()) {
      return Answer.refused(refused.get());
    }
    Capped capped = new Capped(pageTokens.orElseGet(() -> cap(verb)));
    if (verb == Verb.INDEX) {
      return Answer.of(capped.part(new FlatIndex(caps.flatIndexTokens()).flat(index), asked));
    }
    if (verb == Verb.SEARCH) {
      return streamed(capped, asked);
    }
    Answer whole = whole(verb, asked.arguments());
    return whole.refusal().isPresent() ? whole : Answer.of(capped.part(whole.text(), asked));
  }

  private static Optional<String> unasked(Verb verb, List<String> given) {
    List<String> parameters = verb.parameters();
    if (!parameters.isEmpty() && (given.isEmpty() || given.getFirst().isEmpty())) {
      return Optional.of(
          "`" + verb.label() + "` needs its `" + parameters.getFirst() + "` or a continuation id");
    }
    if (verb.takes(given.size())) {
      return Optional.empty();
    }
    return Optional.of(
        parameters.isEmpty()
            ? "`" + verb.label() + "` takes no argument"
            : "`"
                + verb.label()
                + "` takes at most "
                + verb.most()
                + " of `"
                + parameters.getFirst()
                + "`, not "
                + given.size());
  }

  private Answer streamed(Capped capped, Continuation asked) {
    List<String> arguments = asked.arguments();
    return kind(
        arguments.get(1),
        "kind",
        NodeKind::named,
        kind -> searched(arguments.getFirst(), kind, capped, asked));
  }

  private Answer searched(
      String query, Optional<NodeKind> kind, Capped capped, Continuation asked) {
    try {
      return Answer.of(
          capped.part(new Search(index, reading.dense()).streamed(query, kind), asked));
    } catch (ModelException e) {
      return Answer.refused(
          Objects.requireNonNullElse(e.getMessage(), "the embedding model failed"));
    }
  }

  private Answer whole(Verb verb, List<String> arguments) {
    Lookup lookup = new Lookup(index);
    return switch (verb) {
      case INDEX -> throw new IllegalStateException("`index` is answered by its lines");
      case ROUTE ->
          Answer.of(
              new Routes(index, caps.routeCapabilities(), caps.routeRequirements())
                  .answer(arguments.getFirst()));
      case SEARCH -> throw new IllegalStateException("`search` is answered by its lines");
      case OPEN -> opened(lookup, arguments);
      case NEIGHBOURS ->
          lookup.node(arguments.getFirst()).isEmpty()
              ? Answer.refused(lookup.unknown(arguments.getFirst()))
              : kind(
                  arguments.get(1),
                  "edge",
                  EdgeKind::named,
                  kind -> Answer.of(new Neighbours(index).answer(arguments.getFirst(), kind)));
    };
  }

  private Answer opened(Lookup lookup, List<String> ids) {
    Optional<String> unknown = ids.stream().filter(id -> lookup.node(id).isEmpty()).findFirst();
    if (unknown.isPresent()) {
      return Answer.refused(lookup.unknown(unknown.get()));
    }
    Open open = new Open(reading.tree());
    return Answer.of(
        ids.stream()
            .map(id -> open.answer(lookup.node(id).orElseThrow()))
            .collect(Collectors.joining("\n")));
  }

  private int cap(Verb verb) {
    return switch (verb) {
      case INDEX -> caps.tokens().index();
      case ROUTE -> caps.tokens().route();
      case SEARCH -> caps.tokens().search();
      case OPEN -> caps.tokens().open();
      case NEIGHBOURS -> caps.tokens().neighbours();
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
