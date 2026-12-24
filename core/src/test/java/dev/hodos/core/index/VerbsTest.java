package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VerbsTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "ROUTE | '' | `route` needs its `task` or a continuation id",
        "OPEN | adr#d9 | no node has the id `adr#d9`"
      })
  void questionOfOneArgumentTheIndexCannotAnswerIsRefusedNamingWhy(
      Verb verb, String first, String reason) {
    Verbs verbs =
        new TestIndexBuilder()
            .node("adr#d7", NodeKind.DECISION, "D7", "gates")
            .verbs(new Caps(200, 8000, 2000, 2000, 2000, 2000, 5, 10));

    Answer answer = verbs.answer(verb, List.of(first), Optional.empty());

    assertThat(answer).isEqualTo(new Answer("", Optional.of(reason)));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "NEIGHBOURS | adr#d9 | '' | no node has the id `adr#d9`",
        "SEARCH | gates | thing | kind `thing` is not one of the closed kinds, in `kind`",
        "NEIGHBOURS | adr#d7 | thing | kind `thing` is not one of the closed kinds, in `edge`"
      })
  void questionOfTwoArgumentsTheIndexCannotAnswerIsRefusedNamingWhy(
      Verb verb, String first, String second, String reason) {
    Verbs verbs =
        new TestIndexBuilder()
            .node("adr#d7", NodeKind.DECISION, "D7", "gates")
            .verbs(new Caps(200, 8000, 2000, 2000, 2000, 2000, 5, 10));

    Answer answer = verbs.answer(verb, List.of(first, second), Optional.empty());

    assertThat(answer).isEqualTo(new Answer("", Optional.of(reason)));
  }

  @Test
  void continuationIdOfAnotherVerbOrNoIdAtAllIsRefused() {
    TestIndexBuilder index = new TestIndexBuilder().node("adr#d7", NodeKind.DECISION, "D7", "");
    Verbs verbs = index.verbs(new Caps(200, 8000, 2000, 2000, 2000, 2000, 5, 10));
    String open = new Continuation("open", List.of("adr#d7"), 0, index.build().meta().hash()).id();

    assertThat(verbs.answer(Verb.ROUTE, List.of(""), Optional.of(open)).refusal())
        .contains("continuation id belongs to `open`, not to `route`");
    assertThat(verbs.answer(Verb.ROUTE, List.of(""), Optional.of("!")).refusal())
        .contains("`!` is no continuation id");
  }

  @Test
  void eachVerbIsCutAtItsOwnCap() {
    Verbs verbs =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates gates")
            .node("adr#d7", NodeKind.DECISION, "D7", "gates")
            .node("adr#d8", NodeKind.DECISION, "D8", "gates")
            .edge("adr#d7", EdgeKind.GOVERNS, "adr#d8")
            .verbs(new Caps(200, 8000, 1000, 1, 1000, 1000, 5, 10));

    assertThat(verbs.answer(Verb.ROUTE, List.of("gates"), Optional.empty()).text())
        .isEqualTo("check#capability:check search\n");
    assertThat(verbs.answer(Verb.NEIGHBOURS, List.of("adr#d7", "governs"), Optional.empty()).text())
        .isEqualTo("governs out adr#d8\n");
    assertThat(verbs.answer(Verb.SEARCH, List.of("gates", "decision"), Optional.empty()).text())
        .contains("\ncontinuation: ");
  }

  @Test
  void searchWhoseEmbeddingModelFailsIsRefusedNamingWhy() {
    Dense dense =
        new Dense(
            new Vectors("m1", new TreeMap<>(Map.of("adr#d7", new Vector("h", List.of(1.0))))),
            _ -> List.of(1.0, 0.0),
            10);
    Verbs verbs =
        new Verbs(
            new TestIndexBuilder().node("adr#d7", NodeKind.DECISION, "D7", "gates").build(),
            new Reading(
                new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Map.of(), Map.of()),
                () -> dense),
            new Caps(200, 8000, 2000, 2000, 2000, 2000, 5, 10));

    assertThat(verbs.answer(Verb.SEARCH, List.of("gates", ""), Optional.empty()).refusal())
        .contains(
            "the query's vector holds 2 values and the vector of `adr#d7` 1; refresh the vectors"
                + " with one embedding model");
  }
}
