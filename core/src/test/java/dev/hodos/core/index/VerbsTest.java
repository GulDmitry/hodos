package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Caps;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.page.Answer;
import dev.hodos.core.page.Continuation;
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
        "OPEN | adr#d9 | no node has the id `adr#d9`",
        "NEIGHBOURS | 'adr#d9,' | no node has the id `adr#d9`",
        "SEARCH | gates,thing | kind `thing` is not one of the closed kinds, in `kind`",
        "NEIGHBOURS | adr#d7,thing | kind `thing` is not one of the closed kinds, in `edge`"
      })
  void questionTheIndexCannotAnswerIsRefusedNamingWhy(Verb verb, String arguments, String reason) {
    Verbs verbs =
        new TestVerbsBuilder(
                new TestIndexBuilder().node("adr#d7", NodeKind.DECISION, "D7", "gates").build())
            .verbs(new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10));

    Answer answer = verbs.answer(verb, List.of(arguments.split(",", -1)), Optional.empty());

    assertThat(answer).isEqualTo(new Answer("", Optional.of(reason)));
  }

  @Test
  void continuationIdOfAnotherVerbOrNoIdAtAllIsRefused() {
    TestIndexBuilder index = new TestIndexBuilder().node("adr#d7", NodeKind.DECISION, "D7", "");
    Verbs verbs =
        new TestVerbsBuilder(index.build())
            .verbs(new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10));
    String open = new Continuation("open", List.of("adr#d7"), 0, index.build().meta().hash()).id();

    assertThat(verbs.answer(Verb.ROUTE, List.of(""), Optional.of(open)).refusal())
        .contains("continuation id belongs to `open`, not to `route`");
    assertThat(verbs.answer(Verb.ROUTE, List.of(""), Optional.of("!")).refusal())
        .contains("`!` is no continuation id");
  }

  @Test
  void eachVerbIsCutAtItsOwnCap() {
    Verbs verbs =
        new TestVerbsBuilder(
                new TestIndexBuilder()
                    .capability("check", "specs/check/spec.md", "gates gates")
                    .node("adr#d7", NodeKind.DECISION, "D7", "gates")
                    .node("adr#d8", NodeKind.DECISION, "D8", "gates")
                    .edge("adr#d7", EdgeKind.GOVERNS, "adr#d8")
                    .build())
            .verbs(new Caps(200, 8000, new TokenCaps(1000, 1000, 1, 1000, 1000), 5, 3, 10));

    assertThat(verbs.answer(Verb.ROUTE, List.of("gates"), Optional.empty()).text())
        .isEqualTo("check#capability:check search\n");
    assertThat(verbs.answer(Verb.NEIGHBOURS, List.of("adr#d7", "governs"), Optional.empty()).text())
        .isEqualTo("governs out adr#d8\n");
    assertThat(verbs.answer(Verb.SEARCH, List.of("gates", "decision"), Optional.empty()).text())
        .contains("\ncontinuation: ");
  }

  @Test
  void theIndexVerbReturnsTheFlatIndexCutAtItsCapWithItsContinuation() {
    Verbs verbs =
        new TestVerbsBuilder(
                new TestIndexBuilder()
                    .requirement("specs/check/spec.md", "Gates read", 1, "A gate SHALL read.")
                    .requirement(
                        "specs/check/spec.md",
                        "Gates report",
                        6,
                        "A gate SHALL report every finding with its file, its line, its gate and"
                            + " its message, sorted by file then line, and exit one when a finding"
                            + " gates the tree, zero when none does, two when the question was"
                            + " wrong.")
                    .build())
            .verbs(new Caps(200, 8000, new TokenCaps(70, 2000, 2000, 2000, 2000), 5, 3, 10));

    String answer = verbs.answer(Verb.INDEX, List.of(), Optional.empty()).text();

    assertThat(answer)
        .startsWith("check#requirement:gates-read A gate SHALL read.\n\ncontinuation: ")
        .doesNotContain("gates-report");
  }

  @Test
  void openWithThreeIdsReturnsTheThreeNodesVerbatimInTheOrderAsked() {
    Verbs verbs =
        new Verbs(
            new TestIndexBuilder()
                .requirement("specs/check/spec.md", "A", 1, "")
                .requirement("specs/check/spec.md", "B", 6, "")
                .requirement("specs/check/spec.md", "C", 11, "")
                .build(),
            new Reading(
                new FakeSpecTree(
                    new Graph(List.of(), List.of(), List.of()),
                    Map.of(),
                    Map.of(
                        "specs/check/spec.md",
                        """
                        ### Requirement: A
                        A SHALL a.



                        ### Requirement: B
                        B SHALL b.



                        ### Requirement: C
                        C SHALL c.
                        """)),
                Dense::off),
            new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10));

    Answer answer =
        verbs.answer(
            Verb.OPEN,
            List.of("check#requirement:c", "check#requirement:a", "check#requirement:b"),
            Optional.empty());

    assertThat(answer.text())
        .isEqualTo(
            """
            ### Requirement: C
            C SHALL c.

            ### Requirement: A
            A SHALL a.

            ### Requirement: B
            B SHALL b.
            """);
  }

  @Test
  void openWithSixIdsIsRefusedNamingTheLimitOfFive() {
    Verbs verbs =
        new TestVerbsBuilder(
                new TestIndexBuilder().node("adr#d7", NodeKind.DECISION, "D7", "gates").build())
            .verbs(new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10));

    Answer answer =
        verbs.answer(
            Verb.OPEN,
            List.of("adr#d7", "adr#d7", "adr#d7", "adr#d7", "adr#d7", "adr#d7"),
            Optional.empty());

    assertThat(answer.refusal()).contains("`open` takes at most 5 of `id`, not 6");
  }

  @Test
  void openWithOneUnknownIdAmongThreeIsRefusedNamingIt() {
    Verbs verbs =
        new TestVerbsBuilder(
                new TestIndexBuilder()
                    .node("adr#d7", NodeKind.DECISION, "D7", "gates")
                    .node("adr#d8", NodeKind.DECISION, "D8", "gates")
                    .build())
            .verbs(new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10));

    Answer answer =
        verbs.answer(Verb.OPEN, List.of("adr#d7", "adr#d9", "adr#d8"), Optional.empty());

    assertThat(answer).isEqualTo(Answer.refused("no node has the id `adr#d9`"));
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
            new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10));

    assertThat(verbs.answer(Verb.SEARCH, List.of("gates", ""), Optional.empty()).refusal())
        .contains(
            "the query's vector holds 2 values and the vector of `adr#d7` 1; refresh the vectors"
                + " with one embedding model");
  }

  @Test
  void whenTheCallerSetsOnePageOfThreeHundredThousandTokensThenTheAnswerComesWholeUpToThatSize() {
    TestIndexBuilder tree = new TestIndexBuilder();
    for (int at = 0; at < 300; at++) {
      tree = tree.node("adr#d" + at, NodeKind.DECISION, "D" + at, "gates ".repeat(100));
    }
    Verbs verbs =
        new TestVerbsBuilder(tree.build())
            .verbs(new Caps(200, 8000, new TokenCaps(2000, 2000, 50, 2000, 2000), 5, 3, 10));

    Answer cut = verbs.answer(Verb.SEARCH, List.of("gates", "decision"), Optional.empty());
    Answer whole =
        verbs.answer(
            Verb.SEARCH, List.of("gates", "decision"), Optional.empty(), Optional.of(300_000));

    assertThat(cut.text()).contains("\ncontinuation: ");
    assertThat(whole.text()).doesNotContain("continuation").hasSizeGreaterThan(cut.text().length());
  }

  @Test
  void whenContinuationIsAskedWithAnotherPageSizeThenThePartsStillJoinToTheWhole() {
    TestIndexBuilder tree = new TestIndexBuilder();
    for (int at = 0; at < 60; at++) {
      tree = tree.node("adr#d" + at, NodeKind.DECISION, "D" + at, "gates ".repeat(20));
    }
    Verbs verbs =
        new TestVerbsBuilder(tree.build())
            .verbs(new Caps(200, 8000, new TokenCaps(2000, 2000, 400, 2000, 2000), 5, 3, 10));
    List<String> asked = List.of("gates", "decision");
    String whole = verbs.answer(Verb.SEARCH, asked, Optional.empty(), Optional.of(300_000)).text();

    String first = verbs.answer(Verb.SEARCH, asked, Optional.empty(), Optional.of(100)).text();
    String id = first.substring(first.lastIndexOf("continuation: ") + 14).strip();
    String second = verbs.answer(Verb.SEARCH, asked, Optional.of(id), Optional.of(300_000)).text();

    assertThat(first.substring(0, first.indexOf("\ncontinuation: ")) + second).isEqualTo(whole);
  }
}
