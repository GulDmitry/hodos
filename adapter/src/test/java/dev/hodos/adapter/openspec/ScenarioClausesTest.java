package dev.hodos.adapter.openspec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.profile.Reading;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScenarioClausesTest {

  @TempDir private Path root;

  @Test
  void scenarioCarriesEachWhenAndThenClause() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "specs/check/spec.md",
                        """
                        # check Specification

                        ## Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        #### Scenario: A broken link
                        - **AND** nothing came before
                        - **WHEN** a page links a missing file
                        - **AND** the page is a root
                        - **THEN** one finding names the link
                        - a note

                        #### Scenario: A link to a folder
                        - **WHEN** a page links a folder
                        - **THEN** nothing is reported
                        """)));

    assertThat(reading.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.SCENARIO)
        .extracting(Node::id, node -> node.fields().get("when"), node -> node.fields().get("then"))
        .containsExactly(
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file/a-broken-link"),
                "a page links a missing file\nthe page is a root",
                "one finding names the link"),
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file/a-link-to-a-folder"),
                "a page links a folder",
                "nothing is reported"));
  }

  @Test
  void thenOnTheLineOfItsWhenStartsClauseOfItsOwnAndBacktickedAndStaysInItsClause() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "specs/check/spec.md",
                        """
                        # check Specification

                        ## Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        #### Scenario: A link to a folder
                        - **WHEN** a page links a folder **AND** it holds `A AND B` **THEN** nothing is reported
                        """)));

    assertThat(reading.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.SCENARIO)
        .extracting(node -> node.fields().get("when"), node -> node.fields().get("then"))
        .containsExactly(tuple("a page links a folder\nit holds `A AND B`", "nothing is reported"));
  }

  @Test
  void givenLineIsTheFieldGivenAndWhenOnItsLineStartsClauseOfItsOwn() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "specs/orders/spec.md",
                        """
                        # orders Specification

                        ## Requirements

                        ### Requirement: An order is paid once
                        An order SHALL be paid once.
                        #### Scenario: A second payment
                        - **GIVEN** the order is `paid`
                        - **AND** its invoice is sent
                        - **WHEN** the buyer pays **THEN** the order stays `paid`
                        """)));

    assertThat(reading.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.SCENARIO)
        .extracting(
            node -> node.fields().get("given"),
            node -> node.fields().get("when"),
            node -> node.fields().get("then"))
        .containsExactly(
            tuple(
                "the order is `paid`\nits invoice is sent",
                "the buyer pays",
                "the order stays `paid`"));
  }
}
