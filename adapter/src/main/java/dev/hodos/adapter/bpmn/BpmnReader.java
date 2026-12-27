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
import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/** One BPMN or DMN file read by the JDK's pull parser, which gives each element its line. */
final class BpmnReader {

  static final String LAYER = "processes";

  private static final String SEQUENCE_FLOW = "sequenceFlow";

  private final String file;
  private final List<Node> nodes;
  private final List<Edge> edges;
  private final Deque<OpenElement> open = new ArrayDeque<>();
  private final List<OpenElement> states = new ArrayList<>();
  private final List<OpenElement> flows = new ArrayList<>();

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

  private OpenElement started(XMLStreamReader reader) {
    OpenElement element = OpenElement.of(reader);
    if (element.id().isEmpty()) {
      return element;
    }
    if (StateElement.named(element.kind())) {
      states.add(element);
    } else if (SEQUENCE_FLOW.equals(element.kind())) {
      flows.add(element);
    }
    return element;
  }

  private void ended(OpenElement element, int last) {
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

  private void process(OpenElement process, int last) {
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

  private void state(String scope, OpenElement state) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("entity", scope);
    fields.put("title", state.title());
    fields.put("element", state.kind());
    String kind = StateElement.kindOf(state.kind());
    if (!kind.isEmpty()) {
      fields.put("kind", kind);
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

  private void flow(String scope, OpenElement flow, Map<String, String> titles) {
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
}
