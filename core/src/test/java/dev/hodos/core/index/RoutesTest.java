package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class RoutesTest {

  @Test
  void taskNamingPathUnderGovernsGlobPutsThatCapabilityFirst() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "a gate reads links")
            .capability("index", "specs/index/spec.md", "links links links")
            .route("src/**", "check")
            .route("core/index/**", "index")
            .build();

    String answer = new Routes(index).answer("fix the links in `src/LinksGate.java`.");

    assertThat(answer)
        .isEqualTo("check#capability:check governs src/**\nindex#capability:index search\n");
  }

  @Test
  void taskNamingNoPathRanksCapabilitiesBySearchOverItsWords() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates read trees")
            .capability("index", "specs/index/spec.md", "the index ranks nodes")
            .capability("nav", "specs/nav/spec.md", "cases score runs")
            .route("check/**", "check")
            .build();

    String answer = new Routes(index).answer("ranks nodes of the trees");

    assertThat(answer).isEqualTo("index#capability:index search\ncheck#capability:check search\n");
  }

  @Test
  void wordOnlyOneRequirementHoldsRanksTheCapabilityOfItsFile() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/a/spec.md", "gates")
            .capability("index", "specs/index/spec.md", "verbs")
            .node("check#requirement:anchors", NodeKind.REQUIREMENT, "Anchors", "an anchor")
            .build();

    String answer = new Routes(index).answer("anchor");

    assertThat(answer).isEqualTo("check#capability:check search\n");
  }

  @Test
  void taskMatchingNothingGivesEmptyAnswer() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "a gate reads a tree")
            .route("check/**", "check")
            .build();

    assertThat(new Routes(index).answer("nav/src/Case.java")).isEmpty();
  }

  @Test
  void wordOfQuotesAloneNamesNoPath() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates")
            .route("**", "check")
            .build();

    assertThat(new Routes(index).answer("``")).isEmpty();
  }
}
