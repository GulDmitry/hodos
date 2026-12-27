package dev.hodos.cli;

import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.ablate.Injection;
import dev.hodos.nav.ablate.Injectors;
import java.util.List;
import java.util.stream.IntStream;

final class InjectedCorpora {

  private final Injection injection;

  InjectedCorpora(String defect, long seed) {
    injection = new Injection(Injectors.named(defect), new ConfigurationAssembly().mutator(), seed);
  }

  List<Corpus> into(List<Corpus> clean, List<Indexing.Indexed> trees, Threshold threshold) {
    return IntStream.range(0, trees.size())
        .mapToObj(at -> injection.into(clean.get(at), trees.get(at).summaries(), threshold.rate()))
        .toList();
  }
}
