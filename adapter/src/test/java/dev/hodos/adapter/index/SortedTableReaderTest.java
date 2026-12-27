package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SortedTableReaderTest {

  @TempDir private Path small;
  @TempDir private Path large;
  @TempDir private Path events;

  @Test
  void whenTableIsTenTimesLargerThenOneLookupNeedsAtMostFourMoreReads() throws IOException {
    write(small, 1000);
    write(large, 10000);
    SortedTableReader first = new SortedTableReader(small, "t");
    SortedTableReader second = new SortedTableReader(large, "t");
    first.get("k00500");
    second.get("k05000");

    long fewer = reads(small, () -> first.get("k00700"));
    long more = reads(large, () -> second.get("k07000"));

    assertThat(fewer).isGreaterThan(10L);
    assertThat(more - fewer).isBetween(0L, 4L);
    assertThat(second.get("k07000")).contains("v7000");
  }

  @Test
  void whenKeyIsAbsentThenTheLookupIsEmpty() throws IOException {
    write(small, 10);

    assertThat(new SortedTableReader(small, "t").get("k00003x")).isEqualTo(Optional.empty());
  }

  @Test
  void whenTableIsCutShortThenItIsNotComplete() throws IOException {
    write(small, 10);
    Path data = small.resolve("t.tbl");
    Files.write(
        data, java.util.Arrays.copyOf(Files.readAllBytes(data), (int) Files.size(data) - 3));

    assertThat(new SortedTableReader(small, "t").complete()).isFalse();
  }

  private static void write(Path folder, int keys) throws IOException {
    List<TableLines.Row> rows = new ArrayList<>();
    IntStream.range(0, keys)
        .forEach(i -> rows.add(new TableLines.Row(String.format("k%05d", i), "v" + i)));
    SortedTableWriter.write(folder, "t", rows.iterator());
  }

  private long reads(Path folder, Runnable lookup) throws IOException {
    Path file = events.resolve(folder.getFileName() + ".jfr");
    try (Recording recording = new Recording()) {
      recording.enable("jdk.FileRead").withThreshold(java.time.Duration.ZERO);
      recording.start();
      lookup.run();
      recording.stop();
      recording.dump(file);
    }
    long count = 0;
    for (RecordedEvent event : RecordingFile.readAllEvents(file)) {
      if ("jdk.FileRead".equals(event.getEventType().getName())
          && event.getString("path").startsWith(folder.toString())) {
        count++;
      }
    }
    return count;
  }
}
