package dev.hodos.nav;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.Neighbours;
import dev.hodos.core.index.Search;
import dev.hodos.core.index.Shortlist;
import dev.hodos.core.nav.Arm;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * `flat` and `search` share one lexical ranking, `flat` differing in what the model reads;
 * `neighbours` keeps search's list and appends the requirements its hits link to, then those two
 * hops away through a shared code symbol or change.
 */
public final class Rankings {

  private final IndexReads reads;
  private final FlatIndex flat;

  public Rankings(IndexReads reads, FlatIndex flat) {
    this.reads = reads;
    this.flat = flat;
  }

  public static List<Arm> arms() {
    return List.of(Arm.FLAT, Arm.SEARCH, Arm.NEIGHBOURS);
  }

  /** The requirement ids an arm ranks for a task; only the arms of {@link #arms()} rank. */
  public Function<String, List<String>> of(Arm arm) {
    return switch (arm) {
      case FLAT -> new Shortlist(reads, flat)::rankedIds;
      case SEARCH -> this::searched;
      case NEIGHBOURS -> this::reached;
      default -> throw new IllegalArgumentException("The arm " + arm.label() + " ranks nothing");
    };
  }

  private List<String> searched(String task) {
    return new Search(reads, Dense.off()).ranked(task, Optional.of(NodeKind.REQUIREMENT));
  }

  private List<String> reached(String task) {
    List<String> hits = searched(task);
    Set<String> reached = new LinkedHashSet<>(hits);
    Set<String> direct = new LinkedHashSet<>();
    Set<String> twoHops = new LinkedHashSet<>();
    for (String hit : hits) {
      List<String> links = linked(hit);
      links.stream().filter(other -> is(other, NodeKind.REQUIREMENT)).forEach(direct::add);
      links.stream()
          .filter(other -> is(other, NodeKind.CODE_SYMBOL) || is(other, NodeKind.CHANGE))
          .flatMap(shared -> linked(shared).stream())
          .filter(other -> is(other, NodeKind.REQUIREMENT))
          .forEach(twoHops::add);
    }
    reached.addAll(direct);
    reached.addAll(twoHops);
    return List.copyOf(reached);
  }

  private List<String> linked(String id) {
    return new Neighbours(reads)
        .lines(id, Optional.empty(), 0, Integer.MAX_VALUE).stream()
            .map(line -> line.strip().split(" ", 3)[2])
            .toList();
  }

  private boolean is(String id, NodeKind kind) {
    return reads.node(id).map(IndexNode::kind).filter(kind::equals).isPresent();
  }
}
