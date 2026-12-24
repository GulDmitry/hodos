package dev.hodos.core.index;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

public record Continuation(String verb, List<String> arguments, int offset, String index) {

  private static final String SEPARATOR = "\u0000";

  public Continuation {
    arguments = List.copyOf(arguments);
  }

  public Continuation at(int next) {
    return new Continuation(verb, arguments, next, index);
  }

  public Optional<String> refused(Verb asked, String now) {
    if (!verb.equals(asked.label()) || !asked.takes(arguments.size())) {
      return Optional.of(
          "continuation id belongs to `" + verb + "`, not to `" + asked.label() + "`");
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
    parts.add(Integer.toString(offset));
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
      return parts.size() < 3 || parts.get(2).startsWith("-")
          ? Optional.empty()
          : Optional.of(
              new Continuation(
                  parts.get(0),
                  parts.subList(3, parts.size()),
                  Integer.parseInt(parts.get(2)),
                  parts.get(1)));
    } catch (IllegalArgumentException _) {
      return Optional.empty();
    }
  }
}
