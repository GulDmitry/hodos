package dev.hodos.cli;

import dev.hodos.adapter.index.ConcernIdsFile;
import dev.hodos.adapter.index.ConcernWords;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.index.Dense;
import dev.hodos.core.nav.Arm;
import dev.hodos.nav.ArmTools;
import dev.hodos.nav.Benched;
import dev.hodos.nav.Corpus;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

final class BenchCorpora {

  private BenchCorpora() {}

  static List<Corpus> corpora(List<Path> roots, List<Indexing.Indexed> trees, Navigation nav) {
    List<String> names = names(roots);
    return IntStream.range(0, trees.size())
        .mapToObj(at ->
            corpus(
                names.get(at),
                roots.get(at),
                trees.get(at),
                nav,
                nav.arms().stream().anyMatch(spec -> spec.arm() == Arm.HYBRID)))
        .toList();
  }

  static Corpus corpus(
      String name, Path root, Indexing.Indexed tree, Navigation nav, boolean hybrid) {
    Dense dense = hybrid ? tree.reading().dense() : Dense.off();
    return new Corpus(
        name,
        tree.index(),
        tree.tree(),
        tree.configuration().caps(),
        tree.configuration().reach().index().stream().findFirst(),
        () -> dense,
        tree.summaries(),
        new Corpus.Concern(
            nav.corpus().concernIds().flatMap(named -> new ConcernIdsFile(root, named).read()),
            ConcernWords.rule()));
  }

  static List<Benched> benched(List<Path> roots, List<Corpus> corpora, Navigation nav) {
    List<String> names = names(roots);
    return IntStream.range(0, roots.size())
        .mapToObj(at ->
            new Benched(
                names.get(at),
                nav.arms().stream().map(arm -> new ArmTools(arm, served(corpora, at))).toList()))
        .toList();
  }

  private static List<Corpus> served(List<Corpus> corpora, int home) {
    return IntStream.concat(
            IntStream.of(home), IntStream.range(0, corpora.size()).filter(at -> at != home))
        .mapToObj(corpora::get)
        .toList();
  }

  static List<String> names(List<Path> roots) {
    return roots.stream()
        .map(root -> String.valueOf(root.toAbsolutePath().normalize().getFileName()))
        .toList();
  }
}
