package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MeasurementsIndexTest {

  @TempDir private Path directory;

  @Test
  void whenOneTopicPageGainsOneSectionThenTheRenderedIndexHasItsRowNewestFirst()
      throws IOException {
    Files.writeString(
        directory.resolve("tests.md"),
        "# Tests\n\n## 2026-12-25 linters off the test path\n\ntext\n");
    Files.writeString(
        directory.resolve("nav.md"),
        "# Nav\n\n## 2026-12-26 the `nav` arms (M1)\n\ntext\n\n## 2026-12-24 an older run\n");

    assertThat(new MeasurementsIndex(directory).rows())
        .containsExactly(
            "| 2026-12-26 | [the `nav` arms (M1)](measurements/nav.md#2026-12-26-the-nav-arms-m1)"
                + " | [nav](measurements/nav.md) |",
            "| 2026-12-25 | [linters off the test path]"
                + "(measurements/tests.md#2026-12-25-linters-off-the-test-path)"
                + " | [tests](measurements/tests.md) |",
            "| 2026-12-24 | [an older run](measurements/nav.md#2026-12-24-an-older-run)"
                + " | [nav](measurements/nav.md) |");
  }

  @Test
  void whenTheCommittedIndexDiffersFromTheRenderThenTheCheckFailsNamingTheRow() throws IOException {
    Files.writeString(directory.resolve("nav.md"), "## 2026-12-26 a run\n");
    MeasurementsIndex index = new MeasurementsIndex(directory);
    String committed =
        "| date | what was measured | page |\n|---|---|---|\n| 2026-12-20 | [stale](x.md) | y |\n";

    assertThat(index.check(committed))
        .containsExactly(
            "missing row | 2026-12-26 | [a run](measurements/nav.md#2026-12-26-a-run)"
                + " | [nav](measurements/nav.md) |",
            "stale row | 2026-12-20 | [stale](x.md) | y |");
    assertThat(index.check(index.replaced(committed))).isEmpty();
  }
}
