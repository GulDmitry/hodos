package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SortedMap;
import java.util.TreeMap;

final class TestIndexBuilder {

  private final List<IndexNode> nodes = new ArrayList<>();

  TestIndexBuilder requirement(String title, int line, String summary) {
    String slug = title.toLowerCase(Locale.ROOT).replace(' ', '-');
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("title", title);
    nodes.add(
        new IndexNode(
            "check#requirement:" + slug,
            NodeKind.REQUIREMENT,
            new Span("specs/check/spec.md", line, line + 4),
            "requirement-" + slug,
            12,
            summary,
            fields));
    return this;
  }

  TestIndexBuilder scenario(String id, int line) {
    nodes.add(
        new IndexNode(
            id,
            NodeKind.SCENARIO,
            new Span("specs/check/spec.md", line, line + 2),
            "",
            5,
            "",
            new TreeMap<>()));
    return this;
  }

  Index build() {
    return new Index(nodes, List.of(), IndexMeta.of("openspec@1", new TreeMap<>()));
  }
}
