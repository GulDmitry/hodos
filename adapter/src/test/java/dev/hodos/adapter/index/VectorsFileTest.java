package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Vector;
import dev.hodos.core.index.Vectors;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VectorsFileTest {

  @TempDir private Path root;

  @Test
  void writtenVectorsReadBackEqual() {
    Vectors vectors =
        new Vectors(
            "abc-embed",
            new TreeMap<>(Map.of("check#requirement:links", new Vector("h1", List.of(0.5, -1.0)))));
    VectorsFile file = new VectorsFile(root.resolve(".hodos"));

    file.write(vectors);

    assertThat(file.read()).isEqualTo(vectors);
  }

  @Test
  void vectorsFileThisBuildCannotReadReadsAsNone() throws IOException {
    Files.createDirectories(root.resolve(".hodos"));
    Files.writeString(root.resolve(".hodos/vectors.json"), "{\"model\": [");

    assertThat(new VectorsFile(root.resolve(".hodos")).read()).isEqualTo(Vectors.none());
  }
}
