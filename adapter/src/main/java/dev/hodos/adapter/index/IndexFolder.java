package dev.hodos.adapter.index;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.FlatSums;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.IndexStats;
import dev.hodos.core.index.IndexStore;
import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.Posting;
import dev.hodos.core.index.PostingList;
import dev.hodos.core.index.Postings;
import dev.hodos.core.index.Route;
import dev.hodos.core.index.Segment;
import dev.hodos.core.index.Words;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * A tree's index as a folder of key-sorted tables, read by lookup and never as a whole. The tables
 * are written by a streamed merge, so the same segments in any order give the same bytes.
 */
public final class IndexFolder implements IndexStore, IndexReads {

  private static final int RUN_ENTRIES = 50_000;
  private static final String NODES = "nodes";
  private static final String EDGES_OUT = "edges-out";
  private static final String EDGES_IN = "edges-in";
  private static final String POSTINGS = "postings";
  private static final String TERMS = "terms";
  private static final String ROUTES = "routes";
  private static final String REQUIREMENTS = "requirements";
  private static final String CAPABILITIES = "capabilities";
  private static final String FILE_NODES = "file-nodes";
  private static final String RAW_POSTINGS = "postings-raw";
  private static final List<String> TABLES =
      List.of(
          NODES,
          EDGES_OUT,
          EDGES_IN,
          POSTINGS,
          TERMS,
          ROUTES,
          REQUIREMENTS,
          CAPABILITIES,
          FILE_NODES);
  private static final String META = "meta.json";
  private static final String STATS = "stats.json";
  private static final String BUILDING = "building";
  private static final String END = "\0";
  private static final Comparator<IndexEdge> EDGE_ORDER =
      Comparator.comparing(IndexEdge::from)
          .thenComparing(IndexEdge::kind)
          .thenComparing(IndexEdge::to)
          .thenComparing(IndexEdge::span)
          .thenComparing(IndexEdge::text)
          .thenComparing(IndexEdge::resolved);

  private final Path folder;
  private final Optional<Path> legacy;
  private final JsonMapper mapper = IndexJson.compact();

  public IndexFolder(Path root) {
    this(
        root.resolve(".hodos").resolve("index"),
        Optional.of(root.resolve(".hodos").resolve("index.json")));
  }

  private IndexFolder(Path folder, Optional<Path> legacy) {
    this.folder = folder;
    this.legacy = legacy;
  }

  /** An index kept in {@code folder}, which no tree's own index shares. */
  public static IndexFolder at(Path folder) {
    return new IndexFolder(folder, Optional.empty());
  }

  /**
   * Runs {@code work} while no other process writes this index: the lock is a file beside the
   * folder, which a write deletes and makes again.
   */
  public <T> T locked(Supplier<T> work) {
    Path lock = folder.resolveSibling(folder.getFileName() + ".lock");
    synchronized (lock.toString().intern()) {
      try {
        Files.createDirectories(lock.getParent());
        try (FileChannel channel =
            FileChannel.open(lock, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
          channel.lock();
          return work.get();
        }
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot lock " + lock, e);
      }
    }
  }

  /** The reads, or none while the folder holds no complete index. */
  public Optional<IndexReads> open() {
    return complete() ? Optional.of(this) : Optional.empty();
  }

  @Override
  public Optional<Index> read() {
    if (!complete()) {
      return Optional.empty();
    }
    List<IndexNode> nodes =
        all(NODES).stream().map(row -> parse(row.value(), IndexNode.class)).toList();
    List<IndexEdge> edges = all(EDGES_OUT).stream().map(row -> edgeOf(row.key())).toList();
    List<IndexTerm> terms =
        all(TERMS).stream()
            .filter(row -> row.key().startsWith(wordsOf(row.value()).first() + END))
            .map(row -> parse(row.value(), IndexTerm.class))
            .toList();
    SortedMap<String, SortedMap<String, Integer>> words = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    nodes.forEach(node -> lengths.put(node.id(), 0));
    for (TableLines.Row row : all(POSTINGS)) {
      if (PostingBlocks.isBlockKey(row.key())) {
        for (Posting posting : PostingBlocks.decode(row.value())) {
          words
              .computeIfAbsent(PostingBlocks.wordOf(row.key()), _ -> new TreeMap<>())
              .put(posting.node(), posting.weight());
          lengths.put(posting.node(), posting.length());
        }
      }
    }
    List<Route> routes = all(ROUTES).stream().map(row -> routeOf(row.key())).toList();
    return Optional.of(
        new Index(
            nodes,
            edges,
            terms,
            new Postings(words, lengths),
            routes,
            parse(text(META), IndexMeta.class)));
  }

  @Override
  public void write(Index index) {
    Segment all =
        new Segment(
            "",
            index.nodes(),
            index.edges(),
            index.postings().words(),
            index.postings().lengths(),
            index.terms());
    write(List.of(all).iterator(), index.routes().iterator(), index.meta());
  }

  /**
   * Replaces the index with the segments' tables; the folder reads as none until the last table is
   * down.
   */
  public void write(Iterator<Segment> segments, Iterator<Route> routes, IndexMeta meta) {
    try {
      clear();
      Files.createDirectories(folder);
      Files.createFile(folder.resolve(BUILDING));
      for (Path old : legacy.stream().toList()) {
        Files.deleteIfExists(old);
      }
      Map<String, MergedRuns> sorters = new LinkedHashMap<>();
      try {
        for (String name : Stream.concat(TABLES.stream(), Stream.of(RAW_POSTINGS)).toList()) {
          Path runs = Files.createDirectories(folder.resolve("runs-" + name));
          sorters.put(name, new MergedRuns(runs, RUN_ENTRIES));
        }
        IndexStats stats = feed(sorters, segments, routes, meta);
        for (String name : TABLES) {
          Iterator<TableLines.Row> rows =
              name.equals(POSTINGS)
                  ? PostingBlocks.rows(in(sorters, RAW_POSTINGS).merged())
                  : in(sorters, name).merged();
          SortedTableWriter.write(folder, name, name.equals(ROUTES) ? distinct(rows) : rows);
        }
        Files.writeString(folder.resolve(META), IndexJson.mapper().writeValueAsString(meta) + "\n");
        Files.writeString(
            folder.resolve(STATS), IndexJson.mapper().writeValueAsString(stats) + "\n");
      } finally {
        sorters.values().forEach(MergedRuns::close);
        for (String name : sorters.keySet()) {
          deleteTree(folder.resolve("runs-" + name));
        }
      }
      Files.delete(folder.resolve(BUILDING));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + folder, e);
    }
  }

