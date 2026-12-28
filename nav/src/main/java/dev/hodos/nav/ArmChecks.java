package dev.hodos.nav;

import dev.hodos.core.index.IndexNode;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Variant;
import java.util.Set;
import java.util.stream.Collectors;

final class ArmChecks {

  private ArmChecks() {}

  static void require(ArmSpec spec, Corpus corpus) {
    Arm arm = spec.arm();
    if (arm == Arm.OWN && corpus.indexPage().isEmpty()) {
      throw new CaseException(
          "the arm `own` reads the tree's own index, and the key `index` names none");
    }
    corpus
        .indexPage()
        .filter(page -> arm == Arm.OWN && corpus.tree().text(page).isEmpty())
        .ifPresent(page -> {
          throw new CaseException(
              "the arm `own` reads the index page `" + page + "`, which the tree does not hold");
        });
    spec.variant()
        .filter(_ -> arm == Arm.RAW || arm == Arm.OWN || arm == Arm.ORACLE)
        .ifPresent(variant -> {
          throw new CaseException(
              "the arm `"
                  + arm.label()
                  + "` takes no variant, and the key `nav.arms` names `"
                  + variant.label()
                  + "`");
        });
    spec.variant()
        .filter(variant -> variant.shapesIndex() && arm != Arm.FLAT)
        .ifPresent(variant -> {
          throw new CaseException(
              "the variant `"
                  + variant.label()
                  + "` shapes the index of the arm `flat` alone, and the key `nav.arms` names"
                  + " `"
                  + arm.label()
                  + "`");
        });
    concernIds(spec, corpus);
    if (arm == Arm.HYBRID && !corpus.dense().get().on()) {
      throw new CaseException(
          "the arm `hybrid` ranks by an embedding model too, and the configuration names none");
    }
  }

  private static void concernIds(ArmSpec spec, Corpus corpus) {
    if (spec.variant().filter(Variant.CONCERN::equals).isEmpty()) {
      return;
    }
    Set<String> named =
        corpus
            .concern()
            .ids()
            .orElseThrow(() ->
                new CaseException(
                    "the arm `"
                        + spec.label()
                        + "` reads the concern ids from the key `nav.concern-ids`, which names"
                        + " none"));
    Set<String> held =
        corpus.index().nodes().stream().map(IndexNode::id).collect(Collectors.toSet());
    named.stream()
        .sorted()
        .filter(id -> !held.contains(id))
        .findFirst()
        .ifPresent(id -> {
          throw new CaseException(
              "the key `nav.concern-ids` names `" + id + "`, which no node of the tree carries");
        });
  }
}
