package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class GraphYamlTest {

  @Test
  void expectedGraphWrittenByHandEqualsTheOneWrittenFromTheSameFacts() {
    GraphYaml yaml = new GraphYaml();
    Fragment facts =
        new Fragment(
            List.of(
                new Node(
                    new CanonicalId("billing#requirement:R1"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("billing/rules.md", 3, 4),
                    new TreeMap<>(Map.of("title", "Paid once")))),
            List.of(
                new Edge(
                    new CanonicalId("billing#requirement:R1"),
                    EdgeKind.SUPERSEDES,
                    new CanonicalId("billing#decision:D3"),
                    new Span("billing/rules.md", 5, 5),
                    "D3",
                    "D3",
                    true,
                    new TreeMap<>(Map.of("precedence", "newer-wins"))),
                new Edge(
                    new CanonicalId("billing#requirement:R1"),
                    EdgeKind.DEPENDS_ON,
                    new CanonicalId("billing#requirement:R9"),
                    new Span("billing/rules.md", 6, 6),
                    "R9",
                    "R9",
                    false,
                    Collections.emptySortedMap())),
            List.of(
                new Diagnostic(
                    "dangling-reference", "R9", List.of(new Span("billing/rules.md", 6, 6)))));

    assertThat(yaml.read(yaml.write(facts)))
        .isEqualTo(
            yaml.read(
                """
                nodes:
                  - {id: 'billing#requirement:R1', kind: requirement, file: billing/rules.md,
                     lines: 3-4, fields: {title: Paid once}}
                edges:
                  - {from: 'billing#requirement:R1', kind: supersedes, to: 'billing#decision:D3',
                     file: billing/rules.md, line: 5, attrs: {precedence: newer-wins}}
                  - {from: 'billing#requirement:R1', kind: depends-on,
                     to: 'billing#requirement:R9', file: billing/rules.md, line: 6,
                     resolved: false}
                diagnostics:
                  - {code: dangling-reference, subject: R9, file: billing/rules.md, line: 6}
                """));
  }
}
