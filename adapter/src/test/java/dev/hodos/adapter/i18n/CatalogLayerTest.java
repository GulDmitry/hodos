package dev.hodos.adapter.i18n;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class CatalogLayerTest {

  @Test
  void jsonCatalogGivesOneCopyKeyNodePerLeafKeyInTheLocaleItsFileNames() {
    CatalogLayer layer =
        new CatalogLayer(
            new TreeMap<>(
                Map.of(
                    "i18n/de.json",
                    """
                    {
                      "checkout": {
                        "failed": "Zahlung fehlgeschlagen",
                        "paid": "Bezahlt"
                      },
                      "plural": ["eins", "viele"]
                    }
                    """)));

    Graph facts = layer.facts();

    assertThat(facts.nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#copy-key:de/checkout.failed"),
                NodeKind.COPY_KEY,
                "copy",
                new Span("i18n/de.json", 3, 3),
                new TreeMap<>(Map.of(Node.LOCALE, "de", Node.KEY, "checkout.failed"))),
            new Node(
                new CanonicalId("#copy-key:de/checkout.paid"),
                NodeKind.COPY_KEY,
                "copy",
                new Span("i18n/de.json", 4, 4),
                new TreeMap<>(Map.of(Node.LOCALE, "de", Node.KEY, "checkout.paid"))),
            new Node(
                new CanonicalId("#copy-key:de/plural"),
                NodeKind.COPY_KEY,
                "copy",
                new Span("i18n/de.json", 6, 6),
                new TreeMap<>(Map.of(Node.LOCALE, "de", Node.KEY, "plural"))));
    assertThat(facts.diagnostics()).isEmpty();
    assertThat(layer.kinds()).containsExactly(NodeKind.COPY_KEY);
  }

  @Test
  void propertiesCatalogGivesItsKeysInTheLocaleAfterTheBundleName() {
    CatalogLayer layer =
        new CatalogLayer(
            new TreeMap<>(
                Map.of(
                    "src/messages_de_CH.properties",
                    """
                    # checkout
                    checkout.failed = Zahlung fehlgeschlagen
                    checkout.paid: Bezahlt
                    """)));

    assertThat(layer.facts().nodes())
        .extracting(Node::id, node -> node.span().firstLine(), Node::fields)
        .containsExactly(
            tuple(
                new CanonicalId("#copy-key:de_CH/checkout.failed"),
                2,
                Map.of(Node.LOCALE, "de_CH", Node.KEY, "checkout.failed")),
            tuple(
                new CanonicalId("#copy-key:de_CH/checkout.paid"),
                3,
                Map.of(Node.LOCALE, "de_CH", Node.KEY, "checkout.paid")));
  }

  @Test
  void catalogThatDoesNotParseGivesParseDiagnosticNamingTheFile() {
    CatalogLayer layer = new CatalogLayer(new TreeMap<>(Map.of("i18n/en.json", "{\"checkout\": ")));

    assertThat(layer.facts().diagnostics())
        .extracting(Diagnostic::code, diagnostic -> diagnostic.spans().getFirst().file())
        .containsExactly(tuple("parse-error", "i18n/en.json"));
  }

  @Test
  void noCatalogConfiguredGivesNoKindAndNoWordNamesCopyKey() {
    CatalogLayer layer = new CatalogLayer(new TreeMap<>());

    assertThat(layer.kinds()).isEmpty();
    assertThat(layer.named("checkout.failed")).isEmpty();
  }
}
