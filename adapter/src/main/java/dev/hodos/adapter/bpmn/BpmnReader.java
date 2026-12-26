package dev.hodos.adapter.bpmn;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.jspecify.annotations.Nullable;

/** One BPMN or DMN file read by the JDK's pull parser, which gives each element its line. */
final class BpmnReader {

  static final String LAYER = "processes";

  private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

  private final String file;
  private final List<Node> nodes;
  private final List<Edge> edges;
  private final Deque<Open> open = new ArrayDeque<>();
  private final List<Open> states = new ArrayList<>();
  private final List<Open> flows = new ArrayList<>();

  private BpmnReader(String file, List<Node> nodes, List<Edge> edges) {
    this.file = file;
    this.nodes = nodes;
    this.edges = edges;
  }

  static void read(String file, String text, List<Node> nodes, List<Edge> edges)
      throws XMLStreamException {
    new BpmnReader(file, nodes, edges).parse(text);
  }

  private void parse(String text) throws XMLStreamException {
    XMLInputFactory factory = XMLInputFactory.newFactory();
    factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
    factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
    factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    XMLStreamReader reader = factory.createXMLStreamReader(new StringReader(text));
    try {
      while (reader.hasNext()) {
        int event = reader.next();
        if (event == XMLStreamConstants.START_ELEMENT) {
          open.push(started(reader));
        } else if (event == XMLStreamConstants.END_ELEMENT) {
          ended(open.pop(), reader.getLocation().getLineNumber());
        }
      }
    } finally {
      reader.close();
    }
  }

  private Open started(XMLStreamReader reader) {
    String name = reader.getLocalName();
    String id = reader.getAttributeValue(null, "id");
    Open element =
        new Open(
            name,
            orEmpty(id),
            reader.getLocation().getLineNumber(),
            orEmpty(reader.getAttributeValue(null, "name")),
            orEmpty(reader.getAttributeValue(null, "sourceRef")),
            orEmpty(reader.getAttributeValue(null, "targetRef")),
            called(reader));
    if (isState(name) && !element.id().isEmpty()) {
      states.add(element);
    } else if ("sequenceFlow".equals(name) && !element.id().isEmpty()) {
      flows.add(element);
    }
    return element;
  }

  private static boolean isState(String name) {
    return switch (name) {
      case "task",
          "userTask",
          "serviceTask",
          "scriptTask",
          "sendTask",
          "receiveTask",
          "manualTask",
          "businessRuleTask",
          "callActivity",
          "subProcess",
          "startEvent",
          "endEvent",
          "boundaryEvent",
          "intermediateCatchEvent",
          "intermediateThrowEvent",
          "exclusiveGateway",
          "parallelGateway",
          "inclusiveGateway",
          "eventBasedGateway",
          "complexGateway" ->
          true;
      case null, default -> false;
    };
  }

  private static boolean isCalled(String attribute) {
    return "class".equals(attribute)
        || "delegateExpression".equals(attribute)
        || "expression".equals(attribute);
  }

  private static String orEmpty(@Nullable String value) {
    return value == null ? "" : value;
  }

  private static String called(XMLStreamReader reader) {
    for (int at = 0; at < reader.getAttributeCount(); at++) {
      if (isCalled(reader.getAttributeLocalName(at)) && !reader.getAttributePrefix(at).isEmpty()) {
        return symbol(reader.getAttributeLocalName(at), reader.getAttributeValue(at));
      }
    }
    return "";
  }

  private static String symbol(String attribute, String value) {
    if ("class".equals(attribute)) {
      return value.substring(value.lastIndexOf('.') + 1);
    }
    Matcher name = NAME.matcher(value.replace("${", "").strip());
    return name.lookingAt() ? name.group() : "";
  }

  private void ended(Open element, int last) {
    switch (element.kind()) {
      case "process" -> process(element, last);
      case "decision" ->
          nodes.add(
              new Node(
                  entity("decision:" + element.id()),
                  NodeKind.ENTITY,
                  LAYER,
                  new Span(file, element.first(), last)));
      case null, default -> {
        // a state or flow is emitted with the process that holds it
      }
    }
  }

  private void process(Open process, int last) {
    String scope = process.id();
    nodes.add(
        new Node(
            entity("process:" + scope),
            NodeKind.ENTITY,
            LAYER,
            new Span(file, process.first(), last)));
    Map<String, String> titles = new HashMap<>();
    states.forEach(state -> titles.put(state.id(), state.title()));
    states.forEach(state -> state(scope, state));
    flows.forEach(flow -> flow(scope, flow, titles));
    states.clear();
    flows.clear();
  }

  private void state(String scope, Open state) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("entity", scope);
    fields.put("title", state.title());
    fields.put("element", state.kind());
    if ("startEvent".equals(state.kind())) {
      fields.put("kind", "initial");
    } else if ("endEvent".equals(state.kind())) {
      fields.put("kind", "terminal");
    }
    Span span = new Span(file, state.first(), state.first());
    CanonicalId id = CanonicalId.namespaced("", NodeKind.STATE.label(), scope + "/" + state.id());
    nodes.add(new Node(id, NodeKind.STATE, LAYER, span, fields));
    if (!state.called().isEmpty()) {
      edges.add(
          new Edge(
              id,
              EdgeKind.REALIZES,
              CanonicalId.namespaced("", "code", state.called()),
              span,
              state.called(),
              state.called()));
    }
  }

  private void flow(String scope, Open flow, Map<String, String> titles) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("entity", scope);
    fields.put("from", titles.getOrDefault(flow.from(), flow.from()));
    fields.put("to", titles.getOrDefault(flow.to(), flow.to()));
    nodes.add(
        new Node(
            CanonicalId.namespaced("", NodeKind.TRANSITION.label(), scope + "/" + flow.id()),
            NodeKind.TRANSITION,
            LAYER,
            new Span(file, flow.first(), flow.first()),
            fields));
  }

  private static CanonicalId entity(String name) {
    return CanonicalId.namespaced("", NodeKind.ENTITY.label(), name);
  }

  private record Open(
      String kind, String id, int first, String name, String from, String to, String called) {

    String title() {
      return name.isEmpty() ? id : name;
    }
  }
}
