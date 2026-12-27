package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
import dev.hodos.core.org.render.Page;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

final class TestOrgSpecBuilder {

  static final Limits LIMITS = new Limits(200, 400, 1000, 20);

  private final dev.hodos.core.org.render.TestOrgGraphBuilder base;
  private final Map<String, String> texts = new HashMap<>();

  TestOrgSpecBuilder(dev.hodos.core.org.render.TestOrgGraphBuilder base) {
    this.base = base;
  }

  TestOrgSpecBuilder requirement(String file, int first, int last) {
    base.with(
        new Node(
            CanonicalId.namespaced("", NodeKind.REQUIREMENT.label(), file + ":" + first),
            NodeKind.REQUIREMENT,
            "spec",
            new Span(file, first, last)));
    return this;
  }

  TestOrgSpecBuilder page(String file, String text) {
    return requirement(file, 1, text.split("\n").length).text(file, text);
  }

  TestOrgSpecBuilder scenario(String file, int first, int last) {
    base.with(
        new Node(
            CanonicalId.namespaced("", NodeKind.SCENARIO.label(), file + ":" + first),
            NodeKind.SCENARIO,
            "spec",
            new Span(file, first, last)));
    return this;
  }

  TestOrgSpecBuilder document(String path) {
    base.with(new Node(new CanonicalId(path), NodeKind.DOCUMENT, "spec", new Span(path, 1, 1)));
    return this;
  }

  TestOrgSpecBuilder text(String file, String text) {
    texts.put(file, text);
    return this;
  }

  FakeSpecTree tree(NodeKind kind) {
    return tree(kind, texts);
  }

  FakeSpecTree tree(NodeKind kind, Map<String, String> held) {
    return new FakeSpecTree(build(), Set.of(), Set.of(kind), Map.of(), Map.copyOf(held));
  }

  Map<String, String> committed() {
    Map<String, String> pages = new HashMap<>();
    for (Page page : new OrgPages(LIMITS, new FakeSpecFormat()).generate(build()).pages()) {
      pages.put("organization/" + page.path(), page.text());
    }
    return pages;
  }

  Graph build() {
    return base.build();
  }
}
