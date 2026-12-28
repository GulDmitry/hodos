package dev.hodos.core.index;

import dev.hodos.core.page.Answer;
import dev.hodos.core.page.Capped;

public final class Steering {

  public Answer steered(Verb verb, Answer answer) {
    return steered(verb.label(), "Nothing matched. " + empty(verb), narrower(verb), answer);
  }

  public Answer steered(String call, String whenEmpty, String narrower, Answer answer) {
    if (answer.refusal().isPresent()) {
      return answer;
    }
    if (answer.text().isBlank()) {
      return Answer.of(whenEmpty + "\n");
    }
    return Capped.cut(answer.text())
        ? Answer.of(
            answer.text()
                + "Cut at the cap: call `"
                + call
                + "` with `continue` set to the id above for the rest, or "
                + narrower
                + ".\n")
        : answer;
  }

  private static String empty(Verb verb) {
    return switch (verb) {
      case INDEX -> "The tree holds no requirement: call `search` with the task's words.";
      case ROUTE -> "Call `search` with fewer words, or `index` for every requirement.";
      case SEARCH -> "Call `route` with the task in other words, or `index` for every requirement.";
      case OPEN, NEIGHBOURS -> "Call `open` on the id to read it.";
    };
  }

  private static String narrower(Verb verb) {
    return switch (verb) {
      case INDEX -> "`route` the task to its capabilities";
      case ROUTE -> "name a file path the task changes";
      case SEARCH -> "narrow it with `kind`";
      case OPEN -> "open fewer ids";
      case NEIGHBOURS -> "narrow it with `edge`";
    };
  }
}
