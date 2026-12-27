package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.List;

final class TestRoutesBuilder {

  private final Index index;
  private final List<Route> routes = new ArrayList<>();

  TestRoutesBuilder(TestIndexBuilder base) {
    index = base.build();
  }

  TestRoutesBuilder route(String glob, String capability) {
    routes.add(new Route(glob, capability + "#capability:" + capability));
    return this;
  }

  Index build() {
    return new Index(
        index.nodes(), index.edges(), index.terms(), index.postings(), routes, index.meta());
  }
}
