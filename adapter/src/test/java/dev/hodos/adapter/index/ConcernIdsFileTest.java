package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConcernIdsFileTest {

  @Test
  void fileOfIdsGivesTheStrippedIdsWithoutBlankLinesAndComments(@TempDir Path root)
      throws IOException {
    Files.writeString(root.resolve("ids.txt"), "# concerns\n  a#one  \n\nb#two\n   \n#c#off\n");

    assertThat(new ConcernIdsFile(root, "ids.txt").read()).contains(Set.of("a#one", "b#two"));
  }

  @Test
  void fileWithNoIdsGivesAnEmptySetAndNoFileOrFolderGivesNone(@TempDir Path root)
      throws IOException {
    Files.writeString(root.resolve("empty.txt"), "# nothing\n");
    Files.createDirectories(root.resolve("folder"));

    assertThat(new ConcernIdsFile(root, "empty.txt").read()).contains(Set.of());
    assertThat(new ConcernIdsFile(root, "missing.txt").read()).isEmpty();
    assertThat(new ConcernIdsFile(root, "folder").read()).isEmpty();
  }
}
