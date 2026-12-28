package dev.hodos.core.layer;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class FileFactsTest {

  @Test
  void eachFileIsReadOnceThenItsNodesAndTheDerivedOnesAreHeld() {
    List<String> readFiles = new ArrayList<>();
    FileFacts facts =
        new FileFacts(
            new TreeMap<>(Map.of("b.yaml", "paid", "a.yaml", "open")),
            (file, text, nodes, _) -> {
              readFiles.add(file);
              nodes.add(
                  new Node(
                      new CanonicalId("#message:" + text),
                      NodeKind.MESSAGE,
                      "messages",
                      new Span(file, 1, 1)));
            },
            nodes ->
                List.of(
                    new Node(
                        new CanonicalId("#message:count-" + nodes.size()),
                        NodeKind.MESSAGE,
                        "messages",
                        new Span("a.yaml", 2, 2))));

    assertThat(facts.held(new CanonicalId("#message:paid"))).isPresent();
    assertThat(facts.held(new CanonicalId("#message:count-2"))).isPresent();
    assertThat(facts.held(new CanonicalId("#message:shipped"))).isEmpty();
    assertThat(facts.graph().nodes()).hasSize(3);
    assertThat(readFiles).containsExactly("a.yaml", "b.yaml");
    assertThat(facts.isEmpty()).isFalse();
  }

  @Test
  void fileTheReaderCannotReadLeavesItsDiagnosticAndNoNode() {
    FileFacts facts =
        new FileFacts(
            new TreeMap<>(Map.of("a.yaml", ": :")),
            (file, _, _, diagnostics) ->
                diagnostics.add(
                    new Diagnostic("parse-error", "bad", List.of(new Span(file, 1, 1)))),
            _ -> List.of());

    assertThat(facts.graph().diagnostics())
        .extracting(Diagnostic::code)
        .containsExactly("parse-error");
    assertThat(facts.graph().nodes()).isEmpty();
  }

  @Test
  void noFileGivesAnEmptyLayerHoldingNothing() {
    FileFacts facts = new FileFacts(new TreeMap<>(), (_, _, _, _) -> {}, _ -> List.of());

    assertThat(facts.isEmpty()).isTrue();
    assertThat(facts.graph().nodes()).isEmpty();
  }
}
