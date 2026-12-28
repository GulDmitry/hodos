package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.graph.Scope;
import dev.hodos.core.graph.Span;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Segment;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SegmentsFolderTest {

  @TempDir private Path root;

  @Test
  void oneKeptSegmentIsReadBackEqualUnderItsToolProfileAndPathAndUnderNoOther() {
    SegmentsFolder folder = new SegmentsFolder(root.resolve(".hodos"));
    Node node =
        new Node(
            CanonicalId.namespaced("check", "requirement", "gates"),
            NodeKind.REQUIREMENT,
            "spec",
            new Span("specs/check/spec.md", 3, 4));
    SegmentsFolder.Kept kept =
        new SegmentsFolder.Kept(
            "abc",
            "ctx",
            new PageDeclarations(
                List.of(new Scope("check", Optional.of(""), true, "Check")),
                List.of(new Declaration(node, "requirement", "", Optional.of("Gates"))),
                new TreeSet<>(List.of("check#requirement:gates"))),
            new TreeMap<>(Map.of("declares check#requirement:gates", "d1")),
            new Segment(
                "specs/check/spec.md",
                List.of(
                    new IndexNode(
                        "check#requirement:gates",
                        NodeKind.REQUIREMENT,
                        node.span(),
                        "gates",
                        4,
                        "check: Gates",
                        new TreeMap<>())),
                List.of(),
                new TreeMap<>(),
                new TreeMap<>(Map.of("check#requirement:gates", 3)),
                List.of()));

    folder.write("abc-25", "p1", "specs/check/spec.md", kept);

    assertThat(folder.read("abc-25", "p1", "specs/check/spec.md")).contains(kept);
    assertThat(folder.read("abd-25", "p1", "specs/check/spec.md")).isEmpty();
    assertThat(folder.read("abc-25", "p2", "specs/check/spec.md")).isEmpty();
    assertThat(folder.read("abc-25", "p1", "specs/links/spec.md")).isEmpty();
  }

  @Test
  void theSegmentOfOnePageNotRetainedIsDropped() {
    SegmentsFolder folder = new SegmentsFolder(root.resolve(".hodos"));
    SegmentsFolder.Kept kept =
        new SegmentsFolder.Kept(
            "abc",
            "ctx",
            PageDeclarations.NONE,
            new TreeMap<>(),
            new Segment("a.md", List.of(), List.of(), new TreeMap<>(), new TreeMap<>(), List.of()));
    folder.write("abc-25", "p1", "a.md", kept);
    folder.write("abc-25", "p1", "b.md", kept);

    folder.retain("abc-25", "p1", List.of("a.md"));

    assertThat(folder.read("abc-25", "p1", "a.md")).contains(kept);
    assertThat(folder.read("abc-25", "p1", "b.md")).isEmpty();
  }
}
