package dev.hodos.core.org.render;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** One line a store: the page every question about the organization starts from. */
final class TopIndex {

  static final String PATH = "README.md";
  static final String STORE_PAGE = "README.md";

  private TopIndex() {}

  static String render(List<StorePlan> stores) {
    return "# Organization specification\n\nOne store a bounded context or system, each with its own"
        + " index.\n\n"
        + stores.stream().map(TopIndex::line).collect(Collectors.joining());
  }

  static Optional<String> over(List<StorePlan> stores, int fanOut) {
    return stores.size() > fanOut
        ? Optional.of(
            "the top index links "
                + stores.size()
                + " stores, past its fan-out budget of "
                + fanOut)
        : Optional.empty();
  }

  private static String line(StorePlan store) {
    return "- ["
        + store.folder()
        + "]("
        + store.folder()
        + "/"
        + STORE_PAGE
        + "): "
        + store.capabilities().size()
        + " capabilities, "
        + store.capabilities().stream().mapToInt(each -> each.facts().size()).sum()
        + " facts\n";
  }
}
