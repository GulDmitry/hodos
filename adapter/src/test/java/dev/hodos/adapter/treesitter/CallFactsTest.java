package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Node;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class CallFactsTest {

  private static List<Node> read(String file, String source) {
    return new CallFacts(new TreeSitterQueries(), new TreeMap<>(Map.of(file, source)))
        .facts()
        .nodes();
  }

  @Test
  void aRestClientChainAgainstAPathIsARequestWithItsVerb() {
    assertThat(
            read(
                "A.java",
                """
                class A {
                  void one() { restClient.get().uri("/invoices/{id}", 1).retrieve(); }
                }
                """))
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("request", "GET /invoices/{id}")
                .doesNotContainKey("unresolved"));
  }

  @Test
  void aCallFactIdNamesItsFileWithNoAtSignSoNoMarkdownReaderTakesItForAnImport() {
    assertThat(read("A.java", "class A { void one() { restClient.get().uri(\"/x\"); } }"))
        .singleElement()
        .satisfies(node -> assertThat(node.id().value()).doesNotContain("@"));
  }

  @Test
  void aFeignInterfaceIsARequestAndServesNothing() {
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
  void aTemplateSendAndAListenerOnTheSameQueueAreFactsOfThatQueue() {
    assertThat(
            read(
                "A.java",
                """
                class A {
                  static final String QUEUE = "orders";
                  void one() { kafkaTemplate.send(QUEUE, "x"); }
                }
                """))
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
  void aClientPathHeldByAConstantOfAnotherFileIsUnresolvedNeverGuessed() {
    assertThat(read("A.java", "class A { void one() { webClient.post().uri(Other.PATH); } }"))
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("unresolved", "true")
                .doesNotContainKey("request"));
  }

  @Test
  void anAngularHttpCallWithATemplateStringIsARequestWithAParameter() {
    assertThat(
            read(
                "a.service.ts",
                "class S { one(id: string) { return this.http.get<X>(`/api/orders/${id}`); } }"))
        .singleElement()
        .satisfies(
            node -> assertThat(node.fields()).containsEntry("request", "GET /api/orders/{}"));
  }

  @Test
  void anAngularCallWithABaseUrlInFrontIsUnresolved() {
    assertThat(
            read("a.service.ts", "class S { one() { return this.http.get(`${this.base}/x`); } }"))
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("unresolved", "true"));
  }

  @Test
  void aPhpClientRequestWithAFullUrlKeepsOnlyTheVerbAndThePath() {
    assertThat(
            read(
                "A.php",
                """
                <?php
                class A {
                  function one() {
                    $this->client->request('POST', 'https://billing.internal/invoices');
                    $this->guzzleClient->get('/ping');
                  }
                }
                """))
        .extracting(node -> node.fields().get("request"))
        .containsExactlyInAnyOrder("POST /invoices", "GET /ping");
  }

  @Test
  void aMessengerHandlerListensToItsMessageAndADispatchPublishesIt() {
    assertThat(
            read(
                "H.php",
                """
                <?php
                #[AsMessageHandler]
                class H {
                  public function __invoke(OrderPlaced $message) {}
                }
                """))
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("listens", "OrderPlaced"));
    assertThat(
            read(
                "P.php",
                """
                <?php
                class P {
                  function one() { $this->bus->dispatch(new OrderPlaced(1)); }
                }
                """))
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("publishes", "OrderPlaced"));
  }
}
