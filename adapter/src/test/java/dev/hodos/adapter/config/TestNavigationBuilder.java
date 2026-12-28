package dev.hodos.adapter.config;

import dev.hodos.core.config.Advisory;
import dev.hodos.core.config.CorpusSettings;
import dev.hodos.core.config.Meaning;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.NavLimits;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.config.Proving;
import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

public final class TestNavigationBuilder {

  private Optional<ModelSettings> model = Optional.empty();
  private Optional<ModelSettings> embedding = Optional.empty();
  private boolean privateCorpus;

  public TestNavigationBuilder model(ModelSettings settings) {
    model = Optional.of(settings);
    return this;
  }

  public TestNavigationBuilder embedding(ModelSettings settings) {
    embedding = Optional.of(settings);
    return this;
  }

  public TestNavigationBuilder privateCorpus(boolean value) {
    privateCorpus = value;
    return this;
  }

  public Navigation build() {
    return new Navigation(
        new NavLimits(12, 40_000, 600),
        model,
        embedding,
        new CorpusSettings(privateCorpus, Optional.empty()),
        List.of(ArmSpec.of(Arm.ORACLE)),
        3,
        new Spending(
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.empty()),
        new Advisory(new Meaning(0.9), new Proving(List.of(), 600)));
  }
}
