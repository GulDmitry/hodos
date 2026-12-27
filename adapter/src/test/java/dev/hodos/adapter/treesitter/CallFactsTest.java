package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class CallFactsTest {

  @Test
  void aRestClientChainAgainstPathIsRequestWithItsVerb() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "A.java",
                            """
                            class A {
                              void one() { restClient.get().uri("/invoices/{id}", 1).retrieve(); }
                            }
                            """)))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("request", "GET /invoices/{id}")
                .doesNotContainKey("unresolved"));
  }

  @Test
  void aCallFactIdNamesItsFileWithNoAtSignSoNoMarkdownReaderTakesItForAnImport() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "A.java", "class A { void one() { restClient.get().uri(\"/x\"); } }")))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.id().value()).doesNotContain("@"));
  }

  @Test
  void aFeignInterfaceIsRequestAndServesNothing() {
    SpringFacts spring =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    @FeignClient(name = "billing", path = "/api")
                    interface A {
                      @PostMapping("/invoices")
                      void create();
                    }
                    """)));

    assertThat(spring.facts().nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.kind().label()).isEqualTo("message");
          assertThat(node.fields()).containsEntry("request", "POST /api/invoices");
        });
  }

  @Test
  void aTemplateSendAndListenerOnTheSameQueueAreFactsOfThatQueue() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "A.java",
                            """
                            class A {
                              static final String QUEUE = "orders";
                              void one() { kafkaTemplate.send(QUEUE, "x"); }
                            }
                            """)))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("publishes", "orders"));
    SpringFacts spring =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "B.java",
                    """
                    class B {
                      @KafkaListener(topics = "orders")
                      void on(String m) {}
                    }
                    """)));
    assertThat(spring.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("listens", "orders"));
  }

  @Test
  void aClientPathHeldByConstantOfAnotherFileIsUnresolvedNeverGuessed() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "A.java",
                            "class A { void one() { webClient.post().uri(Other.PATH); } }")))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("unresolved", "true")
                .doesNotContainKey("request"));
  }

  @Test
  void anAngularHttpCallWithTemplateStringIsRequestWithParameter() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "a.service.ts",
                            "class S { one(id: string) {"
                                + " return this.http.get<X>(`/api/orders/${id}`); } }")))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(
            node -> assertThat(node.fields()).containsEntry("request", "GET /api/orders/{}"));
  }

  @Test
  void anAngularCallWithBaseUrlInFrontIsUnresolved() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "a.service.ts",
                            "class S { one() { return this.http.get(`${this.base}/x`); } }")))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("unresolved", "true"));
  }

  @Test
  void aPhpClientRequestWithFullUrlKeepsOnlyTheVerbAndThePath() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "A.php",
                            """
                            <?php
                            class A {
                              function one() {
                                $this->client->request('POST', 'https://billing.internal/invoices');
                                $this->guzzleClient->get('/ping');
                              }
                            }
                            """)))
                .facts()
                .nodes())
        .extracting(node -> node.fields().get("request"))
        .containsExactlyInAnyOrder("POST /invoices", "GET /ping");
  }

  @Test
  void aMessengerHandlerListensToItsMessageAndDispatchPublishesIt() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "H.php",
                            """
                            <?php
                            #[AsMessageHandler]
                            class H {
                              public function __invoke(OrderPlaced $message) {}
                            }
                            """)))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("listens", "OrderPlaced"));
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "P.php",
                            """
                            <?php
                            class P {
                              function one() { $this->bus->dispatch(new OrderPlaced(1)); }
                            }
                            """)))
                .facts()
                .nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("publishes", "OrderPlaced"));
  }

  @Test
  void fileWithRequestCallDeclaresTheMessageKindAndPlainFileNone() {
    assertThat(
            new CallFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of(
                            "A.java", "class A { void one() { restClient.get().uri(\"/x\"); } }")))
                .kinds())
        .containsExactly(NodeKind.MESSAGE);
    assertThat(
            new CallFacts(new TreeSitterQueries(), new TreeMap<>(Map.of("A.java", "class A {}\n")))
                .kinds())
        .isEmpty();
  }
}
