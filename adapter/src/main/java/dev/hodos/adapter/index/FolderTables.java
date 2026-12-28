package dev.hodos.adapter.index;

import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexStats;
import dev.hodos.core.index.Route;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import tools.jackson.core.JacksonException;

/** The tables of an index folder, their names and the reads every reader of the folder shares. */
// One reader per table of the folder; the count follows the tables.
@SuppressWarnings("PMD.TooManyMethods")
final class FolderTables {

  static final String NODES = "nodes";
  static final String EDGES_OUT = "edges-out";
  static final String EDGES_IN = "edges-in";
  static final String POSTINGS = "postings";
  static final String TERMS = "terms";
  static final String ROUTES = "routes";
  static final String REQUIREMENTS = "requirements";
  static final String STORE_REQUIREMENTS = "store-requirements";
  static final String CAPABILITIES = "capabilities";
  static final String FILE_NODES = "file-nodes";
  static final String RAW_POSTINGS = "postings-raw";
  static final String META = "meta.json";
  static final String STATS = "stats.json";
  static final String BUILDING = "building";
  static final String END = "\0";

  private final Path folder;

  FolderTables(Path folder) {
    this.folder = folder;
  }

  static List<String> names() {
    return List.of(
        NODES,
        EDGES_OUT,
        EDGES_IN,
        POSTINGS,
        TERMS,
        ROUTES,
        REQUIREMENTS,
        STORE_REQUIREMENTS,
        CAPABILITIES,
        FILE_NODES);
  }

  SortedTableReader table(String name) {
    return new SortedTableReader(folder, name);
  }

  List<TableLines.Row> all(String name) {
    return table(name).scan("", _ -> true, Integer.MAX_VALUE);
  }

  List<TableLines.Row> under(String name, String prefix) {
    return table(name).scan(prefix, key -> key.startsWith(prefix), Integer.MAX_VALUE);
  }

  List<TableLines.Row> after(String name, String afterId, int most) {
    return table(name).scan(afterId + END, _ -> true, most);
  }

  List<TableLines.Row> afterIn(String name, String store, String afterId, int most) {
    String prefix = store + END;
    return table(name).scan(prefix + afterId + END, key -> key.startsWith(prefix), most);
  }

  <T> T parse(String json, Class<T> type) {
    return IndexJson.mapper().readValue(json, type);
  }

  String text(String file) {
    try {
      return Files.readString(folder.resolve(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder.resolve(file), e);
    }
  }

  IndexEdge edgeOf(String key) {
    return parse(key.substring(key.indexOf('\0') + 1), IndexEdge.class);
  }

  static Route routeOf(String key) {
    int cut = key.indexOf('\0');
    return new Route(key.substring(0, cut), key.substring(cut + 1));
  }

  /** Whether the folder holds a whole index: no marker, every table whole, both stamps read. */
  boolean complete() {
    if (!Files.isDirectory(folder) || Files.exists(folder.resolve(BUILDING))) {
      return false;
    }
    try {
      for (String name : names()) {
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
}
