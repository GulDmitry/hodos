package dev.hodos.harness.budget;

import dev.hodos.harness.state.StateDir;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

// local/loop/budget.json, with the keys the installed script's file holds, so an open budget moves
// as a copy.
final class BudgetFile {

  private static final String NAME = "budget.json";

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final StateDir state;

  BudgetFile(StateDir state) {
    this.state = state;
  }

  Optional<OpenBudget> read() {
    return state.read(NAME).map(this::parse);
  }

  void write(OpenBudget budget) {
    ObjectNode tree = mapper.createObjectNode();
    if (budget.refused()) {
      tree.put("refused-mode", true);
    }
    put(tree, "baseline", budget.baseline());
    put(tree, "budget", budget.points());
    if (budget.until()) {
      tree.put("until", true);
    }
    if (budget.endsAt() != null) {
      tree.put("endsAt", budget.endsAt());
    }
    text(tree, "resetsAt", budget.resetsAt());
    text(tree, "since", budget.since());
    state.write(NAME, mapper.writeValueAsString(tree) + "\n");
  }

  private OpenBudget parse(String text) {
    JsonNode tree;
    try {
      tree = mapper.readTree(text);
    } catch (JacksonException _) {
      throw unreadable("it is not JSON");
    }
    if (!tree.path("baseline").isNumber() || !tree.path("budget").isNumber()) {
      throw unreadable("it lacks a numeric baseline and budget");
    }
    return new OpenBudget(
        JsonText.percent(tree.path("baseline")),
        JsonText.percent(tree.path("budget")),
        tree.path("until").asBoolean(false) || tree.has("floor"),
        JsonText.text(tree.path("endsAt")),
        JsonText.text(tree.path("resetsAt")),
        JsonText.text(tree.path("since")),
        tree.path("refused-mode").asBoolean(false));
  }

  private static void put(ObjectNode tree, String key, Percent number) {
    if (number.integral()) {
      tree.put(key, (long) number.value());
    } else {
      tree.put(key, number.value());
    }
  }

  private static void text(ObjectNode tree, String key, @Nullable String value) {
    if (value == null) {
      tree.putNull(key);
    } else {
      tree.put(key, value);
    }
  }

  private static Unreadable unreadable(String why) {
    return new Unreadable("hodos-loop --limits: unreadable budget state (" + why + ")");
  }
}
