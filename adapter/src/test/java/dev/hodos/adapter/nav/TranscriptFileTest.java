package dev.hodos.adapter.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Usage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TranscriptFileTest {

  @TempDir private Path root;

  @Test
  void clearedTranscriptIsNoLongerRead() {
    TranscriptFile transcripts = new TranscriptFile();
    transcripts.write(
        root.resolve("one/abc-1.flat.1.json"),
        new Transcript(
            "abc-1",
            Arm.FLAT,
            Optional.empty(),
            0,
            List.of(),
            0,
            new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
            new Usage(0, 0)));

    transcripts.clear(root.resolve("one"));

    assertThat(transcripts.read(root)).isEmpty();
  }

  @Test
  void storedTranscriptIsReadBackByItsFileAndNoteBesideItIsNot() throws IOException {
    TranscriptFile transcripts = new TranscriptFile();
    Transcript stored =
        new Transcript(
            "abc-1",
            Arm.ORACLE,
            Optional.empty(),
            120,
            List.of(),
            2,
            new Outcome(Ending.ANSWERED, List.of("check#links"), Optional.empty()),
            new Usage(300, 40));
    transcripts.write(root.resolve("one/abc-1.oracle.1.json"), stored);
    Files.writeString(root.resolve("one/notes.md"), "# Notes\n");

    assertThat(transcripts.read(root))
        .containsExactly(Map.entry(root.resolve("one/abc-1.oracle.1.json"), stored));
  }

  @Test
  void folderNoBenchWroteHoldsNoTranscript() {
    assertThat(new TranscriptFile().read(root.resolve("never"))).isEmpty();
  }
}
