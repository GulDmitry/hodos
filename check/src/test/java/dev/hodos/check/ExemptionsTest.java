package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Exemption;
import dev.hodos.core.model.Finding;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExemptionsTest {

  private final Exemptions exemptions =
      new Exemptions(
          List.of(
              new Exemption("backlog/**", List.of("reachable"), "a task is read from the board"),
              new Exemption(
                  "openspec/changes/archive/**", List.of(), "an archived change is a record")));

  @Test
  void exemptPathWithReasonGivesNothing() {
    assertThat(
            exemptions.keep(
                List.of(
                    new Finding("reachable", "backlog/tasks/abc-42.md", 1, "document is orphan"),
                    new Finding("lines", "openspec/changes/archive/x/proposal.md", 3, "cites"))))
        .isEmpty();
  }

  @Test
  void exemptionNamingOtherGatesKeepsTheFinding() {
    Finding finding =
        new Finding("links", "backlog/tasks/abc-42.md", 4, "link `x.md` reaches no file");

    assertThat(exemptions.keep(List.of(finding))).containsExactly(finding);
  }

  @Test
  void exemptionGlobOpeningWithAnyFolderExemptsThatFolderAtTheRoot() {
    Exemptions anyFolder =
        new Exemptions(
            List.of(new Exemption("**/fixtures/**", List.of(), "a fixture plants its defects")));

    assertThat(
            anyFolder.keep(
                List.of(new Finding("references", "fixtures/abc/spec.md", 2, "dangles"))))
        .isEmpty();
  }

  @Test
  void pathOutsideEveryExemptionIsKept() {
    Finding finding = new Finding("reachable", "docs/notes.md", 1, "document is orphan");

    assertThat(exemptions.keep(List.of(finding))).containsExactly(finding);
  }
}
