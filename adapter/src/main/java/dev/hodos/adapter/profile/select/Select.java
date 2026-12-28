package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.NodeRule;
import java.util.List;
import java.util.stream.Stream;

@FunctionalInterface
public interface Select {

  Stream<Node> nodes(NodeRule rule, List<Placed> placed);
}
