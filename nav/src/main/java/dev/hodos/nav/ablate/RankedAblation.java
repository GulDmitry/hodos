package dev.hodos.nav.ablate;

import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.Ceiling;
import dev.hodos.nav.ClusteredError;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.Paired;
import dev.hodos.nav.Rankings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The paired change of a ranked metric between a clean corpus and the same corpus with one defect
 * injected, for each arm that ranks; no model is called.
 */
public record RankedAblation(Threshold threshold, List<Arm> arms) {

  private static final int AT = 10;
  private static final int SOLE = 1;

  public RankedAblation {
    arms = List.copyOf(arms);
    if (!threshold.metric().ranked()) {
      throw new CaseException(
          "the metric `"
              + threshold.metric().key()
              + "` of the defect class `"
              + threshold.defect()
              + "` is read from a model's answer; `--ranked` needs mrr or recall-at-10");
    }
  }

  public String report(boolean tsv, List<Case> cases, List<Corpus> clean, List<Corpus> injected) {
    return tsv ? tsv(cases, clean, injected) : text(cases, clean, injected);
  }

  public String text(List<Case> cases, List<Corpus> clean, List<Corpus> injected) {
    StringBuilder text = new StringBuilder(256);
    for (Row row : rows(cases, clean, injected)) {
      text.append(Ablation.line(row.arm(), threshold, row.before(), row.after(), row.error()));
    }
    return text.append("ranked: no model called\n").toString();
  }

  public static String notMeasured(Threshold threshold, String reason, boolean tsv) {
    return tsv
        ? String.format(
            Locale.ROOT,
            "-\t%s\t-\t%s\tunknown\tunknown\tunknown\tunknown\tunknown\tunknown\t%.2f"
                + "\tnot measured: %s\n",
            threshold.defect(),
            threshold.metric().key(),
            threshold.change(),
            reason)
        : threshold.defect() + ": not measured, " + reason + "\n";
  }

  public static String header() {
    return "corpus\tdefect\tarm\tmetric\tclean\tinjected\tchange\terror\tlow\thigh"
        + "\tthreshold\tverdict\n";
  }

  public String tsv(List<Case> cases, List<Corpus> clean, List<Corpus> injected) {
    String corpora = clean.stream().map(Corpus::name).collect(Collectors.joining("+"));
    StringBuilder table = new StringBuilder();
    for (Row row : rows(cases, clean, injected)) {
      ClusteredError error = row.error();
      table.append(
          String.format(
              Locale.ROOT,
              "%s\t%s\t%s\t%s\t%.2f\t%.2f\t%.2f\t%s\t%.2f\t%.2f\t%.2f\t%s\n",
              corpora,
              threshold.defect(),
              row.arm(),
              threshold.metric().key(),
              row.before(),
              row.after(),
              error.mean(),
              error.error().isPresent()
                  ? String.format(Locale.ROOT, "%.2f", error.error().getAsDouble())
                  : "unknown",
              error.low(),
              error.high(),
              threshold.change(),
              Ablation.verdict(threshold, error)));
    }
    return table.toString();
  }

  private List<Row> rows(List<Case> cases, List<Corpus> clean, List<Corpus> injected) {
    List<Case> gold = Ceiling.withGold(cases);
    List<Row> rows = new ArrayList<>();
    for (Arm arm : arms) {
      List<Paired> paired = new ArrayList<>();
      double before = 0;
      double after = 0;
      for (Case each : gold) {
        String corpus = corpusOf(each, clean);
        double was = read(each, ranking(arm, corpus, clean));
        double now = read(each, ranking(arm, corpus, injected));
        paired.add(new Paired(corpus, now - was));
        before += was;
        after += now;
      }
      int n = Math.max(1, gold.size());
      rows.add(new Row(arm.label(), before / n, after / n, ClusteredError.of(paired)));
    }
    return rows;
  }

  private double read(Case each, Function<String, List<String>> ranking) {
    List<String> ranked = ranking.apply(each.task());
    return switch (threshold.metric()) {
      case MRR -> Ceiling.reciprocal(ranked, each);
      case RECALL_AT_10 -> Ceiling.recallAt(ranked, each, AT);
      default -> throw new IllegalStateException("not a ranked metric");
    };
  }

  private static Function<String, List<String>> ranking(
      Arm arm, String name, List<Corpus> corpora) {
    Corpus corpus =
        corpora.stream().filter(each -> each.name().equals(name)).findFirst().orElseThrow();
    return new Rankings(corpus.index(), new FlatIndex(corpus.caps().flatIndexTokens())).of(arm);
  }

  private static String corpusOf(Case each, List<Corpus> corpora) {
    if (corpora.size() == SOLE) {
      return corpora.getFirst().name();
    }
    List<String> names = corpora.stream().map(Corpus::name).sorted().toList();
    return each.origin()
        .corpus()
        .filter(names::contains)
        .orElseThrow(
            () -> new CaseException("the case `" + each.id() + "` names no corpus among " + names));
  }

  private record Row(String arm, double before, double after, ClusteredError error) {}
}