  @Override
  public Optional<IndexNode> node(String id) {
    return table(NODES).get(id).map(json -> parse(json, IndexNode.class));
  }

  @Override
  public List<IndexEdge> edges(String id, Optional<EdgeKind> kind, int from, int most) {
    String prefix = id + END;
    List<IndexEdge> own = new ArrayList<>(leaving(EDGES_OUT, prefix));
    leaving(EDGES_IN, prefix).stream().filter(edge -> !edge.from().equals(id)).forEach(own::add);
    return own.stream()
        .filter(edge -> kind.map(edge.kind()::equals).orElse(true))
        .sorted(EDGE_ORDER)
        .skip(from)
        .limit(most)
        .toList();
  }

  @Override
  public PostingList postings(String word) {
    return PostingBlocks.of(table(POSTINGS), word);
  }

  @Override
  public List<IndexTerm> terms(String word) {
    String prefix = word + END;
    return table(TERMS).scan(prefix, key -> key.startsWith(prefix), Integer.MAX_VALUE).stream()
        .map(row -> parse(row.value(), IndexTerm.class))
        .toList();
  }

  @Override
  public List<Route> routes(String pathPrefix) {
    return table(ROUTES)
        .scan(pathPrefix, key -> key.startsWith(pathPrefix), Integer.MAX_VALUE)
        .stream()
        .map(row -> routeOf(row.key()))
        .toList();
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    return page(REQUIREMENTS, afterId, most);
  }

  @Override
  public List<IndexNode> capabilities(String afterId, int most) {
    return page(CAPABILITIES, afterId, most);
  }

  @Override
  public List<IndexNode> fileNodes(String file) {
    String prefix = file + END;
    return table(FILE_NODES).scan(prefix, key -> key.startsWith(prefix), Integer.MAX_VALUE).stream()
        .map(row -> parse(row.value(), IndexNode.class))
        .toList();
  }

  @Override
  public IndexStats stats() {
    return parse(text(STATS), IndexStats.class);
  }

