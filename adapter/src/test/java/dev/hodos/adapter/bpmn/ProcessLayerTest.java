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

  private final String order =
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
  void sequenceFlowIsTransitionBetweenItsTwoStates() {
    Node first =
        new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", order)))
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
    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", order))).facts();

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
  void serviceTaskNamingBeanRealizesIt() {
    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", order))).facts();

    assertThat(facts.edges())
        .extracting(Edge::kind, edge -> edge.from().value(), edge -> edge.to().value())
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                EdgeKind.REALIZES, "#state:order/pay", "#code:paymentBean"));
  }

  @Test
  void serviceTaskNamingClassRealizesItsSimpleName() {
    String text =
        order.replace(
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
  void fileThatIsNotXmlIsParseErrorAtItsLine() {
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
  void decisionOfDmnFileIsAnEntityAndNoFilesGiveNoKinds() {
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

  @Test
  void twoProcessesOfOneFileEachHoldOnlyTheirOwnStatesAndFlows() {
    String text =
        """
        <definitions>
          <process id="first">
            <startEvent id="a" name="A"/>
            <sequenceFlow id="fa" sourceRef="a" targetRef="a"/>
          </process>
          <process id="second">
            <endEvent id="b" name="B"/>
          </process>
        </definitions>
        """;

    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/two.bpmn", text))).facts();

    assertThat(facts.nodes())
        .filteredOn(node -> node.kind() != NodeKind.ENTITY)
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("#state:first/a", "#transition:first/fa", "#state:second/b");
  }

  @Test
  void onlyClassDelegateExpressionAndExpressionOfAnExtensionNamespaceRealizeCode() {
    String text =
        """
        <definitions xmlns:flowable="http://flowable.org/bpmn">
          <process id="p">
            <serviceTask id="byClass" flowable:class="com.acme.ByClass"/>
            <serviceTask id="byDelegate" flowable:delegateExpression="${byDelegate}"/>
            <serviceTask id="byExpression" flowable:expression="${byExpression.run()}"/>
            <serviceTask id="async" flowable:async="true"/>
            <serviceTask id="plainClass" class="com.acme.Plain"/>
            <serviceTask id="bare"/>
          </process>
        </definitions>
        """;

    Graph facts = new ProcessLayer(new TreeMap<>(Map.of("flows/p.bpmn", text))).facts();

    assertThat(facts.edges())
        .extracting(edge -> edge.from().value() + ">" + edge.to().value())
        .containsExactlyInAnyOrder(
            "#state:p/byClass>#code:ByClass",
            "#state:p/byDelegate>#code:byDelegate",
            "#state:p/byExpression>#code:byExpression");
  }

  @Test
  void aWordNamesTheNodeWhoseLocalNameItIsAndNothingElse() {
    ProcessLayer layer = new ProcessLayer(new TreeMap<>(Map.of("flows/order.bpmn", order)));

    assertThat(layer.named("order/pay")).contains(new CanonicalId("#state:order/pay"));
    assertThat(layer.named("process:order")).contains(new CanonicalId("#entity:process:order"));
    assertThat(layer.named("ghost")).isEmpty();
  }
}
