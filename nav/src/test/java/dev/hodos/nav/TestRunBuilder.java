package dev.hodos.nav;

import dev.hodos.core.config.NavLimits;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Model;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.Optional;

final class TestRunBuilder {

  private NavLimits limits = new NavLimits(12, 40_000, 600);
  private InstantSource clock = InstantSource.fixed(Instant.EPOCH);
  private Arm arm = Arm.FLAT;
  private Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);

  TestRunBuilder limits(NavLimits value) {
    limits = value;
    return this;
  }

  TestRunBuilder clock(InstantSource value) {
    clock = value;
    return this;
  }

  TestRunBuilder arm(Arm named, Corpus over) {
    arm = named;
    corpus = over;
    return this;
  }

  List<Transcript> run(Model model, Case... cases) {
    return new NavRun(model, limits, clock)
        .run(new ArmTools(ArmSpec.of(arm), List.of(corpus)), List.of(cases));
  }
}
