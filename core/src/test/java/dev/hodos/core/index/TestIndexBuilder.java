package dev.hodos.core.index;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.IntStream;

final class TestIndexBuilder {

  private final List<IndexNode> nodes = new ArrayList<>();
  private final List<Postings.Searched> searched = new ArrayList<>();
  private final List<IndexTerm> terms = new ArrayList<>();
  private final List<IndexEdge> edges = new ArrayList<>();
  private final List<Route> routes = new ArrayList<>();

  TestIndexBuilder linkAndGateRequirements() {
    return requirement("Links reach files", 3, "check: A link SHALL reach a file.")
        .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.");
  }

  TestIndexBuilder requirement(String title, int line, String summary) {
    return requirement("specs/check/spec.md", title, line, summary);
  }

  TestIndexBuilder requirement(String file, String title, int line, String summary) {
    String slug = title.toLowerCase(Locale.ROOT).replace(' ', '-');
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("title", title);
    nodes.add(
        new IndexNode(
            "check#requirement:" + slug,
            NodeKind.REQUIREMENT,
            new Span(file, line, line + 4),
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

  TestIndexBuilder node(String id, NodeKind kind, String title, String body) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("title", title);
    nodes.add(new IndexNode(id, kind, new Span("specs/a/spec.md", 1, 1), "", 1, "", fields));
    searched.add(new Postings.Searched(id, title, "", "", body));
    return this;
  }

  TestIndexBuilder term(String name, String alias) {
    terms.add(new IndexTerm(name, List.of(alias), "glossary#term:" + name));
    return this;
  }

  TestIndexBuilder edge(String from, EdgeKind kind, String to) {
    edges.add(new IndexEdge(from, kind, to, new Span("specs/a/spec.md", 1, 1), to, true));
    return this;
  }

  TestIndexBuilder capability(String name, String file, String body) {
    String id = name + "#capability:" + name;
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("title", name);
    nodes.add(new IndexNode(id, NodeKind.CAPABILITY, new Span(file, 1, 9), "", 1, "", fields));
    searched.add(new Postings.Searched(id, name, "", "", body));
    return this;
  }

  TestIndexBuilder compiledCapability(String name, String purpose) {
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

  TestIndexBuilder capabilities(int count, String summary) {
    IntStream.rangeClosed(1, count)
        .forEach(each ->
            nodes.add(
                new IndexNode(
                    "c" + each + "#capability:c" + each,
                    NodeKind.CAPABILITY,
                    new Span("specs/c/spec.md", 1, 9),
                    "",
                    1,
                    summary,
                    new TreeMap<>(Map.of("title", "c" + each)))));
    return this;
  }

  TestIndexBuilder route(String glob, String capability) {
    routes.add(new Route(glob, capability + "#capability:" + capability));
    return this;
  }

  Index build() {
    return new Index(
        nodes,
        edges,
        terms,
        Postings.of(searched),
        routes,
        IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));
  }

  Verbs verbs(Caps caps) {
    return new Verbs(
        build(),
        new Reading(
            new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Map.of(), Map.of()),
            Dense::off),
        caps);
  }
}
