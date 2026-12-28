package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Verb;
import dev.hodos.core.page.Answer;
import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface Asking {

  Answer answer(
      Verb verb, List<String> given, Optional<String> continued, Optional<Integer> pageTokens);
}
