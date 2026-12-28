package dev.hodos.cli;

import dev.hodos.adapter.nav.TranscriptFile;
import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Transcript;
import dev.hodos.nav.Bench;
import dev.hodos.nav.Comparison.Measured;
import dev.hodos.nav.Scorer;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class StoredRuns {

  private StoredRuns() {}

  static List<Measured> measured(Path folder, Map<String, Case> byId, Spending spending) {
    Scorer scorer = new Scorer();
    return new TranscriptFile()
        .read(folder).entrySet().stream()
            .map(stored -> {
              Transcript transcript = stored.getValue();
              return new Measured(
                  transcript.spec().label(),
                  scorer.score(
                      Bench.asRun(asked(byId, transcript), corpus(stored.getKey())), transcript),
                  scorer.billed(transcript, spending));
            })
            .toList();
  }

  static String corpus(Path file) {
    return Optional.ofNullable(file.toAbsolutePath().normalize().getParent())
        .map(Path::getFileName)
        .map(String::valueOf)
        .orElse("");
  }

  static Case asked(Map<String, Case> byId, Transcript transcript) {
    Case asked = byId.get(transcript.caseId());
    if (asked == null) {
      throw new CaseException(
          "the transcript of case `" + transcript.caseId() + "` has no case under the cases");
    }
    return asked;
  }
}
