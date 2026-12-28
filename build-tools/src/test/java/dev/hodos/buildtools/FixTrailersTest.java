package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FixTrailersTest {

  @Test
  void aFixWithoutClassUncaughtOrPreventsIsRefusedNamingCommitAndTrailer() {
    String log = "a1\u001f2026-12-20T10:00:00Z\u001fCase\u001cnew A link to a moved page\u001e";

    assertThat(new FixTrailers(log).judge(log))
        .containsExactly(
            "commit a1 carries a fix trailer but no `Class`",
            "commit a1 carries a fix trailer but no `Uncaught`",
            "commit a1 carries a fix trailer but no `Prevents`");
  }

  @Test
  void aRepeatedClassPreventedByScenarioAloneIsRefused() {
    String change =
        "b2\u001f2026-12-20T10:00:00Z\u001fCase\u001cexisting A broken link\u001d"
            + "Class\u001cstale-state\u001dUncaught\u001cgate-blind the anchor was read once\u001d"
            + "Prevents\u001cscenario An anchor renamed\u001e";
    String history =
        change
            + "\na1\u001f2026-12-12T10:00:00+01:00\u001fcase\u001cnone\u001d"
            + "class\u001cstale-state\u001d"
            + "uncaught\u001cno-scenario nothing named it\u001d"
            + "prevents\u001cscenario An anchor moved\u001e\n";

    assertThat(new FixTrailers(history).judge(change))
        .containsExactly(
            "commit b2 repeats class `stale-state` of commit a1: `Prevents` names a rule test, a"
                + " linter row or a type, not a scenario alone");
  }

  @Test
  void aRepeatedClassPreventedByRuleTestPasses() {
    String change =
        "b2\u001f2026-12-20T10:00:00Z\u001fCase\u001cexisting A broken link\u001d"
            + "Class\u001cstale-state\u001dUncaught\u001cgate-blind the anchor was read once\u001d"
            + "Prevents\u001cscenario An anchor renamed\u001d"
            + "Prevents\u001crule-test AnchorsTest\u001e";
    String history =
        change
            + "a1\u001f2026-12-12T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cstale-state\u001d"
            + "Uncaught\u001cno-scenario nothing named it\u001d"
            + "Prevents\u001cscenario An anchor moved\u001e";

    assertThat(new FixTrailers(history).judge(change)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"2026-12-06T10:00:00Z, 1", "2026-12-06T09:59:59Z, 0", "2026-12-20T10:00:01Z, 0"})
  void aFixOfTheSameClassIsRepeatedOnlyFromTheFourteenDaysBefore(String earlier, int findings) {
    String change =
        "b2\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cstale-state\u001d"
            + "Uncaught\u001creview-missed the diff hid it\u001d"
            + "Prevents\u001cscenario An anchor renamed\u001e";
    String history =
        change
            + "a1\u001f"
            + earlier
            + "\u001fCase\u001cnone\u001dClass\u001cstale-state\u001d"
            + "Uncaught\u001crule-blind no rule read it\u001dPrevents\u001clinter pmd row\u001e";

    assertThat(new FixTrailers(history).judge(change)).hasSize(findings);
  }

  @Test
  void aCommitCarryingAnyOneOfTheFourTrailersIsJudged() {
    String log =
        "f6\u001f2026-12-20T10:00:00Z\u001fClass\u001cwiring\u001e"
            + "f7\u001f2026-12-20T10:00:00Z\u001fUncaught\u001crule-blind no rule read it\u001e"
            + "f8\u001f2026-12-20T10:00:00Z\u001fPrevents\u001ctype Flag\u001e";

    assertThat(new FixTrailers(log).judge(log))
        .contains(
            "commit f6 carries a fix trailer but no `Case`",
            "commit f7 carries a fix trailer but no `Class`",
            "commit f8 carries a fix trailer but no `Uncaught`");
  }

  @ParameterizedTest
  @CsvSource({"scenario An anchor renamed, 1", "rule-test CommitGateTest, 0"})
  void aFixOfTheRedAnEarlierCommitLeftIsPreventedByMoreThanOneScenarioAtFirstSight(
      String prevents, int findings) {
    String change =
        "c3\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cleft-red\u001d"
            + "Uncaught\u001cgate-blind the commit gate skipped the rule test\u001d"
            + "Prevents\u001c"
            + prevents
            + "\u001e";

    assertThat(new FixTrailers(change).judge(change)).hasSize(findings);
  }

  @Test
  void aCommitWithoutCaseOwesNoPostmortem() {
    String log =
        "c3\u001f2026-12-20T10:00:00Z\u001fCo-Authored-By\u001cA. Author <a@example.org>\u001e"
            + "c4\u001f2026-12-21T10:00:00Z\u001f\u001e";

    assertThat(new FixTrailers(log).judge(log)).isEmpty();
  }

  @Nested
  class Vocabulary {

    @Test
    void aClassOutsideTheVocabularyIsRefusedNamingTheVocabulary() {
      String log =
          "g7\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cmystery\u001d"
              + "Uncaught\u001cscenario-unpinned no test held it\u001d"
              + "Prevents\u001ctype Flag\u001e";

      assertThat(new FixTrailers(log).judge(log))
          .singleElement()
          .asString()
          .startsWith("commit g7: `Class` `mystery` is none of boundary, design, doc-drift,");
    }

    @Test
    void anUncaughtLayerOutsideTheListIsRefusedNamingTheList() {
      String log =
          "d4\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cwiring\u001d"
              + "Uncaught\u001cluck nobody looked\u001dPrevents\u001ctype Flag\u001e";

      assertThat(new FixTrailers(log).judge(log))
          .containsExactly(
              "commit d4: `Uncaught` layer `luck` is none of no-scenario, scenario-unpinned,"
                  + " test-faked-seam, rule-blind, gate-blind, review-missed");
    }

    @Test
    void aPreventsKindOutsideTheListIsRefusedNamingTheList() {
      String log =
          "e5\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cwiring\u001d"
              + "Uncaught\u001ctest-faked-seam the fake agreed\u001dPrevents\u001ccare more\u001e";

      assertThat(new FixTrailers(log).judge(log))
          .containsExactly(
              "commit e5: `Prevents` kind `care` is none of rule-test, linter, type, scenario");
    }
  }

  @Nested
  class Run {

    @TempDir private Path directory;

    @Test
    void aChangeHoldingFixWithoutPostmortemFailsTheRunNamingIt() throws IOException {
      Path log =
          Files.writeString(
              directory.resolve("change.log"),
              "a1\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cwiring\u001d"
                  + "Uncaught\u001cscenario-unpinned no test held it\u001e");

      assertThatThrownBy(() -> FixTrailers.main(new String[] {log.toString(), log.toString()}))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage(
              "fixes without their postmortem:\n"
                  + "  commit a1 carries a fix trailer but no `Prevents`");
    }

    @Test
    void aChangeWhoseFixesCarryTheirPostmortemPasses() throws IOException {
      Path log =
          Files.writeString(
              directory.resolve("change.log"),
              "a1\u001f2026-12-20T10:00:00Z\u001fCase\u001cnone\u001dClass\u001cwiring\u001d"
                  + "Uncaught\u001cscenario-unpinned no test held it\u001d"
                  + "Prevents\u001ctype Flag\u001e");

      assertThatCode(() -> FixTrailers.main(new String[] {log.toString(), log.toString()}))
          .doesNotThrowAnyException();
    }

    @Test
    void anUnreadableLogFailsTheRunNamingIt() {
      String missing = directory.resolve("change.log").toString();

      assertThatThrownBy(() -> FixTrailers.main(new String[] {missing, missing}))
          .hasMessage("Cannot read " + missing);
    }
  }
}
