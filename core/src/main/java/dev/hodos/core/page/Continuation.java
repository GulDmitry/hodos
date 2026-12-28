package dev.hodos.core.page;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

public record Continuation(
    String verb, List<String> arguments, String line, int place, String index) {

  private static final String SEPARATOR = "\u0000";
  private static final int FIXED = 4;

  public Continuation {
    arguments = List.copyOf(arguments);
  }

  /** A place in the first line of an answer: place 0 is its start. */
  public Continuation(String verb, List<String> arguments, int place, String index) {
    this(verb, arguments, "", place, index);
  }

  public Continuation at(String after, int next) {
    return new Continuation(verb, arguments, after, next, index);
  }

  public Optional<String> refused(String label, boolean takesArguments, String now) {
    if (!verb.equals(label) || !takesArguments) {
      return Optional.of("continuation id belongs to `" + verb + "`, not to `" + label + "`");
    }
    return index.equals(now)
        ? Optional.empty()
        : Optional.of(
            "the index changed since this continuation id was given; ask again without it");
  }

  public String id() {
    List<String> parts = new ArrayList<>();
    parts.add(verb);
    parts.add(index);
    parts.add(line);
    parts.add(Integer.toString(place));
    parts.addAll(arguments);
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(String.join(SEPARATOR, parts).getBytes(StandardCharsets.UTF_8));
  }

  public static Optional<Continuation> of(String id) {
    try {
      List<String> parts =
          Arrays.asList(
              new String(Base64.getUrlDecoder().decode(id), StandardCharsets.UTF_8)
                  .split(SEPARATOR, -1));
      int place = parts.size() < FIXED ? -1 : Integer.parseInt(parts.get(3));
      return place < 0
          ? Optional.empty()
          : Optional.of(
              new Continuation(
                  parts.get(0),
                  parts.subList(FIXED, parts.size()),
                  parts.get(2),
                  place,
                  parts.get(1)));
    } catch (IllegalArgumentException _) {
      return Optional.empty();
    }
  }
}
