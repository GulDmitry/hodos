package dev.hodos.nav;

import dev.hodos.core.index.Verb;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import java.util.Arrays;
import java.util.List;

final class ArmVerbs {

  private ArmVerbs() {}

  static List<Verb> of(ArmSpec spec) {
    return switch (spec.arm()) {
      case SEARCH, HYBRID -> List.of(Verb.OPEN, Verb.SEARCH);
      case NEIGHBOURS -> List.of(Verb.OPEN, Verb.SEARCH, Verb.NEIGHBOURS);
      case FLAT -> flat(spec);
      case TOOLS, MIXED ->
          Arrays.stream(Verb.values())
              .filter(verb -> verb != Verb.INDEX || spec.serves(Variant::index))
              .toList();
      default -> List.of(Verb.OPEN);
    };
  }

  static boolean varied(ArmSpec spec, Variant variant) {
    return spec.variant().filter(variant::equals).isPresent();
  }

  private static List<Verb> flat(ArmSpec spec) {
    if (varied(spec, Variant.SHORTLIST) || varied(spec, Variant.SHORTLIST_EXPANDED)) {
      return List.of(Verb.OPEN, Verb.SEARCH);
    }
    return varied(spec, Variant.TWO_LEVEL) ? List.of(Verb.OPEN, Verb.INDEX) : List.of(Verb.OPEN);
  }
}