  private IndexStats feed(
      Map<String, MergedRuns> sorters,
      Iterator<Segment> segments,
      Iterator<Route> routes,
      IndexMeta meta) {
    int nodes = 0;
    long summed = 0;
    FlatSums sums = new FlatSums();
    while (segments.hasNext()) {
      Segment segment = segments.next();
      for (IndexNode node : segment.nodes()) {
        String json = mapper.writeValueAsString(node);
        in(sorters, NODES).add(node.id(), json);
        in(sorters, FILE_NODES).add(node.span().file() + END + node.id(), json);
        if (node.kind() == NodeKind.REQUIREMENT) {
          in(sorters, REQUIREMENTS).add(node.id(), json);
        } else if (node.kind() == NodeKind.CAPABILITY) {
          in(sorters, CAPABILITIES).add(node.id(), json);
        }
        sums.add(node);
      }
      for (IndexEdge edge : segment.edges()) {
        String json = mapper.writeValueAsString(edge);
        in(sorters, EDGES_OUT).add(edge.from() + END + json, "");
        in(sorters, EDGES_IN).add(edge.to() + END + json, "");
      }
      segment
          .postings()
          .forEach((word, held) ->
              held.forEach((node, weight) ->
                  in(sorters, RAW_POSTINGS)
                      .add(
                          PostingBlocks.rawKey(word, node),
                          PostingBlocks.rawValue(
                              weight, segment.lengths().getOrDefault(node, 0)))));
      nodes += segment.lengths().size();
      summed += segment.lengths().values().stream().mapToLong(Integer::longValue).sum();
      for (IndexTerm term : segment.declarations()) {
        String json = mapper.writeValueAsString(term);
        TreeSet<String> words = new TreeSet<>(Words.of(term.name()));
        term.aliases().forEach(alias -> words.addAll(Words.of(alias)));
        words.forEach(
            word -> in(sorters, TERMS).add(word + END + term.name() + END + term.node(), json));
      }
    }
    while (routes.hasNext()) {
      Route route = routes.next();
      in(sorters, ROUTES).add(route.glob() + END + route.capability(), "");
    }
    return sums.stats(nodes, summed, meta.hash());
  }

  private static MergedRuns in(Map<String, MergedRuns> sorters, String name) {
    return Objects.requireNonNull(sorters.get(name));
  }

  private List<IndexEdge> leaving(String name, String prefix) {
    return table(name).scan(prefix, key -> key.startsWith(prefix), Integer.MAX_VALUE).stream()
        .map(row -> edgeOf(row.key()))
        .toList();
  }

  private SortedSet<String> wordsOf(String termJson) {
    return wordsOf(parse(termJson, IndexTerm.class));
  }

  private static SortedSet<String> wordsOf(IndexTerm term) {
    TreeSet<String> words = new TreeSet<>(Words.of(term.name()));
    term.aliases().forEach(alias -> words.addAll(Words.of(alias)));
    return words;
  }

  private IndexEdge edgeOf(String key) {
    return parse(key.substring(key.indexOf('\0') + 1), IndexEdge.class);
  }

  private static Route routeOf(String key) {
    int cut = key.indexOf('\0');
    return new Route(key.substring(0, cut), key.substring(cut + 1));
  }

  private List<IndexNode> page(String name, String afterId, int most) {
    return table(name).scan(afterId + END, _ -> true, most).stream()
        .map(row -> parse(row.value(), IndexNode.class))
        .toList();
  }

  private List<TableLines.Row> all(String name) {
    return table(name).scan("", _ -> true, Integer.MAX_VALUE);
  }

  private SortedTableReader table(String name) {
    return new SortedTableReader(folder, name);
  }

  private boolean complete() {
    if (!Files.isDirectory(folder) || Files.exists(folder.resolve(BUILDING))) {
      return false;
    }
    try {
      for (String name : TABLES) {
        if (!table(name).complete()) {
          return false;
        }
      }
      parse(text(META), IndexMeta.class);
      parse(text(STATS), IndexStats.class);
      return true;
    } catch (JacksonException | UncheckedIOException _) {
      return false;
    }
  }

  private String text(String file) {
    try {
      return Files.readString(folder.resolve(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder.resolve(file), e);
    }
  }

  private <T> T parse(String json, Class<T> type) {
    return IndexJson.mapper().readValue(json, type);
  }

  private void clear() throws IOException {
    deleteTree(folder);
  }

  private static void deleteTree(Path path) throws IOException {
    if (!Files.exists(path)) {
      return;
    }
    try (Stream<Path> walk = Files.walk(path)) {
      for (Path each : walk.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(each);
      }
    }
  }

  private static Iterator<TableLines.Row> distinct(Iterator<TableLines.Row> rows) {
    return new Distinct(rows);
  }

  private static final class Distinct implements Iterator<TableLines.Row> {

    private final Iterator<TableLines.Row> rows;
    private final List<TableLines.Row> kept = new ArrayList<>();
    private TableLines.Row last = new TableLines.Row("", "\0");

    Distinct(Iterator<TableLines.Row> rows) {
      this.rows = rows;
    }

    @Override
    public boolean hasNext() {
      while (kept.isEmpty() && rows.hasNext()) {
        TableLines.Row row = rows.next();
        if (!row.equals(last)) {
          kept.add(row);
        }
      }
      return !kept.isEmpty();
    }

    @Override
    public TableLines.Row next() {
      if (!hasNext()) {
        throw new NoSuchElementException("No row is left");
      }
      last = kept.removeFirst();
      return last;
    }
  }
}
