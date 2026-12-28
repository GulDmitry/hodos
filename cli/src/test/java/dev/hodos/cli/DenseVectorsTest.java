package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.index.VectorsFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DenseVectorsTest {

  @TempDir private Path root;

  @Test
  void whenNodesHoldNoStoredVectorsThenEachIsEmbeddedAndTheVectorsFileIsWritten()
      throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("hodos.yml"),
        "embedding: {driver: openai-compatible, endpoint: 'http://localhost:11434/v1',"
            + " name: nomic-embed-text, local: true}\n");
    Indexing.Indexed indexed =
        new Indexing(Hodos.commandLine().getCommandSpec()).index(root, false);
    List<String> asked = new ArrayList<>();

    DenseVectors.of(
        new VectorsFile(root.resolve(".hodos")),
        indexed.configuration(),
        indexed.index(),
        indexed.tree(),
        text -> {
          asked.add(text);
          return List.of(1.0);
        });

    assertThat(asked).isNotEmpty();
    assertThat(root.resolve(".hodos/vectors.json")).content().contains("check#requirement:gates");
  }

  @Test
  void whenTheStoredVectorsAreCurrentThenNothingIsEmbeddedAgain() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("hodos.yml"),
        "embedding: {driver: openai-compatible, endpoint: 'http://localhost:11434/v1',"
            + " name: nomic-embed-text, local: true}\n");
    Indexing.Indexed indexed =
        new Indexing(Hodos.commandLine().getCommandSpec()).index(root, false);
    DenseVectors.of(
        new VectorsFile(root.resolve(".hodos")),
        indexed.configuration(),
        indexed.index(),
        indexed.tree(),
        _ -> List.of(1.0));
    List<String> asked = new ArrayList<>();

    DenseVectors.of(
        new VectorsFile(root.resolve(".hodos")),
        indexed.configuration(),
        indexed.index(),
        indexed.tree(),
        text -> {
          asked.add(text);
          return List.of(2.0);
        });

    assertThat(asked).isEmpty();
  }
}
