package dev.hodos.cli;

import dev.hodos.adapter.nav.RunLog;
import dev.hodos.adapter.nav.TranscriptFile;
import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Ran;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

final class Stand {

  private final Path directory;
  private final RunLog log;
  private final TranscriptFile transcripts;
  private final List<String> corpora;

  Stand(Path directory, Spending spending, List<String> corpora) {
    this.directory = directory;
    this.log = new RunLog(directory.resolve("runs.log"), spending);
    this.transcripts = new TranscriptFile();
    this.corpora = List.copyOf(corpora);
  }

  void clear() {
    log.clear();
    corpora.forEach(corpus -> transcripts.clear(directory.resolve("transcripts/" + corpus)));
  }

  void store(Ran ran) {
    transcripts.write(
        directory.resolve(
            "transcripts/"
                + ran.corpus()
                + "/"
                + ran.asked().id()
                + "."
                + ran.transcript().arm().name().toLowerCase(Locale.ROOT)
                + "."
                + ran.seed()
                + ".json"),
        ran.transcript());
    log.append(ran);
  }
}
