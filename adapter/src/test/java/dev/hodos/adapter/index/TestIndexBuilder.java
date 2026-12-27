package dev.hodos.adapter.index;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.Posting;
import dev.hodos.core.index.PostingList;
import dev.hodos.core.index.Postings;
import dev.hodos.core.index.Route;
import dev.hodos.core.index.Segment;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.IntStream;

final class TestIndexBuilder {

  private final Random random;
  private final int nodes;

  TestIndexBuilder(long seed, int nodes) {
    random = new Random(seed);
    this.nodes = nodes;
  }

  private static List<String> words() {
    return List.of("alpha", "beta", "gamma", "delta", "gate", "route");
  }

  private static List<NodeKind> kinds() {
    return List.of(NodeKind.REQUIREMENT, NodeKind.CAPABILITY, NodeKind.SECTION, NodeKind.SCENARIO);
  }

  Index index() {
    List<IndexNode> held = new ArrayList<>();
    IntStream.range(0, nodes).forEach(i -> held.add(node(i)));
    List<IndexEdge> edges = new ArrayList<>();
    IntStream.range(0, nodes * 2).forEach(_ -> edges.add(edge(held)));
    List<IndexTerm> terms = new ArrayList<>();
    IntStream.range(0, nodes / 3 + 1).forEach(i -> terms.add(term(held, i)));
    SortedMap<String, SortedMap<String, Integer>> words = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    for (IndexNode node : held) {
      lengths.put(node.id(), 0);
      for (String word : words()) {
        if (random.nextInt(3) > 0) {
          int weight = 1 + random.nextInt(5);
          words.computeIfAbsent(word, _ -> new TreeMap<>()).put(node.id(), weight);
          lengths.merge(node.id(), weight, Integer::sum);
        }
      }
    }
    List<Route> routes = new ArrayList<>();
    IntStream.range(0, 4)
        .forEach(i -> routes.add(new Route("f" + random.nextInt(3) + "/**", "c#" + i)));
    routes.add(routes.getFirst());
    return new Index(
        held,
        edges,
        terms,
        new Postings(words, lengths),
        routes,
        IndexMeta.of("abc-25", "openspec@1", "files: []", new TreeMap<>()));
  }

  List<Segment> segments(Index index, int size) {
    List<Segment> segments = new ArrayList<>();
    for (int from = 0; from < index.nodes().size(); from += size) {
      List<IndexNode> part =
          index.nodes().subList(from, Math.min(index.nodes().size(), from + size));
      SortedMap<String, SortedMap<String, Integer>> words = new TreeMap<>();
      SortedMap<String, Integer> lengths = new TreeMap<>();
      part.forEach(node -> lengths.put(node.id(), index.postings().lengths().get(node.id())));
      index
          .postings()
          .words()
          .forEach((word, held) ->
              part.forEach(node -> {
                if (held.containsKey(node.id())) {
                  words
                      .computeIfAbsent(word, _ -> new TreeMap<>())
                      .put(node.id(), held.get(node.id()));
                }
              }));
      List<IndexEdge> edges =
          index.edges().stream()
              .filter(edge -> part.stream().anyMatch(node -> node.id().equals(edge.from())))
              .toList();
      List<IndexTerm> declared =
          index.terms().stream()
              .filter(term -> part.stream().anyMatch(node -> node.id().equals(term.node())))
              .toList();
      segments.add(new Segment("page" + from, part, edges, words, lengths, declared));
    }
    return segments;
  }

  List<Object> reads(IndexReads reads, Index index) {
    List<Object> answers = new ArrayList<>();
    index
        .nodes()
        .forEach(node -> {
          answers.add(reads.node(node.id()));
          answers.add(reads.edges(node.id(), Optional.empty(), 0, Integer.MAX_VALUE));
          answers.add(reads.edges(node.id(), Optional.of(EdgeKind.LINKS), 1, 2));
        });
    answers.add(reads.node("absent"));
    words()
        .forEach(word -> {
          answers.add(postings(reads.postings(word)));
          answers.add(reads.terms(word));
        });
    answers.add(postings(reads.postings("absent")));
    answers.add(reads.routes(""));
    answers.add(reads.routes("f1"));
    answers.add(reads.requirements("", 5));
    answers.add(reads.requirements(index.nodes().get(index.nodes().size() / 2).id(), 3));
    answers.add(reads.capabilities("", Integer.MAX_VALUE));
    List<String> stores = List.of("business/s0", "business/s1", "business/s2", "business/absent");
    stores.forEach(store -> {
      answers.add(reads.requirements(store, "", Integer.MAX_VALUE));
      answers.add(reads.requirements(store, index.nodes().get(index.nodes().size() / 2).id(), 2));
    });
    index.nodes().stream()
        .map(node -> node.span().file())
        .distinct()
        .forEach(file -> answers.add(reads.fileNodes(file)));
    answers.add(reads.stats());
    return answers;
  }

  private List<Object> postings(PostingList list) {
    List<Object> blocks = new ArrayList<>();
    blocks.add(list.count());
    blocks.add(list.blockCount());
    IntStream.range(0, list.blockCount())
        .forEach(block -> {
          blocks.add(list.blockMaxWeight(block));
          blocks.add(list.blockMinLength(block));
          List<Posting> postings = list.block(block);
          blocks.add(postings);
        });
    return blocks;
  }

  private IndexNode node(int i) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("title", "Node " + i + "\twith\ttabs");
    String file = "business/s" + (i % 3) + "/c/spec.md";
    return new IndexNode(
        "f" + (i % 3) + "#" + i,
        kinds().get(random.nextInt(kinds().size())),
        new Span(file, i, i + 1),
        "a" + i,
        random.nextInt(50),
        "summary " + i,
        fields);
  }

  private IndexEdge edge(List<IndexNode> held) {
    IndexNode from = held.get(random.nextInt(held.size()));
    IndexNode to = held.get(random.nextInt(held.size()));
    EdgeKind kind = random.nextBoolean() ? EdgeKind.LINKS : EdgeKind.MENTIONS;
    return new IndexEdge(
        from.id(), kind, to.id(), new Span(from.span().file(), random.nextInt(5), 6), "t", true);
  }

  private IndexTerm term(List<IndexNode> held, int i) {
    return new IndexTerm(
        words().get(i % words().size()) + " thing",
        List.of(words().get((i + 1) % words().size())),
        held.get(random.nextInt(held.size())).id());
  }
}
