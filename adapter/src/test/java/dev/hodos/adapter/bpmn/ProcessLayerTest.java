package dev.hodos.adapter.bpmn;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ProcessLayerTest {

  private final String ORDER =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL" xmlns:flowable="http://flowable.org/bpmn">
        <process id="order" name="Order">
          <startEvent id="start" name="Placed"/>
          <serviceTask id="pay" name="Pay" flowable:delegateExpression="${paymentBean}"/>
          <endEvent id="done" name="Closed"/>
          <sequenceFlow id="f1" sourceRef="start" targetRef="pay"/>
          <sequenceFlow id="f2" sourceRef="pay" targetRef="done"/>
        </process>
      </definitions>
      """;

  @Test
  void sequenceFlowIsATransitionBetweenItsTwoStates() {
    Node first =
        new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", ORDER)))
            .facts().nodes().stream()
                .filter(node -> node.id().equals(new CanonicalId("#transition:order/f1")))
                .findFirst()
                .orElseThrow();

    assertThat(first.kind()).isEqualTo(NodeKind.TRANSITION);
    assertThat(first.fields())
        .containsEntry("entity", "order")
        .containsEntry("from", "Placed")
        .containsEntry("to", "Pay");
    assertThat(first.span().firstLine()).isEqualTo(7);
  }

  @Test
  void startAndEndEventsAreInitialAndTerminal() {
    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", ORDER))).facts();

    assertThat(facts.nodes())
        .filteredOn(node -> node.kind() == NodeKind.STATE)
        .extracting(
            node -> node.fields().get("title") + ":" + node.fields().getOrDefault("kind", ""))
        .containsExactlyInAnyOrder("Placed:initial", "Pay:", "Closed:terminal");
    assertThat(facts.nodes())
        .filteredOn(node -> node.kind() == NodeKind.ENTITY)
        .extracting(node -> node.id().value())
        .containsExactly("#entity:process:order");
  }

  @Test
  void serviceTaskNamingABeanRealizesIt() {
    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", ORDER))).facts();

    assertThat(facts.edges())
        .extracting(Edge::kind, edge -> edge.from().value(), edge -> edge.to().value())
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                EdgeKind.REALIZES, "#state:order/pay", "#code:paymentBean"));
  }

  @Test
  void serviceTaskNamingAClassRealizesItsSimpleName() {
    String text =
        ORDER.replace(
            "flowable:delegateExpression=\"${paymentBean}\"",
            "flowable:class=\"com.acme.PayHandler\"");

    assertThat(new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", text))).facts().edges())
        .extracting(edge -> edge.to().value())
        .containsExactly("#code:PayHandler");
  }

  @Test
  void fileWithAnExternalEntityIsRefused() {
    String text =
        """
        <?xml version="1.0"?>
        <!DOCTYPE definitions [<!ENTITY xxe SYSTEM "file:///etc/hosts">]>
        <definitions><process id="p" name="&xxe;"/></definitions>
        """;

    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", text))).facts();

    assertThat(facts.diagnostics()).extracting(Diagnostic::code).containsExactly("parse-error");
    assertThat(facts.nodes()).isEmpty();
  }

  @Test
  void fileThatIsNotXmlIsAParseErrorAtItsLine() {
    Graph facts =
        new ProcessLayer(
                new TreeMap<>(
                    Map.of(
                        "flows/order.bpmn", "<definitions>\n<process id=\"p\">\n</definitions>\n")))
            .facts();

    assertThat(facts.diagnostics()).extracting(Diagnostic::code).containsExactly("parse-error");
    assertThat(facts.diagnostics().getFirst().spans().getFirst().firstLine()).isEqualTo(3);
  }

  @Test
  void decisionOfADmnFileIsAnEntityAndNoFilesGiveNoKinds() {
    ProcessLayer layer =
        new ProcessLayer(
            new TreeMap<>(
                Map.of(
                    "rules/price.dmn",
                    "<definitions>\n  <decision id=\"price\">\n  </decision>\n</definitions>\n")));

    assertThat(layer.named("decision:price")).contains(new CanonicalId("#entity:decision:price"));
    assertThat(layer.kinds()).contains(NodeKind.ENTITY);
    assertThat(new ProcessLayer(new TreeMap<>()).kinds()).isEmpty();
  }
}
