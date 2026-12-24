package dev.hodos.check;

import java.util.Optional;
import java.util.regex.Pattern;

final class StatedNullability {

  private static final Pattern OPTIONAL =
      Pattern.compile("\\b(may be (empty|null)|optional)\\b", Pattern.CASE_INSENSITIVE);
  private static final Pattern REQUIRED =
      Pattern.compile(
          "\\b((shall|must) not be (empty|null)|never (empty|null)|required|mandatory)\\b",
          Pattern.CASE_INSENSITIVE);

  private StatedNullability() {}

  static Optional<Boolean> of(String line) {
    boolean optional = OPTIONAL.matcher(line).find();
    boolean required = REQUIRED.matcher(line).find();
    return optional == required ? Optional.empty() : Optional.of(optional);
  }
}
