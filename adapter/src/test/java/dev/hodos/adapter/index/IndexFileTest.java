package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.Postings;
import dev.hodos.core.index.Route;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IndexFileTest {

  @TempDir private Path root;

  @Test
  void writtenIndexReadsBackEqual() {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("title", "Gates");
    SortedMap<String, String> sources = new TreeMap<>();
    sources.put("specs/check/spec.md", "# check Specification\n");
    Index index =
        new Index(
            List.of(
                new IndexNode(
                    "check#requirement:gates",
                    NodeKind.REQUIREMENT,
                    new Span("specs/check/spec.md", 3, 4),
                    "requirement-gates",
                    9,
                    "check: A gate SHALL read.",
                    fields)),
            List.of(
                new IndexEdge(
                    "specs/check/spec.md",
                    EdgeKind.LINKS,
                    "a.md",
                    new Span("specs/check/spec.md", 4, 4),
                    "a",
                    false)),
            List.of(new IndexTerm("cart", List.of("basket"), "glossary#term:cart")),
            new Postings(
                new TreeMap<>(Map.of("gates", new TreeMap<>(Map.of("check#requirement:gates", 4)))),
                new TreeMap<>(Map.of("check#requirement:gates", 7))),
            List.of(new Route("check/**", "check#capability:check")),
            IndexMeta.of("abc-25", "openspec@1", "profile: openspec\n", sources));
    IndexFile file = new IndexFile(root);

    file.write(index);

    assertThat(file.read()).contains(index);
  }

  @ParameterizedTest
  @ValueSource(strings = {"{\"schema\": [", "{\"nodes\": [], \"edges\": []}"})
  void indexFileThisBuildCannotReadReadsAsNone(String stored) throws IOException {
    Files.createDirectories(root.resolve(".hodos"));
    Files.writeString(root.resolve(".hodos/index.json"), stored);

    assertThat(new IndexFile(root).read()).isEmpty();
  }

  @Test
  void aWriteLeavesNoTemporaryFileBesideTheIndex() throws IOException {
    IndexFile file = new IndexFile(root);

    file.write(
        new Index(
            List.of(),
            List.of(),
            List.of(),
            new Postings(new TreeMap<>(), new TreeMap<>()),
            List.of(),
            IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>())));

    try (Stream<Path> written = Files.list(root.resolve(".hodos"))) {
      assertThat(written).containsExactly(root.resolve(".hodos/index.json"));
    }
  }

  @Test
  void aWriteOverAnIndexCutShortReplacesItWhole() throws IOException {
    Index index =
        new Index(
            List.of(),
            List.of(),
            List.of(new IndexTerm("cart", List.of("basket"), "glossary#term:cart")),
            new Postings(new TreeMap<>(), new TreeMap<>()),
            List.of(),
            IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));
    IndexFile file = new IndexFile(root);
    file.write(index);
    Path stored = root.resolve(".hodos/index.json");
    String whole = Files.readString(stored);
    Files.writeString(stored, whole.substring(0, whole.length() / 2));

    file.write(index);

    assertThat(Files.readString(stored)).isEqualTo(whole);
    assertThat(file.read()).contains(index);
  }
}
