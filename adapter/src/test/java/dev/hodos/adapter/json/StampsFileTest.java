package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Stamp;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StampsFileTest {

  @TempDir private Path one;
  @TempDir private Path two;

  @Test
  void stampsWrittenTwiceAreEqualByteForByteAndReadBack() throws IOException {
    Stamp charge = new Stamp("pay#requirement:charge", "mentions", "#code:Ledger", "a1");
    Stamp refund = new Stamp("#code:RefundTest", "tests", "pay#requirement:refund", "b2");

    new StampsFile(one).write(List.of(charge, refund));
    new StampsFile(two).write(List.of(refund, charge, refund));

    assertThat(Files.readString(one.resolve("hodos-stamps.json")))
        .isEqualTo(Files.readString(two.resolve("hodos-stamps.json")));
    assertThat(new StampsFile(two).read()).contains(List.of(refund, charge));
  }

  @Test
  void aTreeNeverStampedReadsAsNoStampsFile() {
    assertThat(new StampsFile(one).read()).isEqualTo(Optional.empty());
  }
}
