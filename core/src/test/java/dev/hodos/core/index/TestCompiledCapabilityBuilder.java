package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

final class TestCompiledCapabilityBuilder {

  private final Index index;
  private final List<IndexNode> nodes = new ArrayList<>();

  TestCompiledCapabilityBuilder(TestIndexBuilder base) {
    index = base.build();
    nodes.addAll(index.nodes());
  }

  TestCompiledCapabilityBuilder compiledCapability(String name, String purpose) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("path", name + " Specification");
    fields.put("purpose", purpose);
    nodes.add(
        new IndexNode(
            name + "#capability:" + name,
            NodeKind.CAPABILITY,
            new Span("specs/" + name + "/spec.md", 1, 9),
            name + "-specification",
            1,
            "",
            fields));
    return this;
  }

  Index build() {
    return new Index(
        nodes, index.edges(), index.terms(), index.postings(), index.routes(), index.meta());
  }
}
