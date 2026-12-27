package dev.hodos.adapter.asyncapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class AsyncApiLayerTest {

  @Test
  void declaredChannelGivesOneMessageNodeWithItsSpan() {
    AsyncApiLayer layer =
        new AsyncApiLayer(
            new TreeMap<>(
                Map.of(
                    "events/asyncapi.yaml",
                    """
                    asyncapi: 3.0.0
                    info:
                      title: shop
                      version: 1.0.0
                    channels:
                      orderPlaced:
                        address: orders/placed
                        messages:
                          placed:
                            payload:
                              type: object
                      refunds/issued:
                        description: a refund went out
                    operations:
                      sendPlaced:
                        action: send
                    """)));

    Graph facts = layer.facts();

    assertThat(facts.nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#message:orders/placed"),
                NodeKind.MESSAGE,
                "messages",
                new Span("events/asyncapi.yaml", 6, 11)),
            new Node(
                new CanonicalId("#message:refunds/issued"),
                NodeKind.MESSAGE,
                "messages",
                new Span("events/asyncapi.yaml", 12, 13)));
    assertThat(facts.diagnostics()).isEmpty();
    assertThat(layer.kinds()).containsExactly(NodeKind.MESSAGE);
  }

  @Test
  void declaredChannelIsNamedByItsAddressAndAnyOtherWordNamesNone() {
    AsyncApiLayer layer =
        new AsyncApiLayer(
            new TreeMap<>(
                Map.of(
                    "events/asyncapi.yaml",
                    """
                    asyncapi: 2.6.0
                    channels:
                      orders/placed:
                        subscribe:
                          message:
                            name: placed
                    """)));

    assertThat(layer.named("orders/placed")).contains(new CanonicalId("#message:orders/placed"));
    assertThat(layer.named("orders/paid")).isEqualTo(Optional.empty());
  }

  @Test
  void contractThatDoesNotParseGivesParseDiagnosticNamingTheFile() {
    AsyncApiLayer layer =
        new AsyncApiLayer(new TreeMap<>(Map.of("events/asyncapi.yaml", "channels: [unclosed\n")));

    assertThat(layer.facts().diagnostics())
        .extracting(Diagnostic::code, diagnostic -> diagnostic.spans().getFirst().file())
        .containsExactly(tuple("parse-error", "events/asyncapi.yaml"));
  }

  @Test
  void noContractConfiguredGivesNoKind() {
    assertThat(new AsyncApiLayer(new TreeMap<>()).kinds()).isEmpty();
  }

  @Test
  void contractRepeatingOneKeyGivesParseDiagnosticNamingTheKey() {
    AsyncApiLayer layer =
        new AsyncApiLayer(
            new TreeMap<>(Map.of("events/asyncapi.yaml", "channels: {}\nchannels: {}\n")));

    assertThat(layer.facts().diagnostics())
        .singleElement()
        .satisfies(diagnostic -> {
          assertThat(diagnostic.code()).isEqualTo("parse-error");
          assertThat(diagnostic.subject()).contains("Duplicate").contains("channels");
        });
  }

  @Test
  void channelEndsOnTheLastLineOfMultiLineTextAndNotOnTheLineItStarts() {
    AsyncApiLayer layer =
        new AsyncApiLayer(
            new TreeMap<>(
                Map.of(
                    "events/asyncapi.yaml",
                    """
                    channels:
                      first:
                        description: |
                          line one
                          line two
                      second:
                        description: |
                          only line
                    """)));

    assertThat(layer.facts().nodes())
        .extracting(node -> node.id().value(), Node::span)
        .containsExactly(
            tuple("#message:first", new Span("events/asyncapi.yaml", 2, 5)),
            tuple("#message:second", new Span("events/asyncapi.yaml", 6, 8)));
  }
}
