package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.NavLimits;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import dev.hodos.core.port.Usage;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NavRunTest {

  @Test
  void linkTheIndexHoldsReturnsThatDocument() {
    Corpus corpus =
        new TestCorpusBuilder()
            .page("specs/README.md", "# Specs\n\n[check](check/spec.md)\n")
            .link("specs/README.md", "check/spec.md", "specs/check/spec.md")
            .corpus(Optional.of("specs/README.md"), 8000);
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn(
                    "", List.of(new ToolCall("c1", "open", Map.of("link", "check/spec.md"))), 0, 0),
                new Turn("", List.of(new ToolCall("c2", "answer", Map.of("ids", ""))), 0, 0)));

    new TestRunBuilder()
        .arm(Arm.OWN, corpus)
        .run(model, new TestCaseBuilder().gold(CaseClass.CONTROL).build());

    assertThat(model.asked().getLast().messages().getLast())
        .isEqualTo(new ToolResult("c1", corpus.tree().text("specs/check/spec.md").orElseThrow()));
  }

  @Test
  void linkNoOpenedPageHoldsIsRefusedNamingItAndTheHopIsCounted() {
    Corpus corpus =
        new TestCorpusBuilder()
            .page("specs/README.md", "# Specs\n")
            .corpus(Optional.of("specs/README.md"), 8000);
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn(
                    "",
                    List.of(new ToolCall("c1", "open", Map.of("link", "specs/secrets.md"))),
                    0,
                    0),
                new Turn("", List.of(new ToolCall("c2", "answer", Map.of("ids", ""))), 0, 0)));

    List<Transcript> runs =
        new TestRunBuilder()
            .arm(Arm.OWN, corpus)
            .run(
                model,
                new TestCaseBuilder()
                    .task("Which rule holds for secrets?")
                    .gold(CaseClass.CONTROL)
                    .build());

    assertThat(model.asked().getLast().messages().getLast())
        .isEqualTo(new ToolResult("c1", "no page you have read links `specs/secrets.md`"));
    assertThat(runs.getFirst().hops()).isEqualTo(1);
  }

  @Test
  void toolOutsideTheArmIsRefusedNamingItAndTheHopIsCounted() {
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn("", List.of(new ToolCall("c1", "search", Map.of("query", "links"))), 0, 0),
                new Turn("", List.of(new ToolCall("c2", "answer", Map.of("ids", ""))), 0, 0)));

    List<Transcript> runs = new TestRunBuilder().run(model, new TestCaseBuilder().build());

    assertThat(model.asked().getLast().messages().getLast())
        .isEqualTo(new ToolResult("c1", "the tool `search` is not one of this arm's: open"));
    assertThat(runs.getFirst().hops()).isEqualTo(1);
  }

  @Test
  void thirteenthPageAtHopLimitTwelveEndsTheRunAsHopLimit() {
    FakeModel model =
        new FakeModel(
            Collections.nCopies(
                13,
                new Turn(
                    "",
                    List.of(
                        new ToolCall(
                            "c1", "open", Map.of("id", "check#requirement:links-resolve"))),
                    0,
                    0)));

    List<Transcript> runs = new TestRunBuilder().run(model, new TestCaseBuilder().build());

    assertThat(runs.getFirst())
        .extracting(Transcript::outcome, Transcript::hops)
        .containsExactly(new Outcome(Ending.HOP_LIMIT, List.of(), Optional.empty()), 12);
  }

  @Test
  void turnWithNoToolCallIsAskedForOneAndTheHopIsCounted() {
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn("It is the links rule.", List.of(), 0, 0), new Turn("", List.of(), 0, 0)));

    List<Transcript> runs =
        new TestRunBuilder()
            .limits(new NavLimits(1, 40_000, 600))
            .run(model, new TestCaseBuilder().build());

    assertThat(model.asked().getLast().messages().getLast())
        .isEqualTo(new Prompt("call a tool, or end the run with `answer`"));
    assertThat(runs.getFirst())
        .extracting(Transcript::outcome, Transcript::hops)
        .containsExactly(new Outcome(Ending.HOP_LIMIT, List.of(), Optional.empty()), 1);
  }

  @ParameterizedTest
  @CsvSource({"51, 1, 2", "33, 0, 1", "32, 0, 0"})
  void readingPastTheTokenLimitEndsTheRunAsTokenLimitAndIsNotRead(int limit, int steps, int asked) {
    Turn open =
        new Turn(
            "",
            List.of(new ToolCall("c1", "open", Map.of("id", "check#requirement:links-resolve"))),
            0,
            0);
    FakeModel model =
        new FakeModel(
            List.of(
                open, open, new Turn("", List.of(new ToolCall("c2", "answer", Map.of())), 0, 0)));

    List<Transcript> runs =
        new TestRunBuilder()
            .limits(new NavLimits(12, limit, 600))
            .run(model, new TestCaseBuilder().build());

    assertThat(runs.getFirst())
        .extracting(Transcript::outcome, Transcript::contextTokens, run -> run.steps().size())
        .containsExactly(new Outcome(Ending.TOKEN_LIMIT, List.of(), Optional.empty()), 33, steps);
    assertThat(model.asked()).hasSize(asked);
  }

  @Test
  void pageOpenedThroughLinkLendsItsLinksToTheNextHop() {
    Corpus corpus =
        new TestCorpusBuilder()
            .page("specs/README.md", "# Specs\n\n[check](check/spec.md)\n")
            .page("specs/glossary.md", "# Glossary\n")
            .link("specs/README.md", "check/spec.md", "specs/check/spec.md")
            .link("specs/check/spec.md", "../glossary.md", "specs/glossary.md")
            .corpus(Optional.of("specs/README.md"), 8000);
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn(
                    "", List.of(new ToolCall("c1", "open", Map.of("link", "check/spec.md"))), 0, 0),
                new Turn(
                    "",
                    List.of(new ToolCall("c2", "open", Map.of("link", "../glossary.md"))),
                    0,
                    0),
                new Turn("", List.of(new ToolCall("c3", "answer", Map.of())), 0, 0)));

    new TestRunBuilder()
        .arm(Arm.OWN, corpus)
        .run(
            model,
            new TestCaseBuilder()
                .task("Which words does the glossary hold?")
                .gold(CaseClass.CONTROL)
                .build());

    assertThat(model.asked().getLast().messages().getLast())
        .isEqualTo(new ToolResult("c2", "# Glossary\n"));
  }

  @ParameterizedTest
  @CsvSource({"599, MODEL_FAILURE", "600, STALLED", "601, STALLED"})
  void failingModelPortEndsAsModelFailureOrAtTheTimeLimitAsStalledNamingTheCause(
      long seconds, Ending ending) {
    Model failing =
        (_, _) -> {
          throw new ModelException("the endpoint answered 503");
        };
    InstantSource clock =
        List.of(Instant.EPOCH, Instant.EPOCH, Instant.EPOCH.plusSeconds(seconds)).iterator()::next;

    List<Transcript> runs =
        new TestRunBuilder().clock(clock).run(failing, new TestCaseBuilder().build());

    assertThat(runs.getFirst())
        .extracting(Transcript::outcome)
        .isEqualTo(new Outcome(ending, List.of(), Optional.of("the endpoint answered 503")));
  }

  @ParameterizedTest
  @CsvSource({"601, STALLED, 1", "600, STALLED, 1", "599, ANSWERED, 2"})
  void runPastItsTimeLimitEndsAsStalledAndIsNotRetried(long seconds, Ending ending, int asked) {
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn(
                    "",
                    List.of(
                        new ToolCall(
                            "c1", "open", Map.of("id", "check#requirement:links-resolve"))),
                    120,
                    8),
                new Turn("", List.of(new ToolCall("c2", "answer", Map.of("ids", ""))), 0, 0)));
    Instant late = Instant.EPOCH.plusSeconds(seconds);
    InstantSource clock =
        List.of(Instant.EPOCH, Instant.EPOCH.plusSeconds(100), late, late, late).iterator()::next;

    List<Transcript> runs =
        new TestRunBuilder().clock(clock).run(model, new TestCaseBuilder().build());

    assertThat(runs.getFirst())
        .extracting(Transcript::outcome, Transcript::usage)
        .containsExactly(new Outcome(ending, List.of(), Optional.empty()), new Usage(120, 8));
    assertThat(List.of(model.asked().size(), model.given().getFirst()))
        .containsExactly(asked, Duration.ofSeconds(500));
  }

  @Test
  void caseNamingRequirementTheTreeLacksStopsTheRunNamingBothAndCallsNoModel() {
    FakeModel model = new FakeModel(List.of());
    Case stale =
        new TestCaseBuilder()
            .task("Which rule holds for anchors?")
            .gold(CaseClass.SINGLE, "check#requirement:every-anchor-reaches-a-heading")
            .build();
    TestRunBuilder run = new TestRunBuilder();

    assertThatThrownBy(() -> run.run(model, stale))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "case `abc-1` names the requirement `check#requirement:every-anchor-reaches-a-heading`,"
                + " which the tree does not hold");
    assertThat(model.asked()).isEmpty();
  }

  @Test
  void answerListingTwoIdsOnTwoLinesNamesBothAndSplitsNoWordOfThem() {
    List<String> named =
        answered("check#requirement:links-resolve\ncheck#requirement:anchors-resolve");

    assertThat(named)
        .containsExactly("check#requirement:links-resolve", "check#requirement:anchors-resolve");
  }

  @Test
  void answerNamingARequirementByItsTitleNamesThatRequirement() {
    assertThat(answered("the press LOG rolls at-one megabyte; The log rolls"))
        .containsExactly("check#requirement:press-log", "The log rolls");
  }

  @Test
  void answerNamingATitlePrefixedByItsCapabilityNamesThatRequirement() {
    assertThat(answered("check#requirement:The press log rolls at one megabyte"))
        .containsExactly("check#requirement:press-log");
  }

  @Test
  void answerNamingATitleOfNoRequirementNamesNoRequirementOfTheTree() {
    assertThat(answered("The press log rolls")).containsExactly("The press log rolls");
  }

  private static List<String> answered(String ids) {
    FakeModel model =
        new FakeModel(
            List.of(new Turn("", List.of(new ToolCall("c1", "answer", Map.of("ids", ids))), 0, 0)));
    Corpus titled =
        new TestCorpusBuilder()
            .requirement(
                TestCorpusBuilder.SPEC,
                "check#requirement:press-log",
                "The press log rolls at one megabyte",
                11,
                12)
            .corpus(Optional.empty(), 8000);
    return new TestRunBuilder()
        .arm(Arm.FLAT, titled)
        .run(model, new TestCaseBuilder().build())
        .getFirst()
        .outcome()
        .named();
  }
}
